package com.assessment.model;

/**
 * Responsibility: Immutable value object that represents one message
 * passed between two players.
 *
 * Carries:
 *  senderName - who sent this (used in logs)
 *  content    - the actual text
 *
 *
 */
public final class Message {

    private final String senderName;
    private final String content;

    public Message(String senderName, String content) {
        this.senderName = senderName;
        this.content    = content;
    }

    public String getSenderName() { return senderName; }
    public String getContent()    { return content; }

    @Override
    public String toString() {
        return "[" + senderName + "] \"" + content + "\"";
    }
}