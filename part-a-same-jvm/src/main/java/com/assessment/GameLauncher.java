package com.assessment;

import com.assessment.channel.MessageChannel;
import com.assessment.player.Player;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Responsibility: Application entry point for Part A.
 *
 * Pure assembler - creates all components and wires them together.
 * Contains zero game logic. All protocol decisions live in Player.
 *
 * Channel wiring:
 *   channel1to2: Player1 writes here, Player2 reads from here
 *   channel2to1: Player2 writes here, Player1 reads from here
 *
 * Stop signal flow:
 *   Player1 finishes -> wrapper sets done=true -> Player2 sees it -> exits
 */
public final class GameLauncher {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Part A: Two Players in the Same JVM ===");
        System.out.println();

        // Shared stop flag: set by Player1 wrapper, read by Player2
        AtomicBoolean done = new AtomicBoolean(false);

        // One channel per direction
        MessageChannel channel1to2 = new MessageChannel();
        MessageChannel channel2to1 = new MessageChannel();

        // Player 1 - initiator
        // stopCondition is () -> false because it controls itself by counting
        Player player1 = new Player(
                "Player-1",
                channel2to1,  // reads replies from Player-2
                channel1to2,  // writes to Player-2
                true,
                () -> false
        );

        // Player 2 - responder
        // stopCondition reads the shared done flag
        Player player2 = new Player(
                "Player-2",
                channel1to2,  // reads from Player-1
                channel2to1,  // writes replies to Player-1
                false,
                done::get
        );

        // After Player1 finishes, raise the stop flag for Player2
        Runnable player1Task = () -> {
            player1.run();
            done.set(true);
        };

        Thread thread1 = new Thread(player1Task, "Thread-Player1");
        Thread thread2 = new Thread(player2,     "Thread-Player2");

        thread2.start(); // responder waits first
        thread1.start(); // initiator fires the first message

        thread1.join();  // wait for Player1 to finish
        thread2.join();  // wait for Player2 to observe done and exit

        System.out.println();
        System.out.println("=== Game over. Both players exited cleanly. ===");
    }
}