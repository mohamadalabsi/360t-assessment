package com.assessment;

import com.assessment.network.SocketChannel;
import com.assessment.player.Player;

import java.net.ConnectException;
import java.net.Socket;

/**
 * Responsibility: Entry point for Process 2 - the initiator (Player 1).
 *
 * Connects to the PlayerServer process via TCP, then hands the
 * connection to Player and starts the game.
 *
 * Start this process AFTER PlayerServer is already waiting.
 *
 * Includes a retry loop so that if this process starts slightly before
 * the server is ready, it waits and tries again instead of crashing.
 *
 * This class owns only network setup and resource cleanup.
 * All game logic lives in Player.
 */
public final class PlayerClient {

    private static final String HOST        = "localhost";
    private static final int    PORT        = 9000;
    private static final int    MAX_RETRIES = 10;
    private static final long   RETRY_DELAY = 500;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Part B: Player-1 (Initiator) ===");
        System.out.println("Connecting to Player-2 at " + HOST + ":" + PORT + "...");

        Socket socket = connectWithRetry();
        System.out.println("Connected to Player-2.");

        try (SocketChannel channel = new SocketChannel(socket)) {
            Player player1 = new Player("Player-1", channel, true);
            player1.play();
        }

        System.out.println("Player-1 process exiting cleanly.");
    }

    /**
      Tries to connect up to MAX_RETRIES times with a delay between
      attempts. Handles the race where the client starts slightly
      before the server finishes binding the port.
     */
    private static Socket connectWithRetry() throws Exception {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return new Socket(HOST, PORT);
            } catch (ConnectException e) {
                System.out.printf(
                        "Server not ready (attempt %d/%d) - retrying in %dms...%n",
                        attempt, MAX_RETRIES, RETRY_DELAY);
                Thread.sleep(RETRY_DELAY);
            }
        }
        throw new RuntimeException(
                "Could not connect to " + HOST + ":" + PORT
                        + " after " + MAX_RETRIES + " attempts.");
    }
}