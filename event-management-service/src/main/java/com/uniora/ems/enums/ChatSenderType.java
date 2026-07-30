package com.uniora.ems.enums;

// Who a chat participant/message-sender is. SYSTEM is used for auto-generated messages
// (e.g. "X joined the team") - never has a refId a client needs to resolve.
public enum ChatSenderType {
    ORGANIZER, STAFF, SYSTEM
}
