package com.assessment.channel;

import com.assessment.model.Message;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Responsibility: Thread-safe, in-memory, one-directional pipe that
 * carries Message objects from one Player thread to another.
 *
 * Why BlockingQueue?
 *  send()      - blocks the sender if the queue is full.
 *                Player 1 cannot send message 2 before Player 2
 *                consumed message 1. Natural back-pressure.
 *  receive()   - blocks the receiver until a message arrives.
 *                No busy-waiting, no wasted CPU.
 *  tryReceive()- waits with a timeout. Used by the responder so
 *                it can periodically wake up and check if it should
 *                stop, instead of blocking forever.
 *
 * Why capacity 1?
 *  The game is strictly alternating - one message at a time per
 *  direction. Capacity 1 enforces this at the data-structure level.
 *
 */
public final class MessageChannel {

    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<>(1);

    public void send(Message message) throws InterruptedException {
        queue.put(message);
    }


    public Message receive() throws InterruptedException {
        return queue.take();
    }


    public Message tryReceive(long timeoutMs) throws InterruptedException {
        return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }
}