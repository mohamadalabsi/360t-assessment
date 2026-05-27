package com.assessment.player;

import com.assessment.model.Message;
import com.assessment.network.SocketChannel;

import java.io.IOException;

/**
 * Responsibility: Implements the game protocol for one player running
 * in its own separate JVM process.
 *
 * The game logic is identical to Part A. Only two things differ:
 *
 *   1. Transport: uses SocketChannel (TCP) instead of MessageChannel
 *      (BlockingQueue). The game rules do not change.
 *
 *   2. Stop signal: Part A used a shared AtomicBoolean between threads.
 *      Across separate processes there is no shared memory, so we use
 *      a protocol sentinel instead. When the initiator finishes 10
 *      rounds it sends a Message with content "DONE". The responder
 *      detects this and exits cleanly.
 *
 * Message rule (requirement 3):
 *   reply = received content + " " + this player's send counter
 */
public final class Player {

    // Sentinel value that signals the end of the game
    public static final String DONE  = "DONE";
    private static final int   LIMIT = 10;

    private final String        name;
    private final SocketChannel channel;
    private final boolean       isInitiator;

    private int sentCount = 0;

    public Player(String name, SocketChannel channel, boolean isInitiator) {
        this.name        = name;
        this.channel     = channel;
        this.isInitiator = isInitiator;
    }

    /**
     * Starts playing. Blocks until the game is complete.
     */
    public void play() throws IOException, ClassNotFoundException {
        if (isInitiator) {
            playAsInitiator();
        } else {
            playAsResponder();
        }
        System.out.println(name + " finished. Total messages sent: " + sentCount);
    }

    // ------------------------------------------------------------------
    // Initiator: sends first, receive/send for 10 rounds, then DONE
    // ------------------------------------------------------------------

    private void playAsInitiator() throws IOException, ClassNotFoundException {
        int received = 0;

        // Open the game
        send("Hello");

        while (received < LIMIT) {
            Message reply = channel.receive();
            received++;

            System.out.printf("%s received (%d/%d): %s%n",
                    name, received, LIMIT, reply);

            if (sentCount < LIMIT) {
                send(reply.getContent() + " " + (sentCount + 1));
            }
        }

        // Tell the responder the game is over
        System.out.println(name + ": 10 rounds complete - sending DONE.");
        channel.send(new Message(name, DONE));

        System.out.printf("%s: sent=%d received=%d - stop condition met.%n",
                name, sentCount, received);
    }

    // ------------------------------------------------------------------
    // Responder: receive then reply, until DONE sentinel arrives
    // ------------------------------------------------------------------

    private void playAsResponder() throws IOException, ClassNotFoundException {
        while (true) {
            Message received = channel.receive();

            // Check for stop sentinel
            if (DONE.equals(received.getContent())) {
                System.out.println(name + " received DONE - exiting.");
                break;
            }

            System.out.println(name + " received: " + received);

            send(received.getContent() + " " + (sentCount + 1));
        }
    }

    // ------------------------------------------------------------------

    private void send(String content) throws IOException {
        sentCount++;
        Message msg = new Message(name, content);
        System.out.printf("%s sending #%d: %s%n", name, sentCount, msg);
        channel.send(msg);

        // Visual delay - same as Part A
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}