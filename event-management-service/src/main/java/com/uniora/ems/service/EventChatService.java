package com.uniora.ems.service;

import com.uniora.ems.chat.ChatParticipant;
import com.uniora.ems.chat.ChatSessionRegistry;
import com.uniora.ems.chat.ChatTicketService;
import com.uniora.ems.chat.WsEnvelope;
import com.uniora.ems.dto.req.ChatHistoryReq;
import com.uniora.ems.dto.res.ChatMessageRes;
import com.uniora.ems.dto.res.ChatReactionRes;
import com.uniora.ems.dto.res.ChatSeenRes;
import com.uniora.ems.dto.res.ChatUnreadRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventChatMessage;
import com.uniora.ems.entity.EventChatMessageReaction;
import com.uniora.ems.entity.EventChatReadMarker;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.enums.ChatSenderType;
import com.uniora.ems.repo.EventChatMessageReactionRepository;
import com.uniora.ems.repo.EventChatMessageRepository;
import com.uniora.ems.repo.EventChatReadMarkerRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.ems.config.AuthenticatedStaff;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventChatService {

    private static final int MAX_CONTENT_LENGTH = 2000;
    private static final int MAX_HISTORY_PAGE_SIZE = 100;

    private final EventRepository eventRepository;
    private final EventStaffRepository eventStaffRepository;
    private final StaffIdentityRepository staffIdentityRepository;
    private final EventChatMessageRepository chatMessageRepository;
    private final EventChatMessageReactionRepository reactionRepository;
    private final EventChatReadMarkerRepository readMarkerRepository;
    private final ChatTicketService chatTicketService;
    private final ChatSessionRegistry chatSessionRegistry;
    private final NotificationPublisher notificationPublisher;
    private final AuthenticatedUser authenticatedUser;
    private final AuthenticatedStaff authenticatedStaff;
    private final String className = this.getClass().getName();

    // ── Ticket issuance (one REST call per connection attempt, see ChatTicketService) ──

    public String issueOrganizerTicket(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        ChatParticipant participant = new ChatParticipant(ChatSenderType.ORGANIZER, authenticatedUser.getId(), authenticatedUser.getUsername());
        return chatTicketService.issue(eventId, participant);
    }

    public String issueStaffTicket(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        StaffIdentity identity = assertActiveStaffAndGetIdentity(eventId, authenticatedStaff.getStaffIdentityId());
        ChatParticipant participant = new ChatParticipant(ChatSenderType.STAFF, identity.getId(), identity.getFullName());
        return chatTicketService.issue(eventId, participant);
    }

    // ── History ──

    public List<ChatMessageRes> getHistoryAsOrganizer(Long eventId, ChatHistoryReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        return getHistory(eventId, req);
    }

    public List<ChatMessageRes> getHistoryAsStaff(Long eventId, ChatHistoryReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        assertActiveStaffAndGetIdentity(eventId, authenticatedStaff.getStaffIdentityId());
        return getHistory(eventId, req);
    }

    private List<ChatMessageRes> getHistory(Long eventId, ChatHistoryReq req) {
        int size = req.getSize() == null ? 30 : Math.min(req.getSize(), MAX_HISTORY_PAGE_SIZE);
        Pageable pageable = PageRequest.of(0, size);
        List<EventChatMessage> messages = req.getBeforeMessageId() == null
                ? chatMessageRepository.findByEventIdOrderByIdDesc(eventId, pageable)
                : chatMessageRepository.findByEventIdAndIdLessThanOrderByIdDesc(eventId, req.getBeforeMessageId(), pageable);
        List<Long> ids = messages.stream().map(EventChatMessage::getId).toList();
        Map<Long, List<ChatReactionRes>> reactionsByMessage = groupReactions(reactionRepository.findByMessageIdIn(ids));
        List<ChatMessageRes> result = messages.stream()
                .map(m -> toRes(m, reactionsByMessage.getOrDefault(m.getId(), List.of())))
                .collect(Collectors.toList());
        Collections.reverse(result);
        return result;
    }

    // ── Unread / read marker ──

    public ChatUnreadRes getUnreadCountAsOrganizer(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        return getUnreadCount(eventId, ChatSenderType.ORGANIZER, authenticatedUser.getId());
    }

    public ChatUnreadRes getUnreadCountAsStaff(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        assertActiveStaffAndGetIdentity(eventId, authenticatedStaff.getStaffIdentityId());
        return getUnreadCount(eventId, ChatSenderType.STAFF, authenticatedStaff.getStaffIdentityId());
    }

    private ChatUnreadRes getUnreadCount(Long eventId, ChatSenderType type, Long refId) {
        long lastRead = readMarkerRepository.findByEventIdAndParticipantTypeAndParticipantRefId(eventId, type, refId)
                .map(EventChatReadMarker::getLastReadMessageId)
                .orElse(0L);
        long unread = chatMessageRepository.countByEventIdAndIdGreaterThan(eventId, lastRead);
        return ChatUnreadRes.builder().eventId(eventId).unreadCount(unread).build();
    }

    @Transactional
    public void markReadAsOrganizer(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        markRead(eventId, ChatSenderType.ORGANIZER, authenticatedUser.getId());
    }

    @Transactional
    public void markReadAsStaff(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        assertActiveStaffAndGetIdentity(eventId, authenticatedStaff.getStaffIdentityId());
        markRead(eventId, ChatSenderType.STAFF, authenticatedStaff.getStaffIdentityId());
    }

    private void markRead(Long eventId, ChatSenderType type, Long refId) {
        Long latestId = chatMessageRepository.findByEventIdOrderByIdDesc(eventId, PageRequest.of(0, 1))
                .stream().findFirst().map(EventChatMessage::getId).orElse(null);
        if (latestId == null) {
            return;
        }
        EventChatReadMarker marker = readMarkerRepository.findByEventIdAndParticipantTypeAndParticipantRefId(eventId, type, refId)
                .orElseGet(() -> EventChatReadMarker.builder().eventId(eventId).participantType(type).participantRefId(refId).build());
        marker.setLastReadMessageId(latestId);
        marker.setUpdatedDate(LocalDateTime.now());
        readMarkerRepository.save(marker);
        chatSessionRegistry.broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.SEEN_UPDATE, computeSeen(eventId)));
    }

    // ── Seen indicator: "seen by everyone else", not a per-viewer receipt (see ChatSeenRes). ──

    public ChatSeenRes getSeenAsOrganizer(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        return computeSeen(eventId);
    }

    public ChatSeenRes getSeenAsStaff(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        assertActiveStaffAndGetIdentity(eventId, authenticatedStaff.getStaffIdentityId());
        return computeSeen(eventId);
    }

    private ChatSeenRes computeSeen(Long eventId) {
        Event event = eventRepository.findById(eventId).orElse(null);
        if (event == null) {
            return ChatSeenRes.builder().eventId(eventId).seenUpToId(0).build();
        }
        long min = readMarkerRepository.findByEventIdAndParticipantTypeAndParticipantRefId(eventId, ChatSenderType.ORGANIZER, event.getOrganizerId())
                .map(EventChatReadMarker::getLastReadMessageId)
                .orElse(0L);
        LocalDateTime now = LocalDateTime.now();
        for (EventStaff assignment : eventStaffRepository.findByEventId(eventId)) {
            if (!StaffAssignmentValidator.isOperationallyValid(assignment, event, now)) {
                continue;
            }
            long staffRead = readMarkerRepository.findByEventIdAndParticipantTypeAndParticipantRefId(eventId, ChatSenderType.STAFF, assignment.getStaffIdentityId())
                    .map(EventChatReadMarker::getLastReadMessageId)
                    .orElse(0L);
            min = Math.min(min, staffRead);
        }
        return ChatSeenRes.builder().eventId(eventId).seenUpToId(min).build();
    }

    // ── Sending / editing / deleting / reacting — all called by the WS handler, not exposed as
    // REST endpoints. A live socket already proved identity + access at handshake time via the
    // ticket. ──

    @Transactional
    public ChatMessageRes sendMessage(Long eventId, ChatParticipant sender, String content, Long replyToId,
                                       Long attachmentId, String attachmentName, String attachmentType, Long attachmentSize) {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isBlank() && attachmentId == null) {
            throw new BadRequestException("Message cannot be empty");
        }
        if (trimmed.length() > MAX_CONTENT_LENGTH) {
            throw new BadRequestException("Message is too long (max " + MAX_CONTENT_LENGTH + " characters)");
        }

        EventChatMessage.EventChatMessageBuilder builder = EventChatMessage.builder()
                .eventId(eventId)
                .senderType(sender.getType())
                .senderRefId(sender.getRefId())
                .senderName(sender.getName())
                .content(trimmed)
                .createdDate(LocalDateTime.now())
                .attachmentId(attachmentId)
                .attachmentName(attachmentName)
                .attachmentType(attachmentType)
                .attachmentSize(attachmentSize);

        if (replyToId != null) {
            chatMessageRepository.findByIdAndEventId(replyToId, eventId).ifPresent(original -> {
                builder.replyToId(original.getId());
                builder.replyToSenderName(original.getSenderName());
                builder.replyToContent(truncateForReply(original));
            });
        }

        EventChatMessage message = chatMessageRepository.save(builder.build());

        ChatMessageRes res = toRes(message, List.of());
        chatSessionRegistry.broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.CHAT_MESSAGE, res));
        notifyOfflineMembers(eventId, sender);
        return res;
    }

    private String truncateForReply(EventChatMessage original) {
        if (original.isDeleted()) {
            return "This message was deleted";
        }
        if (!original.getContent().isBlank()) {
            return original.getContent().length() > 120 ? original.getContent().substring(0, 120) + "…" : original.getContent();
        }
        return original.getAttachmentName() != null ? original.getAttachmentName() : "";
    }

    @Transactional
    public ChatMessageRes editMessage(Long eventId, ChatParticipant sender, Long messageId, String content) {
        EventChatMessage message = chatMessageRepository.findByIdAndEventId(messageId, eventId)
                .orElseThrow(() -> new BadRequestException("Message not found"));
        assertIsSender(message, sender);
        if (message.isDeleted()) {
            throw new BadRequestException("Cannot edit a deleted message");
        }
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isBlank()) {
            throw new BadRequestException("Message cannot be empty");
        }
        if (trimmed.length() > MAX_CONTENT_LENGTH) {
            throw new BadRequestException("Message is too long (max " + MAX_CONTENT_LENGTH + " characters)");
        }
        message.setContent(trimmed);
        message.setEditedDate(LocalDateTime.now());
        message = chatMessageRepository.save(message);

        ChatMessageRes res = toRes(message, groupReactions(reactionRepository.findByMessageId(messageId)).getOrDefault(messageId, List.of()));
        chatSessionRegistry.broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.MESSAGE_EDITED, res));
        return res;
    }

    @Transactional
    public void deleteMessage(Long eventId, ChatParticipant sender, Long messageId) {
        EventChatMessage message = chatMessageRepository.findByIdAndEventId(messageId, eventId)
                .orElseThrow(() -> new BadRequestException("Message not found"));
        assertIsSender(message, sender);
        message.setDeleted(true);
        message.setContent("");
        message.setAttachmentId(null);
        message.setAttachmentName(null);
        message.setAttachmentType(null);
        message.setAttachmentSize(null);
        chatMessageRepository.save(message);
        chatSessionRegistry.broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.MESSAGE_DELETED, Map.of("id", messageId)));
    }

    @Transactional
    public void toggleReaction(Long eventId, ChatParticipant participant, Long messageId, String emoji) {
        if (emoji == null || emoji.isBlank() || emoji.length() > 8) {
            throw new BadRequestException("Invalid reaction");
        }
        chatMessageRepository.findByIdAndEventId(messageId, eventId)
                .orElseThrow(() -> new BadRequestException("Message not found"));

        reactionRepository.findByMessageIdAndParticipantTypeAndParticipantRefIdAndEmoji(messageId, participant.getType(), participant.getRefId(), emoji)
                .ifPresentOrElse(
                        reactionRepository::delete,
                        () -> reactionRepository.save(EventChatMessageReaction.builder()
                                .messageId(messageId)
                                .participantType(participant.getType())
                                .participantRefId(participant.getRefId())
                                .participantName(participant.getName())
                                .emoji(emoji)
                                .createdDate(LocalDateTime.now())
                                .build())
                );

        List<ChatReactionRes> reactions = groupReactions(reactionRepository.findByMessageId(messageId)).getOrDefault(messageId, List.of());
        chatSessionRegistry.broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.REACTION_UPDATED,
                Map.of("messageId", messageId, "reactions", reactions)));
    }

    private void assertIsSender(EventChatMessage message, ChatParticipant sender) {
        if (message.getSenderType() != sender.getType() || !message.getSenderRefId().equals(sender.getRefId())) {
            throw new AccessDeniedException("You can only modify your own messages");
        }
    }

    private Map<Long, List<ChatReactionRes>> groupReactions(List<EventChatMessageReaction> reactions) {
        Map<Long, Map<String, List<EventChatMessageReaction>>> byMessageThenEmoji = reactions.stream()
                .collect(Collectors.groupingBy(EventChatMessageReaction::getMessageId, LinkedHashMap::new,
                        Collectors.groupingBy(EventChatMessageReaction::getEmoji, LinkedHashMap::new, Collectors.toList())));
        Map<Long, List<ChatReactionRes>> result = new LinkedHashMap<>();
        byMessageThenEmoji.forEach((messageId, byEmoji) -> result.put(messageId, byEmoji.entrySet().stream()
                .map(e -> ChatReactionRes.builder()
                        .emoji(e.getKey())
                        .count(e.getValue().size())
                        .reactorKeys(e.getValue().stream().map(r -> r.getParticipantType() + ":" + r.getParticipantRefId()).toList())
                        .build())
                .toList()));
        return result;
    }

    // Notifies members who aren't currently connected to this room AND don't already have an
    // outstanding unread message - avoids emailing every message in a fast conversation, only
    // the first one since they last read.
    private void notifyOfflineMembers(Long eventId, ChatParticipant sender) {
        Event event = eventRepository.findById(eventId).orElse(null);
        if (event == null) {
            return;
        }

        if (sender.getType() != ChatSenderType.ORGANIZER
                && !chatSessionRegistry.isConnected(eventId, ChatSenderType.ORGANIZER, event.getOrganizerId())) {
            notifyIfFirstUnread(eventId, ChatSenderType.ORGANIZER, event.getOrganizerId(), event, sender, null, null);
        }

        LocalDateTime now = LocalDateTime.now();
        for (EventStaff assignment : eventStaffRepository.findByEventId(eventId)) {
            if (!StaffAssignmentValidator.isOperationallyValid(assignment, event, now)) {
                continue;
            }
            Long staffIdentityId = assignment.getStaffIdentityId();
            boolean isSender = sender.getType() == ChatSenderType.STAFF && sender.getRefId().equals(staffIdentityId);
            if (isSender || chatSessionRegistry.isConnected(eventId, ChatSenderType.STAFF, staffIdentityId)) {
                continue;
            }
            StaffIdentity identity = staffIdentityRepository.findById(staffIdentityId).orElse(null);
            if (identity != null) {
                notifyIfFirstUnread(eventId, ChatSenderType.STAFF, staffIdentityId, event, sender,
                        identity.getNormalizedEmail(), identity.getFullName());
            }
        }
    }

    private void notifyIfFirstUnread(Long eventId, ChatSenderType recipientType, Long recipientRefId, Event event,
                                      ChatParticipant sender, String recipientEmail, String recipientName) {
        long lastRead = readMarkerRepository.findByEventIdAndParticipantTypeAndParticipantRefId(eventId, recipientType, recipientRefId)
                .map(EventChatReadMarker::getLastReadMessageId)
                .orElse(0L);
        // -1 excludes the message that was just persisted (the one triggering this notification).
        long unreadBefore = chatMessageRepository.countByEventIdAndIdGreaterThan(eventId, lastRead) - 1;
        if (unreadBefore > 0) {
            return;
        }

        NotificationEvent.NotificationEventBuilder builder = NotificationEvent.builder()
                .templateName(NotificationTemplateName.EVENT_CHAT_MESSAGE)
                .variables(Map.of("eventTitle", event.getTitle(), "senderName", sender.getName()));
        if (recipientType == ChatSenderType.ORGANIZER) {
            builder.userId(recipientRefId).channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP));
        } else {
            builder.recipientEmail(recipientEmail).recipientName(recipientName)
                    .channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP));
        }
        notificationPublisher.publish(builder.build());
    }

    // ── Access checks ──

    private void assertIsOrganizer(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("Only the event organizer can access this event's chat");
        }
    }

    private StaffIdentity assertActiveStaffAndGetIdentity(Long eventId, Long staffIdentityId) {
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        LocalDateTime now = LocalDateTime.now();
        boolean valid = eventStaffRepository.findByEventIdAndStaffIdentityId(eventId, staffIdentityId).stream()
                .anyMatch(a -> StaffAssignmentValidator.isOperationallyValid(a, event, now));
        if (!valid) {
            throw new AccessDeniedException("You do not have access to this event's chat");
        }
        return EntityLookupUtil.findByIdOrThrow(staffIdentityRepository, staffIdentityId, "Staff identity");
    }

    private ChatMessageRes toRes(EventChatMessage m, List<ChatReactionRes> reactions) {
        return ChatMessageRes.builder()
                .id(m.getId())
                .eventId(m.getEventId())
                .senderType(m.getSenderType())
                .senderRefId(m.getSenderRefId())
                .senderName(m.getSenderName())
                .content(m.getContent())
                .createdDate(m.getCreatedDate())
                .replyToId(m.getReplyToId())
                .replyToSenderName(m.getReplyToSenderName())
                .replyToContent(m.getReplyToContent())
                .attachmentId(m.getAttachmentId())
                .attachmentName(m.getAttachmentName())
                .attachmentType(m.getAttachmentType())
                .attachmentSize(m.getAttachmentSize())
                .edited(m.getEditedDate() != null)
                .deleted(m.isDeleted())
                .reactions(reactions)
                .build();
    }
}
