package com.uniora.ems.service;

import com.uniora.ems.dto.res.StaffAssignmentRes;
import com.uniora.ems.dto.res.StaffSessionRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.enums.StaffActivityAction;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.shared_library.config.security.jwt.JwtService;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StaffOtpService {

    private static final long OTP_TTL_SECONDS = 300; // 5 minutes
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final long HOURLY_WINDOW_SECONDS = 3600;
    private static final int MAX_OTP_REQUESTS_PER_HOUR = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final long STAFF_TOKEN_EXPIRY_MS = 4 * 60 * 60 * 1000L; // 4 hours

    private final RedisService redisService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StaffIdentityRepository staffIdentityRepository;
    private final EventStaffRepository eventStaffRepository;
    private final EventRepository eventRepository;
    private final StaffActivityLogService activityLogService;
    private final NotificationPublisher notificationPublisher;
    private final SecureRandom random = new SecureRandom();
    private final String className = this.getClass().getName();

    public Long requestOtp(String rawEmail, String ipAddress, String userAgent, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        String email = StaffIdentity.normalizeEmail(rawEmail);
        StaffIdentity identity = staffIdentityRepository.findByNormalizedEmail(email).orElse(null);

        if (identity == null) {
            activityLogService.log(null, null, null, email, null, null, StaffActivityAction.OTP_REQUEST_DENIED,
                    "No staff identity for this email", null, "STAFF", ipAddress, userAgent);
            throw new ResourceNotFoundException("No staff access found for this email.");
        }

        List<EventStaff> validNow = findCurrentlyValidAssignments(identity.getId());
        if (validNow.isEmpty()) {
            activityLogService.log(null, null, identity.getId(), email, identity.getPhone(), null,
                    StaffActivityAction.OTP_REQUEST_DENIED, "No currently valid assignment", null, "STAFF", ipAddress, userAgent);
            throwNoAccessReason(identity.getId());
        }

        String cooldownKey = cooldownKey(email);
        if (redisService.hasKey(cooldownKey)) {
            throw new BadRequestException("Please wait before requesting another OTP.");
        }

        long requestsThisHour = redisService.incrementWithTtlOnFirst(hourlyKey(email), Duration.ofSeconds(HOURLY_WINDOW_SECONDS));
        if (requestsThisHour > MAX_OTP_REQUESTS_PER_HOUR) {
            activityLogService.log(null, null, identity.getId(), email, identity.getPhone(), null,
                    StaffActivityAction.OTP_REQUEST_DENIED, "Hourly OTP request limit exceeded", null, "STAFF", ipAddress, userAgent);
            throw new BadRequestException("Too many login code requests. Please try again later.");
        }

        String otp = generateOtp();
        redisService.set(hashKey(email), passwordEncoder.encode(otp), Duration.ofSeconds(OTP_TTL_SECONDS));
        redisService.set(attemptsKey(email), "0", Duration.ofSeconds(OTP_TTL_SECONDS));
        redisService.set(cooldownKey, "1", Duration.ofSeconds(RESEND_COOLDOWN_SECONDS));

        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(email)
                .recipientName(identity.getFullName())
                .templateName(NotificationTemplateName.STAFF_OTP_LOGIN)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of("otp", otp))
                .build());

        activityLogService.log(null, null, identity.getId(), email, identity.getPhone(), null,
                StaffActivityAction.OTP_REQUESTED, "OTP sent", null, "STAFF", ipAddress, userAgent);
        return identity.getId();
    }

    public StaffSessionRes verifyOtp(String rawEmail, String otp, String ipAddress, String userAgent, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        String email = StaffIdentity.normalizeEmail(rawEmail);
        String storedHash = redisService.get(hashKey(email));
        if (storedHash == null) {
            throw new BadRequestException("OTP expired or not requested. Please request a new one.");
        }

        Long attempts = redisService.increment(attemptsKey(email));
        if (attempts != null && attempts > MAX_ATTEMPTS) {
            redisService.delete(hashKey(email));
            redisService.delete(attemptsKey(email));
            activityLogService.log(null, null, null, email, null, null, StaffActivityAction.STAFF_LOGIN_FAILED,
                    "Too many OTP attempts", null, "STAFF", ipAddress, userAgent);
            throw new BadRequestException("Too many failed attempts. Please request a new OTP.");
        }

        if (!passwordEncoder.matches(otp, storedHash)) {
            activityLogService.log(null, null, null, email, null, null, StaffActivityAction.STAFF_LOGIN_FAILED,
                    "Invalid OTP", null, "STAFF", ipAddress, userAgent);
            throw new BadRequestException("Invalid OTP.");
        }

        redisService.delete(hashKey(email));
        redisService.delete(attemptsKey(email));

        StaffIdentity identity = staffIdentityRepository.findByNormalizedEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No staff access found for this email."));

        List<EventStaff> validNow = findCurrentlyValidAssignments(identity.getId());
        if (validNow.isEmpty()) {
            activityLogService.log(null, null, identity.getId(), email, identity.getPhone(), null,
                    StaffActivityAction.STAFF_LOGIN_FAILED, "No currently valid assignment at verify time", null, "STAFF", ipAddress, userAgent);
            throwNoAccessReason(identity.getId());
        }

        // staffIdentityId travels as the JWT's "jti" (the id param below) and email as the
        // subject - both already-established conventions for JwtService tokens - so no extra
        // custom claims are needed beyond the "type" discriminator generateToken() adds.
        String token = jwtService.generateToken(identity.getId(), email, new HashMap<>(), "staff", STAFF_TOKEN_EXPIRY_MS);

        activityLogService.log(null, null, identity.getId(), email, identity.getPhone(), null,
                StaffActivityAction.STAFF_LOGIN_SUCCESS, "OTP verified, staff session issued", null, "STAFF", ipAddress, userAgent);

        return StaffSessionRes.builder()
                .token(token)
                .staffIdentityId(identity.getId())
                .fullName(identity.getFullName())
                .email(email)
                .assignments(toAssignmentResList(validNow))
                .build();
    }

    // Full assignment history for the logged-in staff member (current + past), each flagged
    // with whether it's operable right now - powers a read-only history view for past events.
    public List<StaffAssignmentRes> getMyAssignments(Long staffIdentityId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toAssignmentResList(eventStaffRepository.findByStaffIdentityId(staffIdentityId));
    }

    private List<StaffAssignmentRes> toAssignmentResList(List<EventStaff> assignments) {
        LocalDateTime now = LocalDateTime.now();
        return assignments.stream()
                .map(a -> {
                    Event event = eventRepository.findById(a.getEventId()).orElse(null);
                    return StaffAssignmentRes.builder()
                            .eventStaffId(a.getId())
                            .eventId(a.getEventId())
                            .eventTitle(event != null ? event.getTitle() : null)
                            .eventRole(a.getEventRole().name())
                            .status(a.getStatus().name())
                            .validFrom(event != null ? StaffAssignmentValidator.effectiveStart(a, event) : null)
                            .validTo(event != null ? StaffAssignmentValidator.effectiveEnd(a, event) : null)
                            .currentlyValid(event != null && StaffAssignmentValidator.isOperationallyValid(a, event, now))
                            .canScanTickets(a.getEventRole() == com.uniora.ems.enums.EventRole.GATE_KEEPER || a.isCanScanTickets())
                            .build();
                })
                .toList();
    }

    private List<EventStaff> findCurrentlyValidAssignments(Long staffIdentityId) {
        LocalDateTime now = LocalDateTime.now();
        return eventStaffRepository.findByStaffIdentityId(staffIdentityId).stream()
                .filter(StaffAssignmentValidator::isLoginEligible)
                .filter(a -> {
                    Event event = eventRepository.findById(a.getEventId()).orElse(null);
                    return event != null && StaffAssignmentValidator.isOperationallyValid(a, event, now);
                })
                .toList();
    }

    // Distinguishes "never had real access" (generic message, avoids confirming the email
    // exists) from "access exists but its window hasn't started / already ended" (specific,
    // safe to disclose since this person already holds a real accepted assignment).
    private void throwNoAccessReason(Long staffIdentityId) {
        LocalDateTime now = LocalDateTime.now();
        List<EventStaff> eligible = eventStaffRepository.findByStaffIdentityId(staffIdentityId).stream()
                .filter(StaffAssignmentValidator::isLoginEligible)
                .toList();
        if (eligible.isEmpty()) {
            throw new ResourceNotFoundException("No staff access found for this email.");
        }
        boolean anyUpcoming = eligible.stream().anyMatch(a -> {
            Event event = eventRepository.findById(a.getEventId()).orElse(null);
            return event != null && now.isBefore(StaffAssignmentValidator.effectiveStart(a, event));
        });
        if (anyUpcoming) {
            throw new BadRequestException("Your staff access has not started yet. Please check back closer to the event.");
        }
        throw new BadRequestException("Your staff access for this event has expired.");
    }

    private String generateOtp() {
        return String.format("%06d", random.nextInt(1_000_000));
    }

    private String hashKey(String email) {
        return "otp:staff:hash:" + email;
    }

    private String attemptsKey(String email) {
        return "otp:staff:attempts:" + email;
    }

    private String cooldownKey(String email) {
        return "otp:staff:cooldown:" + email;
    }

    private String hourlyKey(String email) {
        return "otp:staff:hourly:" + email;
    }
}
