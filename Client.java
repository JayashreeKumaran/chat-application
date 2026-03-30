package chatapplication;

import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Client {
    private Socket socket;
    private PrintStream out;
    private Scanner in;
    private Scanner sc;
    private String username;

    public static final String RESET = "\u001B[0m";
    public static final String CYAN = "\u001B[36m";
    public static final String SKY_BLUE = "\u001B[38;5;117m";
    public static final String WHITE = "\u001B[37m";

    private static final int CONSOLE_WIDTH = 80;
    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;\\d]*m");

    public static void main(String[] args) {
        Client client = new Client();
        client.startClient();
    }

    public void startClient() {
        try {
            socket = new Socket("localhost", 5001);
            System.out.println(CYAN + "Connected to server!" + RESET);
            System.out.println(CYAN + "Type your messages below. Enter $END to quit." + RESET);

            in = new Scanner(socket.getInputStream());
            out = new PrintStream(socket.getOutputStream());
            sc = new Scanner(System.in);

            System.out.println();
            System.out.print("Enter your username: ");
            this.username = sc.nextLine();
            System.out.println();

            out.println(username);

            Thread clientSend = new Thread(() -> sendMessages(username));
            Thread clientReceive = new Thread(() -> receiveMessages());

            clientSend.start();
            clientReceive.start();

        } catch (Exception e) {
            System.out.println("Could not connect to server.");
            e.printStackTrace();
        }
    }

    public void receiveMessages() {
        try {
            while (true) {
                if (in.hasNextLine()) {
                    String msg = in.nextLine();
                    if (msg.equals("$END")) {
                        System.out.println("Server closed the connection.");
                        socket.close();
                        break;
                    }
                    printBubble(msg, false, WHITE);
                }
            }
        } catch (Exception e) {
            System.out.println("Error while receiving messages.");
        }
    }

    public void sendMessages(String username) {
        try {
            while (true) {
                String msg = sc.nextLine();
                out.println(msg);

                if (msg.equals("$END")) {
                    System.out.println("You disconnected from the server.");
                    socket.close();
                    break;
                }
                printBubble(username + ": " + msg, true, SKY_BLUE);
            }
        } catch (Exception e) {
            System.out.println("Error while sending messages.");
        }
    }

    public void printBubble(String msg, boolean isOutgoing, String borderColor) {
        String visible = ANSI_PATTERN.matcher(msg).replaceAll("");
        int visibleLength = visible.length();

        int bubbleWidth = visibleLength + 4; 
        int padding = isOutgoing ? CONSOLE_WIDTH - bubbleWidth : 0;
        String leftPad = " ".repeat(Math.max(0, padding));

        System.out.println(borderColor + leftPad + "-".repeat(bubbleWidth) + RESET);
        System.out.println(borderColor + leftPad + "| " + msg + " |" + RESET);
        System.out.println(borderColor + leftPad + "-".repeat(bubbleWidth) + RESET);
    }
}

