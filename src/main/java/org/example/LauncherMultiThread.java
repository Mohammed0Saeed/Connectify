package org.example;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class LauncherMultiThread {
    public static void startApplication() {
        Scanner input = new Scanner(System.in);
        // Queue from initiator to receiver
        BlockingQueue<String> initToRec = new LinkedBlockingQueue<>();
        // Queue from receiver to initiator
        BlockingQueue<String> recToInit = new LinkedBlockingQueue<>();

        // set the names for the players
        System.out.print("Initiator's Name: ");
        String initiatorName = input.nextLine();
        System.out.print("Receiver's Name: ");
        String receiverName = input.nextLine();

        Player initiator = new Player(initiatorName, initToRec, recToInit, true);
        Player receiver = new Player(receiverName, recToInit, initToRec, false);

        // create threads for the true players
        Thread t1 = new Thread(initiator);
        Thread t2 = new Thread(receiver);

        t1.start();
        t2.start();

        try {
            t1.join(); // make sure that the threads waits for the others to execute to avoid errors
            t2.join();
        } catch (InterruptedException e) {
            System.out.println("Error occurred with threads");
        }
    }
}
