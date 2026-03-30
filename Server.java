package chatapplication;

import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private static List<String> usernames = new CopyOnWriteArrayList<>();
    private static List<PrintStream> clientOutputs = new CopyOnWriteArrayList<>();
    private Scanner sc;

    public static final String RESET = "\u001B[0m";
    public static final String CYAN = "\u001B[36m";
    public static final String SKY_BLUE = "\u001B[38;5;117m";
    public static final String PURPLE = "\u001B[35m";


    private static String getTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static void main(String args[]) {
        Server serverObj = new Server();
        serverObj.setServer();
    }

    public void setServer() {
        try (ServerSocket ss = new ServerSocket(5001)) {
            System.out.println(CYAN + "[" + getTime() + "] Server started. Waiting for clients..." + RESET);

            while (true) {
                Socket clientSocket = ss.accept();
                Scanner clientIn = new Scanner(clientSocket.getInputStream());
                PrintStream clientOut = new PrintStream(clientSocket.getOutputStream());

                String username = clientIn.nextLine();
                usernames.add(username);
                clientOutputs.add(clientOut);

                System.out.println(PURPLE + "[" + getTime() + "]" + RESET + " 🟢 " + username + " joined the chat.");

                for (PrintStream client : clientOutputs) {
                    if (!client.equals(clientOut)) {
                        client.println(PURPLE + "[" + getTime() + "] " + RESET + SKY_BLUE + username + RESET + " is now online.");
                    }
                }

                Thread clientThread = new Thread(() -> handleClient(clientSocket, clientIn, clientOut, username));
                clientThread.start();

                if (sc == null) {
                    sc = new Scanner(System.in);
                    Thread serverInputThread = new Thread(this::sendMessages);
                    serverInputThread.start();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMessages() {
        try {
            while (true) {
                String msg = sc.nextLine();

                if (msg.equals("$END")) {
                    System.out.println("[" + getTime() + "] Server shutting down...");
                    break;
                }

                if (msg.startsWith("@")) {
                    int spaceIndex = msg.indexOf(' ');
                    if (spaceIndex != -1) {
                        String targetUser = msg.substring(1, spaceIndex);
                        String privateMsg = msg.substring(spaceIndex + 1);

                        int targetIndex = usernames.indexOf(targetUser);
                        if (targetIndex != -1) {
                            clientOutputs.get(targetIndex).println(PURPLE + "[" + getTime() + "]" + RESET + " (Private) Server: " + privateMsg);
                        } else {
                            System.out.println("User " + targetUser + " not found.");
                        }
                    } else {
                        System.out.println("Invalid private message format. Use @username message");
                    }
                } else {
                    for (PrintStream clientOut : clientOutputs) {
                        clientOut.println(PURPLE + "[" + getTime() + "]" + RESET +  " Server: " + msg);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void handleClient(Socket socket, Scanner in, PrintStream out, String username) {
        try {
            while (true) {
                if (in.hasNextLine()) {
                    String msg = in.nextLine();
                    if (msg.equals("$END")) {
                        System.out.println(PURPLE + "[" + getTime() + "] " + RESET + "🔴 " + username + " disconnected.");
                        int index = clientOutputs.indexOf(out);
                        clientOutputs.remove(index);
                        usernames.remove(index);

                        for (PrintStream client : clientOutputs) {
                            client.println(PURPLE + "[" + getTime() + "] " + RESET + username + " has left the chat.");
                        }

                        socket.close();
                        break;
                    }

                    System.out.println(PURPLE + "[" + getTime() + "]" + RESET + " " + SKY_BLUE + username + RESET + ": " + msg);

                    if (msg.startsWith("@")) {
                        int spaceIndex = msg.indexOf(' ');
                        if (spaceIndex != -1) {
                            String targetUser = msg.substring(1, spaceIndex);
                            String privateMsg = msg.substring(spaceIndex + 1);

                            int targetIndex = usernames.indexOf(targetUser);
                            if (targetIndex != -1) {
                                clientOutputs.get(targetIndex).println(PURPLE + "[" + getTime() + "]" + RESET + " (Private) " + username + ": " + privateMsg);
                            } else {
                                out.println("User " + targetUser + " not found.");
                            }
                        } else {
                            out.println("Invalid private message format. Use @username message");
                        }
                    } else {
                        for (int i = 0; i < clientOutputs.size(); i++) {
                            if (!usernames.get(i).equals(username)) {
                                clientOutputs.get(i).println(PURPLE + "[" + getTime() + "] " + RESET + SKY_BLUE + username + RESET + ": " + msg);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
