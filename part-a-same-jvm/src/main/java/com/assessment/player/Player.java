package com.assessment.player;

import com.assessment.channel.MessageChannel;
import com.assessment.model.Message;
import java.util.function.BooleanSupplier;

/**
  Responsibility: Implements the game protocol for one player.
  Runs on its own dedicated thread.

  A Player knows only:
    - its own name
    - where to read messages from  (inbox)
    - where to write messages to   (outbox)
    - whether it starts the game   (isInitiator)
    - when to stop                 (stopCondition)

  A Player does NOT know:
    - anything about the other Player
    - how the channel works internally
    - how the stop signal is produced

  Protocol - Initiator:
    1. Send "Hello" to open the game.
    2. Wait for reply.
    3. Build next message: reply content + " " + next send counter.
    4. Repeat until 10 sent and 10 received.

  Protocol - Responder:
    1. Wait for a message.
    2. Build reply: received content + " " + own send counter.
    3. Send reply.
    4. Repeat until stop condition is true.

  Message rule (requirement 3):
    reply = received.content + " " + this player's send counter
 */
public final class Player implements Runnable {

    private static final int LIMIT = 10;

    private final String          name;
    private final MessageChannel  inbox;
    private final MessageChannel  outbox;
    private final boolean         isInitiator;
    private final BooleanSupplier stopCondition;

    private int sentCount = 0;

    public Player(String name,
                  MessageChannel inbox,
                  MessageChannel outbox,
                  boolean isInitiator,
                  BooleanSupplier stopCondition) {
        this.name          = name;
        this.inbox         = inbox;
        this.outbox        = outbox;
        this.isInitiator   = isInitiator;
        this.stopCondition = stopCondition;
    }

    @Override
    public void run() {
        try {
            if (isInitiator) {
                runAsInitiator();
            } else {
                runAsResponder();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(name + " was interrupted.");
        }
        System.out.println(name + " finished. Total messages sent: " + sentCount);
    }

    // ------------------------------------------------------------------
    // Initiator: sends first, then receive/send for 10 rounds
    // ------------------------------------------------------------------

    private void runAsInitiator() throws InterruptedException {
        int received = 0;

        // Open the game
        send("Hello");

        while (received < LIMIT) {

            // Wait for the reply
            Message reply = inbox.receive();
            received++;
            System.out.printf("%s received (%d/%d): %s%n",
                    name, received, LIMIT, reply);

            // Send next message if rounds remain
            if (sentCount < LIMIT) {
                send(reply.getContent() + " " + (sentCount + 1));
            }
        }

        System.out.printf("%s: sent=%d received=%d - stop condition met.%n",
                name, sentCount, received);
    }

    // ------------------------------------------------------------------
    // Responder: receive then reply, until stop signal observed
    // ------------------------------------------------------------------

    private void runAsResponder() throws InterruptedException {
        while (!stopCondition.getAsBoolean()) {

            // Wait up to 500ms - then re-check stop condition
            // Prevents blocking forever after game ends
            Message received = inbox.tryReceive(500);

            if (received == null) {
                // Timeout - no message. Loop back and check stop condition.
                continue;
            }

            System.out.println(name + " received: " + received);

            // Build reply: received content + " " + next send counter
            send(received.getContent() + " " + (sentCount + 1));
        }

        System.out.println(name + " stop condition observed - exiting.");
    }

    // ------------------------------------------------------------------

    private void send(String content) throws InterruptedException {
        sentCount++;
        Message msg = new Message(name, content);
        System.out.printf("%s sending #%d: %s%n", name, sentCount, msg);
        outbox.send(msg);

        // Small pause so you can watch the exchange in real time.
        // Remove this in production - purely for visual clarity.
        Thread.sleep(500);
    }
}