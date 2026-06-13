/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.part3;

import java.io.*;
import java.util.Random;
import java.util.Scanner;

public class Part3{

    static Scanner input = new Scanner(System.in);

    // Arrays for the part3
    static String[] sentMessages = new String[100];
    static String[] disregardedMessages = new String[100];
    static String[] storedMessages = new String[100];
    static String[] messageHashes = new String[100];
    static String[] messageIDs = new String[100];
    static String[] recipientNumbers = new String[100]; // for report + search by recipient

    static int totalMessagesSent = 0;
    static int totalDisregarded = 0;
    static int totalStored = 0;
    static String loggedInUser = "";

    public static void main(String[] args) {
        int option;
        System.out.println("=================================");
        System.out.println(" QUICKCHAT SYSTEM");
        System.out.println("=================================");

        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choose option: ");
        option = input.nextInt();
        input.nextLine();

        switch (option) {
            case 1:
                System.out.println(registerUser(input));
                break;

            case 2:
                System.out.print("Enter username: ");
                String username = input.nextLine();
                System.out.print("Enter password: ");
                String password = input.nextLine();

                boolean loginStatus = loginUser(username, password);
                System.out.println(returnLoginStatus(loginStatus, username));

                if (loginStatus) {
                    loggedInUser = username;
                    loadStoredMessages();
                    runChatMenu();
                }
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    public static void runChatMenu() {
        System.out.println("\nWelcome to QuickChat.");
        System.out.print("How many messages would you like to send? ");
        int numberOfMessages = input.nextInt();
        input.nextLine();

        if (numberOfMessages <= 0 || numberOfMessages > 250) {
            System.out.println("Invalid message limit (1–250).");
            return;
        }

        int sentCount = 0;

        while (true) {
            System.out.println("\n========= MENU =========");
            System.out.println("1. Send Messages");
            System.out.println("2. Show Sent Messages");
            System.out.println("3. Show Disregarded Messages");
            System.out.println("4. Search/Delete Sent Message");
            System.out.println("5. Stored Messages - PART 3");
            System.out.println("6. Message Report");
            System.out.println("7. Quit");

            System.out.print("Choose option: ");
            int menuOption = input.nextInt();
            input.nextLine();

            switch (menuOption) {
                case 1:
                    if (sentCount < numberOfMessages) {
                        sentCount = sendMessage(sentCount + 1, sentCount, loggedInUser);
                    } else {
                        System.out.println("Message limit reached.");
                    }
                    break;
                case 2:
                    System.out.println(printSentMessages());
                    break;
                case 3:
                    System.out.println(printDisregardedMessages());
                    break;
                case 4:
                    sentSearchDeleteMenu();
                    break;
                case 5:
                    storedMessagesMenu();
                    break;
                case 6:
                    displayReport();
                    break;
                case 7:
                    System.out.println("Total messages sent: " + totalMessagesSent);
                    System.out.println("Goodbye.");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    // Validation 
    public static boolean checkUserName(String username) {
        return username.matches("^(?=.*_).{1,5}$");
    }

    public static boolean checkPasswordComplexity(String password) {
        String regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$";
        return password.matches(regex);
    }

    public static boolean checkCellPhoneNumber(String cellphone) {
        return cellphone.matches("^(\\+27|0)\\d{9}$"); // fixed: allows 0... for test data msg4
    }

    // Regiater
    public static String registerUser(Scanner input) {
        System.out.println("\n======= REGISTER =======");
        System.out.print("Enter username: ");
        String username = input.nextLine();
        if (!checkUserName(username)) return "Username is not correctly formatted.";

        System.out.print("Enter password: ");
        String password = input.nextLine();
        if (!checkPasswordComplexity(password)) return "Password is not correctly formatted.";

        System.out.print("Enter cell phone number: ");
        String cellphone = input.nextLine();
        if (!checkCellPhoneNumber(cellphone)) return "Cell phone number incorrectly formatted.";

        try {
            FileWriter writer = new FileWriter("users.txt", true);
            writer.write(username + "," + password + "," + cellphone + "\n");
            writer.close();
        } catch (IOException e) {
            return "Error writing to file.";
        }
        return "User registered successfully.";
    }

    // Login
    public static boolean loginUser(String username, String password) {
        try {
            File file = new File("users.txt");
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");
                if (data.length >= 2 && data[0].equals(username) && data[1].equals(password)) {
                    return true;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found. Register first.");
        }
        return false;
    }

    public static String returnLoginStatus(boolean loginStatus, String username) {
        return loginStatus? "Welcome " + username + ", it is great to see you again."
                           : "Username or password incorrect.";
    }

    // Sending message
    public static int sendMessage(int messageNumber, int sentCount, String sender) {
        Random random = new Random();
        long messageID = 1000000L + (long) (random.nextDouble() * 9000000L);

        System.out.print("Enter recipient: ");
        String recipient = input.nextLine();
        if (!checkCellPhoneNumber(recipient)) {
            System.out.println("Invalid number. Use +27XXXXXXXXX or 0XXXXXXXXX");
            return sentCount;
        }

        System.out.print("Enter message: ");
        String message = input.nextLine();
        if (message.length() > 250) {
            System.out.println("Message too long. Max 250 characters.");
            return sentCount;
        }

        String hash = createMessageHash(String.valueOf(messageID), messageNumber, message);
        System.out.println("Message Hash: " + hash);

        System.out.println("1. Send 2. Discard 3. Store");
        int choice = input.nextInt();
        input.nextLine();

        if (choice == 1) {
            sentMessages[totalMessagesSent] = message;
            recipientNumbers[totalMessagesSent] = recipient;
            messageHashes[totalMessagesSent] = hash;
            messageIDs[totalMessagesSent] = String.valueOf(messageID);
            totalMessagesSent++;
            sentCount++;
            System.out.println("Message sent successfully.");
        } else if (choice == 2) {
            disregardedMessages[totalDisregarded] = message;
            totalDisregarded++;
            sentCount++;
            System.out.println("Message discarded.");
        } else if (choice == 3) {
            storeMessageJSON(messageID, sender, recipient, message, hash);
            storedMessages[totalStored] = message;
            recipientNumbers[totalMessagesSent + totalDisregarded + totalStored] = recipient;
            messageHashes[totalMessagesSent + totalDisregarded + totalStored] = hash;
            messageIDs[totalMessagesSent + totalDisregarded + totalStored] = String.valueOf(messageID);
            totalStored++;
            sentCount++;
            System.out.println("Message stored successfully.");
        } else {
            System.out.println("Invalid choice. Message discarded.");
            disregardedMessages[totalDisregarded++] = message;
            sentCount++;
        }
        return sentCount;
    }

    public static String createMessageHash(String messageID, int messageNumber, String message) {
        String firstTwo = messageID.substring(0, 2);
        String[] words = message.trim().split("\\s+");
        String firstWord = words.length > 0 &&!words[0].isEmpty()? words[0].toUpperCase() : "NO";
        String lastWord = words.length > 0? words[words.length - 1].toUpperCase() : "TEXT";
        return firstTwo + ":" + messageNumber + ":" + firstWord + lastWord;
    }

    public static void storeMessageJSON(long messageID, String sender, String recipient, String message, String hash) {
        try {
            FileWriter writer = new FileWriter("messages.json", true);
            writer.write("{\"Sender\":\"" + sender + "\",\"MessageID\":\"" + messageID + "\",\"Recipient\":\"" + recipient +
                         "\",\"Message\":\"" + message + "\",\"Hash\":\"" + hash + "\"}\n");
            writer.close();
        } catch (IOException e) {
            System.out.println("Error storing message.");
        }
    }

    public static void loadStoredMessages() {
        File file = new File("messages.json");
        if (!file.exists()) return;
        try {
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine() && totalStored < 100) {
                String line = reader.nextLine();
                if (line.contains("\"MessageID\"")) {
                    String id = line.split("\"MessageID\":\"")[1].split("\"")[0];
                    String msg = line.split("\"Message\":\"")[1].split("\"")[0];
                    String hash = line.split("\"Hash\":\"")[1].split("\"")[0];
                    String rec = line.split("\"Recipient\":\"")[1].split("\"")[0];
                    storedMessages[totalStored] = msg;
                    recipientNumbers[totalMessagesSent + totalDisregarded + totalStored] = rec;
                    messageIDs[totalMessagesSent + totalDisregarded + totalStored] = id;
                    messageHashes[totalMessagesSent + totalDisregarded + totalStored] = hash;
                    totalStored++;
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {}
    }

    public static String printSentMessages() {
        if (totalMessagesSent == 0) return "No messages sent yet.";
        String output = "\n--- Sent Messages ---\n";
        for (int i = 0; i < totalMessagesSent; i++) {
            output += (i + 1) + ". " + sentMessages[i] + " | To: " + recipientNumbers[i] + "\n";
        }
        return output;
    }

    public static String printDisregardedMessages() {
        if (totalDisregarded == 0) return "No disregarded messages.";
        String output = "\n--- Disregarded Messages ---\n";
        for (int i = 0; i < totalDisregarded; i++) {
            output += (i + 1) + ". " + disregardedMessages[i] + "\n";
        }
        return output;
    }

    public static void sentSearchDeleteMenu() {
        System.out.println("1. Search message 2. Delete message");
        int ch = input.nextInt();
        input.nextLine();
        if (ch == 1) searchMessage();
        else if (ch == 2) deleteSentMessage();
        else System.out.println("Invalid option.");
    }

    public static void searchMessage() {
        System.out.print("Enter keyword: ");
        String keyword = input.nextLine();
        boolean found = false;
        for (int i = 0; i < totalMessagesSent; i++) {
            if (sentMessages[i]!= null && sentMessages[i].toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println("FOUND at " + (i + 1) + ": " + sentMessages[i]);
                found = true;
            }
        }
        if (!found) System.out.println("No message found.");
    }

    public static void deleteSentMessage() {
        System.out.print("Enter message number to delete 1-" + totalMessagesSent + ": ");
        int index = input.nextInt() - 1;
        input.nextLine();
        if (index >= 0 && index < totalMessagesSent) {
            for (int i = index; i < totalMessagesSent - 1; i++) {
                sentMessages[i] = sentMessages[i + 1];
                recipientNumbers[i] = recipientNumbers[i + 1];
                messageHashes[i] = messageHashes[i + 1];
                messageIDs[i] = messageIDs[i + 1];
            }
            sentMessages[totalMessagesSent - 1] = null;
            totalMessagesSent--;
            System.out.println("Message deleted.");
        } else {
            System.out.println("Invalid index.");
        }
    }

    // Store messages from a-f
    public static void storedMessagesMenu() {
        System.out.println("\n--- STORED MESSAGES REPORT ---");
        System.out.println("a. Display sender and recipient of all stored messages");
        System.out.println("b. Display longest stored message");
        System.out.println("c. Search for message by ID");
        System.out.println("d. Search for all messages by recipient");
        System.out.println("e. Delete message using message hash");
        System.out.println("f. Full stored messages report");
        System.out.print("Choose a-f: ");
        char opt = input.nextLine().toLowerCase().charAt(0);

        switch (opt) {
            case 'a': displayStoredSenderRecipient(); break;
            case 'b': displayLongestStored(); break;
            case 'c': searchStoredByID(); break;
            case 'd': searchStoredByRecipient(); break;
            case 'e': deleteStoredByHash(); break;
            case 'f': fullStoredReport(); break;
            default: System.out.println("Invalid option.");
        }
    }

    public static void displayStoredSenderRecipient() {
        if (totalStored == 0) { System.out.println("No stored messages."); return; }
        System.out.println("\nStored messages:");
        for (int i = 0; i < totalStored; i++) {
            int idx = totalMessagesSent + totalDisregarded + i;
            String id = messageIDs[idx];
            String sender = getSenderFromJSON(id);
            String rec = recipientNumbers[idx];
            System.out.println("Sender: " + sender + " | Recipient: " + rec + " | Message: " + storedMessages[i]);
        }
    }

    public static String getLongestStoredMessage() {
        if (totalStored == 0) return null;
        String longest = storedMessages[0];
        for (int i = 1; i < totalStored; i++) {
            if (storedMessages[i].length() > longest.length()) longest = storedMessages[i];
        }
        return longest;
    }

    public static void displayLongestStored() {
        String longest = getLongestStoredMessage();
        if (longest == null) { System.out.println("No stored messages."); return; }
        System.out.println("Longest message: " + longest);
    }

    public static void searchStoredByID() {
        System.out.print("Enter Message ID: ");
        String id = input.nextLine();
        for (int i = 0; i < totalStored; i++) {
            int idx = totalMessagesSent + totalDisregarded + i;
            if (messageIDs[idx].equals(id)) {
                String sender = getSenderFromJSON(id);
                System.out.println("FOUND | Sender: " + sender + " | Recipient: " + recipientNumbers[idx] + " | Message: " + storedMessages[i]);
                return;
            }
        }
        System.out.println("ID not found.");
    }

    public static void searchStoredByRecipient() {
        System.out.print("Enter recipient number: ");
        String rec = input.nextLine();
        boolean found = false;
        for (int i = 0; i < totalStored; i++) {
            int idx = totalMessagesSent + totalDisregarded + i;
            if (recipientNumbers[idx].equals(rec)) {
                System.out.println("Message: " + storedMessages[i] + " | Hash: " + messageHashes[idx]);
                found = true;
            }
        }
        if (!found) System.out.println("No messages for that recipient.");
    }

    public static void deleteStoredByHash() {
        System.out.print("Enter message hash to delete: ");
        String hash = input.nextLine();
        for (int i = 0; i < totalStored; i++) {
            int idx = totalMessagesSent + totalDisregarded + i;
            if (messageHashes[idx].equals(hash)) {
                for (int j = i; j < totalStored - 1; j++) {
                    storedMessages[j] = storedMessages[j + 1];
                    recipientNumbers[totalMessagesSent + totalDisregarded + j] = recipientNumbers[totalMessagesSent + totalDisregarded + j + 1];
                    messageIDs[totalMessagesSent + totalDisregarded + j] = messageIDs[totalMessagesSent + totalDisregarded + j + 1];
                    messageHashes[totalMessagesSent + totalDisregarded + j] = messageHashes[totalMessagesSent + totalDisregarded + j + 1];
                }
                totalStored--;
                rewriteJSON();
                System.out.println("Message deleted from storage.");
                return;
            }
        }
        System.out.println("Hash not found.");
    }

    public static void fullStoredReport() {
        if (totalStored == 0) { System.out.println("No stored messages."); return; }
        System.out.println("\n===== FULL STORED MESSAGE REPORT =====");
        for (int i = 0; i < totalStored; i++) {
            int idx = totalMessagesSent + totalDisregarded + i;
            System.out.println("Hash: " + messageHashes[idx] +
                               " | Recipient: " + recipientNumbers[idx] +
                               " | Message: " + storedMessages[i]);
        }
    }

    public static String getSenderFromJSON(String id) {
        try {
            Scanner reader = new Scanner(new File("messages.json"));
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (line.contains("\"MessageID\":\"" + id + "\"")) {
                    return line.split("\"Sender\":\"")[1].split("\"")[0];
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {}
        return "Unknown";
    }

    public static void rewriteJSON() {
        try {
            FileWriter writer = new FileWriter("messages.json", false);
            for (int i = 0; i < totalStored; i++) {
                int idx = totalMessagesSent + totalDisregarded + i;
                String id = messageIDs[idx];
                String msg = storedMessages[i];
                String hash = messageHashes[idx];
                String rec = recipientNumbers[idx];
                String sender = getSenderFromJSON(id);
                writer.write("{\"Sender\":\"" + sender + "\",\"MessageID\":\"" + id + "\",\"Recipient\":\"" + rec +
                             "\",\"Message\":\"" + msg + "\",\"Hash\":\"" + hash + "\"}\n");
            }
            writer.close();
        } catch (IOException e) {}
    }

    public static void displayReport() {
        System.out.println("\n===== MESSAGE REPORT =====");
        System.out.println("Total messages sent: " + totalMessagesSent);
        System.out.println("Total messages stored: " + totalStored);
        System.out.println("Total messages disregarded: " + totalDisregarded);
    }
}
