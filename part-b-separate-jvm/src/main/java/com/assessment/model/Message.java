package com.assessment.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Responsibility: Immutable value object representing one message
 * exchanged between two players.
 *
 * Why Serializable?
 *   In Part A, Message objects were passed by reference inside one JVM.
 *   In Part B they must physically travel across the network as bytes.
 *   Java's ObjectOutputStream converts a Serializable object into a
 *   byte stream. ObjectInputStream on the other end reconstructs it.
 *   Without Serializable, the object cannot cross the process boundary.
 *
 * Why serialVersionUID?
 *   When Java deserializes an object it checks that the class version
 *   on both sides matches. Setting it explicitly to 1L prevents
 *   accidental mismatches if the class is recompiled.
 */
public final class Message implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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