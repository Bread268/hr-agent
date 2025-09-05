package com.hragent;

import java.util.Scanner;
import com.hragent.agent.HRChatAgent;


public class Main {
    public static void main(String[] args) {
        HRChatAgent agent = new HRChatAgent();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Agen HR Cerdas ===");
        System.out.println("Ketik 'exit' untuk keluar.");

        while (true) {
            System.out.print("> ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Terima kasih, sampai jumpa!");
                sc.close();
                break;
            }

            String response = agent.handleInput(input);
            System.out.println(response);
        }
    }
}
