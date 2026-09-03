package com.uniora.notification_service.service;

import com.uniora.notification_service.dto.req.NotificationFilterReq;
import com.uniora.notification_service.dto.req.SendNotificationReq;
import com.uniora.notification_service.dto.res.NotificationLogRes;
import com.uniora.notification_service.dto.res.StaffContactRes;
import com.uniora.notification_service.dto.res.UserInfoRes;
import com.uniora.notification_service.entity.NotificationLog;
import com.uniora.notification_service.entity.NotificationTemplate;
import com.uniora.notification_service.enums.NotificationStatus;
import com.uniora.notification_service.mapper.NotificationMapper;
import com.uniora.notification_service.repo.NotificationLogRepository;
import com.uniora.notification_service.repo.NotificationTemplateRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import com.uniora.shared_library.utils.web_client.MonoWebClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor
public class NotificationService {

    private static final Map<String, String> SYSTEM_LINK_VARIABLES = Map.of(
            "resetLink", "RESET_PASSWORD",
            "verifyLink", "VERIFY_EMAIL",
            "setPasswordLink", "SET_PASSWORD"
    );

    private final NotificationTemplateRepository templateRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationMapper notificationMapper;
    private final EmailService emailService;
    private final MonoWebClient monoWebClient;
    private final String className = this.getClass().getName();
    private final AuthenticatedUser authenticatedUser;

    @Value("${services.auth-service.url:http://localhost:8090}")
    private String authServiceUrl;

    @Value("${services.event-management-service.url:http://localhost:8094}")
    private String eventServiceUrl;

    @Transactional
    public void processNotificationEvent(NotificationEvent event) {
        log.info("Processing notification event for userId={} templateName={}", event.getUserId(), event.getTemplateName());

        String recipientEmail;
        String recipientName;
        if (event.getUserId() != null) {
            UserInfoRes userInfo = fetchUserInfo(event.getUserId());
            recipientEmail = userInfo.getEmail();
            recipientName = userInfo.getFullName();
        } else {
            recipientEmail = event.getRecipientEmail();
            recipientName = event.getRecipientName();
            if (recipientEmail == null || recipientEmail.isBlank()) {
                throw new ResourceNotFoundException("Notification event has no userId and no recipientEmail");
            }
        }

        // userName/userEmail and any link-style variables (resetLink, verifyLink, setPasswordLink) are always
        // system-derived — never trust caller-supplied values for these, since the caller (e.g. an admin manually
        // sending a notification) cannot legitimately know another user's password/email-verification link.
        Map<String, String> variables = event.getVariables() != null ? new HashMap<>(event.getVariables()) : new HashMap<>();
        variables.put("userName", recipientName);
        variables.put("userEmail", recipientEmail);

        NotificationTemplate template = null;
        if (event.getTemplateName() != null) {
            template = templateRepository.findByName(event.getTemplateName().name())
                    .orElseThrow(() -> new ResourceNotFoundException("Notification template not found: " + event.getTemplateName()));
            for (String varName : parseVariableNames(template.getVariables())) {
                String linkKind = SYSTEM_LINK_VARIABLES.get(varName);
                if (linkKind != null) {
                    if (event.getUserId() == null) {
                        throw new com.uniora.shared_library.exception.BadRequestException(
                                "Cannot resolve system link variable '" + varName + "' without a userId");
                    }
                    variables.put(varName, fetchActivationLink(event.getUserId(), linkKind));
                }
            }
        }

        Set<NotificationChannel> channels = event.getChannels();
        if (channels == null || channels.isEmpty()) {
            channels = Set.of(NotificationChannel.EMAIL);
        }

        for (NotificationChannel channel : channels) {
            dispatchChannel(channel, template, event, recipientEmail, variables);
        }
    }

