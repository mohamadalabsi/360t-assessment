package com.assessment.model;

/**
  Responsibility: Immutable value object that represents one message
  passed between two players.

  Carries:
    senderName - who sent this (used in logs)
    content    - the actual text

  Immutable because Message objects cross thread boundaries.
  Final fields mean no thread can modify a message after creation.
  No synchronisation needed.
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