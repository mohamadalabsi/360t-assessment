package com.assessment.network;

import com.assessment.model.Message;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Responsibility: Wraps a TCP Socket to provide a simple typed pipe
 * for sending and receiving Message objects between two separate JVM
 * processes.
 *
 * This is the network equivalent of MessageChannel from Part A.
 * The interface is intentionally similar (send / receive) so that
 * Player logic stays clean regardless of the transport used.
 *
 * How it works:
 *   ObjectOutputStream converts a Message into bytes and writes them
 *   into the TCP stream. ObjectInputStream on the other process reads
 *   those bytes and reconstructs the Message object. This works because
 *   Message implements Serializable.
 *
 * Critical construction order:
 *   ObjectOutputStream MUST be created before ObjectInputStream on
 *   BOTH sides. Here is why:
 *     - ObjectOutputStream writes a stream header immediately when
 *       constructed.
 *     - ObjectInputStream reads that header when constructed.
 *     - If both sides create ObjectInputStream first, both block
 *       waiting to read a header that neither has written. Deadlock.
 *   Solution: create ObjectOutputStream first, flush it, then create
 *   ObjectInputStream. Both PlayerServer and PlayerClient do this.
 *
 * Why reset() after each send?
 *   ObjectOutputStream caches object references to avoid sending the
 *   same object twice. Without reset(), if two messages have the same
 *   content, the second one might send a back-reference instead of
 *   actual data. reset() clears the cache after every send.
 */
public final class SocketChannel implements AutoCloseable {

    private final Socket             socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream  in;

    public SocketChannel(Socket socket) throws IOException {
        this.socket = socket;
        // OOS first - writes stream header bytes immediately
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush(); // push header to peer right now
        // OIS second - reads the peer's stream header
        this.in  = new ObjectInputStream(socket.getInputStream());
    }

    /**
     * Sends a Message to the remote player.
     * Blocks until bytes are written to the OS send buffer.
     */
    public void send(Message message) throws IOException {
        out.writeObject(message);
        out.flush();
        out.reset(); // clear object cache - fresh data every time
    }

    /**
     * Receives a Message from the remote player.
     * Blocks until a complete Message arrives.
     */
    public Message receive() throws IOException, ClassNotFoundException {
        return (Message) in.readObject();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}