    private void dispatchChannel(NotificationChannel channel, NotificationTemplate template, NotificationEvent event,
                                  String recipientEmail, Map<String, String> variables) {
        String rawSubject = null;
        String rawBody;
        if (template != null) {
            rawBody = channel == NotificationChannel.EMAIL ? template.getEmailBody() : template.getInAppBody();
            if (channel == NotificationChannel.EMAIL) rawSubject = template.getEmailSubject();
        } else {
            rawBody = channel == NotificationChannel.EMAIL ? event.getCustomEmailBody() : event.getCustomInAppBody();
            if (channel == NotificationChannel.EMAIL) rawSubject = event.getCustomEmailSubject();
        }

        if (rawBody == null || rawBody.isBlank()) {
            log.warn("No {} content available for userId={}, skipping channel", channel, event.getUserId());
            return;
        }

        String resolvedBody = resolveVariables(rawBody, variables);
        String resolvedSubject = rawSubject != null ? resolveVariables(rawSubject, variables) : null;

        NotificationLog notificationLog = NotificationLog.builder()
                .userId(event.getUserId())
                .recipientEmail(recipientEmail)
                .template(template)
                .type(channel)
                .status(NotificationStatus.PENDING)
                .subject(resolvedSubject)
                .body(resolvedBody)
                .build();

        notificationLog = notificationLogRepository.save(notificationLog);

        if (channel == NotificationChannel.EMAIL) {
            dispatchEmail(notificationLog, recipientEmail, resolvedSubject, resolvedBody);
        } else {
            // IN_APP for a recipient with no auth-service account (event staff) is looked up by
            // recipientEmail instead of userId - see getMyStaffNotifications/getNotificationsForEmail.
            notificationLog.setStatus(NotificationStatus.SENT);
            notificationLogRepository.save(notificationLog);
        }
    }

    private void dispatchEmail(NotificationLog notifLog, String toEmail, String subject, String body) {
        try {
            emailService.sendEmail(toEmail, subject != null ? subject : "Notification", body);
            notifLog.setStatus(NotificationStatus.SENT);
        } catch (Exception e) {
            notifLog.setStatus(NotificationStatus.FAILED);
            notifLog.setErrorMessage(e.getMessage());
        }
        notificationLogRepository.save(notifLog);
    }

    public PaginatedRes<NotificationLogRes> getMyNotifications(NotificationFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long userId = authenticatedUser.getId();
        return PaginatedResHandler.getPaginatedData(
                notificationMapper.getNotificationsForUser(userId, req.getType(), req.getStatus(), req.getPagination())
        );
    }

    @Transactional
    public Long markAsRead(Long notificationId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        NotificationLog notification = EntityLookupUtil.findByIdOrThrow(notificationLogRepository, notificationId, "Notification");
        Long userId = authenticatedUser.getId();
        if (notification.getUserId() == null || !notification.getUserId().equals(userId)) {
            throw new com.uniora.shared_library.exception.AccessDeniedException("Access denied");
        }
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        return notificationLogRepository.save(notification).getId();
    }

    @Transactional
    public boolean markAllAsRead(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        notificationLogRepository.markAllAsRead(authenticatedUser.getId(), NotificationStatus.READ.name());
        return true;
    }

    // ── Staff (no auth-service userId - scoped by recipientEmail from their staff session token) ──

