package org.example;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;

/**
 * Represents a participant in the message exchange system.
 * * Responsibilities:
 * 1. Maintains the state of the conversation (message counter and content).
 * 2. Implements the concatenation logic: (received message + current counter).
 * 3. Manages communication flow via thread-safe queues.
 * 4. Monitors the termination condition (10 messages sent and received).
 */

public class Player implements Runnable{
    final private String name;
    private String currentMessageInMemory; // to record the message during communication
    private int numberOfMessagesSent = 0;
    private int numberOfMessagesReceived = 0;
    private int threshold = 10;
    final private boolean isInitiator; // to check who should start the communication
    Scanner input = new Scanner(System.in); // universal scanner for all inputs needed in the methods

    BlockingQueue<String> sent; // Queue for outbox
    BlockingQueue<String> received; // Queue for inbox

    // Constructor for single thread launcher
    public Player(String name, Boolean isInitiator) {
        this.name = name;
        this.currentMessageInMemory = "";
        this.isInitiator = isInitiator;
    }

    // Constructor for multithread launcher
    public Player(String name, BlockingQueue<String> sent, BlockingQueue<String> received, boolean isInitiator) {
        this.name = name;
        this.currentMessageInMemory = "";
        this.sent = sent;
        this.received = received;
        this.isInitiator = isInitiator;
    }

    /**
     * Checks if the player is the initiator.
     * @return true if the player is the initiator.
     */
    public boolean isInitiator() {
        return isInitiator;
    }

    /**
     * Receives a message from the sender and store it in `currentMessageInMemory`. Works with single thread launcher
     * @param message the message received from the sender
     */
    public void receiveMessage(String message) {
        this.currentMessageInMemory += " " + message;
        System.out.println("["+name+"](received message): " + currentMessageInMemory);
        numberOfMessagesReceived += 1;
    }

    /**
     * Sends a message to another player and stores it in `currentMessageInMemory`. Works with single thread launcher
     * @param player the receiver of the message
     */
    public void sendMessage(Player player) {
        Scanner input = new Scanner(System.in);
        System.out.print("["+name+"](Type Message): " + currentMessageInMemory + " ");
        String message = input.nextLine();
        currentMessageInMemory += " " + message;
        numberOfMessagesSent += 1;
        player.receiveMessage(message);
    }

    /**
     * Sends a message to another player and stores it in `currentMessageInMemory`. Works with multithread launcher
     */
    public void sendMessageMT() {
        System.out.print("["+name+"](Type Message): " + currentMessageInMemory + " ");
        String message = input.nextLine();
        currentMessageInMemory += " " + message;

        try {
            sent.put(message);
            numberOfMessagesSent += 1;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a message to another player and stores it in `currentMessageInMemory`. Works with multithread launcher
     * @return true if the sender did not end the communication channel via `QUIT` poison word.
     */
    public boolean receiveMessageMT() {
        String message;
        try {
            message = received.take();
            if ("QUIT".equals(message))
                return false;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        this.currentMessageInMemory += " " + message;
        numberOfMessagesReceived += 1;
        System.out.println("["+name+"](received message): " + currentMessageInMemory);

        return true;
    }

    /**
     * Checks if the messaging threshold is reached. Works with single thread launcher
     * @return true if the threshold is reached
     */
    public boolean isFinished() {
        if (numberOfMessagesSent == threshold && numberOfMessagesReceived == threshold) {
            System.out.println("All available messages have been sent. The system will terminate.");
            return true;
        }
        return false;
    }

    /**
     * Checks if the messaging threshold is reached. Works with multithread launcher
     * @return true if the threshold is reached
     */
    public boolean isFinishedMT() {
        if (numberOfMessagesSent == threshold && numberOfMessagesReceived == threshold) {
            try {
                sent.put("QUIT");
            } catch(InterruptedException e) {
                throw new RuntimeException();
            }
            System.out.println("All available messages have been sent. The system will terminate.");
            return true;
        }
        return false;
    }


    @Override
    public void run() {
        // process for sending message
        if (isInitiator()) {
            sendMessageMT();
        }

        while (true) {
            // Check if the QUIT keyword is sent to terminate the operation
            if (!receiveMessageMT()) {
                break;
            }

            // Check if the threshold is reached
            if (isInitiator() && isFinishedMT()) {
                break;
            }

            // If the threshold is not reached yet, continue and send a message
            sendMessageMT();
        }

    }
}
