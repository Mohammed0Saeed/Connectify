package org.example;

import java.util.Scanner;

public class LauncherSingleThread {

    public static void startApplication() {
        Scanner input = new Scanner(System.in);
        System.out.print("Initiator's Name: ");
        String initiatorName = input.nextLine();
        System.out.print("Receiver's Name: ");
        String receiverName = input.nextLine();

        Player initiator = new Player(initiatorName, true);
        Player receiver = new Player(receiverName, false);

        while (!initiator.isFinished()) {
            initiator.sendMessage(receiver);
            receiver.sendMessage(initiator);
        }
    }
}