    public PaginatedRes<NotificationLogRes> getMyStaffNotifications(String staffEmail, NotificationFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                notificationMapper.getNotificationsForEmail(staffEmail, req.getType(), req.getStatus(), req.getPagination())
        );
    }

    @Transactional
    public Long markStaffAsRead(String staffEmail, Long notificationId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        NotificationLog notification = EntityLookupUtil.findByIdOrThrow(notificationLogRepository, notificationId, "Notification");
        if (notification.getUserId() != null || notification.getRecipientEmail() == null
                || !notification.getRecipientEmail().equalsIgnoreCase(staffEmail)) {
            throw new com.uniora.shared_library.exception.AccessDeniedException("Access denied");
        }
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        return notificationLogRepository.save(notification).getId();
    }

    @Transactional
    public boolean markAllStaffAsRead(String staffEmail, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        notificationLogRepository.markAllAsReadByEmail(staffEmail, NotificationStatus.READ.name());
        return true;
    }

    public PaginatedRes<NotificationLogRes> getAllNotificationLogs(NotificationFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                notificationMapper.getAllNotificationLogs(
                        req.getPagination(),
                        req.getSearchValue() == null ? "" : req.getSearchValue(),
                        req.getType(),
                        req.getStatus()
                )
        );
    }

    public int sendManualNotification(SendNotificationReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        boolean hasTemplate = req.getTemplateName() != null;
        boolean hasCustomContent = (req.getCustomEmailBody() != null && !req.getCustomEmailBody().isBlank())
                || (req.getCustomInAppBody() != null && !req.getCustomInAppBody().isBlank());
        if (!hasTemplate && !hasCustomContent) {
            throw new com.uniora.shared_library.exception.BadRequestException(
                    "Either a template or custom message content (email/in-app body) is required");
        }

        SendNotificationReq.BroadcastTarget target = req.getTarget() != null ? req.getTarget() : SendNotificationReq.BroadcastTarget.SINGLE_USER;
        List<NotificationEvent> events = switch (target) {
            case SINGLE_USER -> {
                if (req.getUserId() == null) {
                    throw new com.uniora.shared_library.exception.BadRequestException("userId is required for a single-recipient send");
                }
                yield List.of(buildEvent(req, req.getUserId(), null, null));
            }
            case ALL_CUSTOMERS -> fetchCustomerUsers().stream()
                    .map(u -> buildEvent(req, u.getId(), u.getEmail(), u.getFullName()))
                    .toList();
            case EVENT_STAFF -> {
                if (req.getEventId() == null) {
                    throw new com.uniora.shared_library.exception.BadRequestException("eventId is required for an event-staff broadcast");
                }
                yield fetchEventStaffContacts(req.getEventId()).stream()
                        .filter(s -> s.getEmail() != null && !s.getEmail().isBlank())
                        .map(s -> buildEvent(req, null, s.getEmail(), s.getFullName()))
                        .toList();
            }
        };

        // Each recipient is dispatched independently (not wrapped in one outer transaction) so that
        // one recipient's failure - a bad email, a downstream lookup error - doesn't roll back the
        // NotificationLog rows already written for recipients processed earlier in the batch.
        int sent = 0;
        for (NotificationEvent event : events) {
            try {
                processNotificationEvent(event);
                sent++;
            } catch (Exception e) {
                log.error("Manual notification failed for recipient (userId={}, email={}): {}",
                        event.getUserId(), event.getRecipientEmail(), e.getMessage());
            }
        }
        return sent;
    }

    private NotificationEvent buildEvent(SendNotificationReq req, Long userId, String recipientEmail, String recipientName) {
        return NotificationEvent.builder()
                .userId(userId)
                .recipientEmail(recipientEmail)
                .recipientName(recipientName)
                .templateName(req.getTemplateName())
                .channels(req.getChannels())
                .variables(req.getVariables())
                .customEmailSubject(req.getCustomEmailSubject())
                .customEmailBody(req.getCustomEmailBody())
                .customInAppBody(req.getCustomInAppBody())
                .build();
    }

    private List<UserInfoRes> fetchCustomerUsers() {
        try {
            GlobalApiRes<List<UserInfoRes>> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<List<UserInfoRes>>>() {}, authServiceUrl + "/api/v1/internal/users?userType=CUSTOMER")
                    .block();
            return response != null && response.getData() != null ? response.getData() : List.of();
        } catch (Exception e) {
            log.error("Failed to fetch customer users: {}", e.getMessage());
            throw new ResourceNotFoundException("Could not retrieve customer list");
        }
    }

    private List<StaffContactRes> fetchEventStaffContacts(Long eventId) {
        try {
            GlobalApiRes<List<StaffContactRes>> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<List<StaffContactRes>>>() {}, eventServiceUrl + "/api/v1/internal/events/" + eventId + "/staff")
                    .block();
            return response != null && response.getData() != null ? response.getData() : List.of();
        } catch (Exception e) {
            log.error("Failed to fetch event staff for eventId={}: {}", eventId, e.getMessage());
            throw new ResourceNotFoundException("Could not retrieve staff list for event: " + eventId);
        }
    }

    private UserInfoRes fetchUserInfo(Long userId) {
        try {
            GlobalApiRes<UserInfoRes> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<UserInfoRes>>() {}, authServiceUrl + "/api/v1/internal/users/" + userId)
                    .block();

            if (response == null || response.getData() == null) {
                throw new ResourceNotFoundException("User not found: " + userId);
            }
            return response.getData();
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch user info for userId={}: {}", userId, e.getMessage());
            throw new ResourceNotFoundException("Could not retrieve user information for id: " + userId);
        }
    }

    private List<String> parseVariableNames(String variables) {
        if (variables == null || variables.isBlank()) return List.of();
        return Arrays.stream(variables.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private String fetchActivationLink(Long userId, String kind) {
        try {
            GlobalApiRes<String> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<String>>() {}, authServiceUrl + "/api/v1/internal/users/" + userId + "/activation-link?kind=" + kind)
                    .block();
            if (response == null || response.getData() == null) {
                throw new ResourceNotFoundException("Could not generate " + kind + " link for user: " + userId);
            }
            return response.getData();
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to generate {} link for userId={}: {}", kind, userId, e.getMessage());
            throw new ResourceNotFoundException("Could not generate " + kind + " link for user: " + userId);
        }
    }

    private String resolveVariables(String template, Map<String, String> variables) {
        if (variables == null || variables.isEmpty()) return template;
        String resolved = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            resolved = resolved.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return resolved;
    }
}
