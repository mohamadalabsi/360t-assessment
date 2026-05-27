package com.assessment;

import com.assessment.network.SocketChannel;
import com.assessment.player.Player;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * Responsibility: Entry point for Process 1 - the responder (Player 2).
 *
 * Binds a ServerSocket on port 9000, waits for PlayerClient to connect,
 * then hands the connection to Player and starts the game.
 *
 * Start this process FIRST. It will print a waiting message and block
 * until PlayerClient connects.
 *
 * This class owns only network setup and resource cleanup.
 * All game logic lives in Player.
 */
public final class PlayerServer {

    private static final int PORT = 9000;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Part B: Player-2 (Responder) ===");
        System.out.println("Listening on port " + PORT + "...");
        System.out.println("Waiting for Player-1 to connect...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            // Blocks here until PlayerClient connects
            Socket socket = serverSocket.accept();

            System.out.println("Player-1 connected from "
                    + socket.getInetAddress() + ":" + socket.getPort());

            try (SocketChannel channel = new SocketChannel(socket)) {
                Player player2 = new Player("Player-2", channel, false);
                player2.play();
            }
        }

        System.out.println("Player-2 process exiting cleanly.");
    }
}