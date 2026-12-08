
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPChat {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your port number: ");
        int myPort = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter peer IP address: ");
        String ip = sc.nextLine();

        System.out.print("Enter peer port number: ");
        int peerPort = sc.nextInt();

        DatagramSocket socket = new DatagramSocket(myPort);

        InetAddress address = InetAddress.getByName(ip);

        System.out.println("Chat started! Type exit to stop.");

        // Sender thread
        Thread sender = new Thread(() -> {

            try {
                Scanner input = new Scanner(System.in);

                while (true) {

                    String msg = input.nextLine();

                    byte[] data = msg.getBytes();

                    DatagramPacket packet =
                        new DatagramPacket(data, data.length,
                                           address, peerPort);

                    socket.send(packet);

                    if (msg.equalsIgnoreCase("exit")) {
                        socket.close();
                        break;
                    }
                }

            } catch (Exception e) {
                System.out.println("Sender stopped.");
            }
        });

        sender.setDaemon(true);
        sender.start();

        // Receiver (main thread)
        try {
            while (true) {

                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                String msg = new String(
                    packet.getData(), 0, packet.getLength()
                );

                System.out.println("Peer: " + msg);

                if (msg.equalsIgnoreCase("exit")) {
                    socket.close();
                    break;
                }
            }

        } catch (SocketException e) {
            System.out.println("Chat ended.");
        }

        sc.close();
    }
}
//Enter your port number: 5000
//Enter peer IP address: 127.0.0.1
//Enter peer port number: 5001

//wireshark udp.port == 5000 || udp.port == 5001