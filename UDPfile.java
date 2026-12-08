public class UDPfile {
    
}

import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPSender {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter receiver IP address: ");
        String ip = sc.nextLine();

        System.out.print("Enter file path: ");
        String path = sc.nextLine();

        File file = new File(path);

        if (!file.exists() || !file.isFile()) {
            System.out.println("File not found!");
            return;
        }

        String name = file.getName().toLowerCase();

        if (!(name.endsWith(".py") ||
              name.endsWith(".java") ||
              name.endsWith(".js") ||
              name.endsWith(".txt") ||
              name.endsWith(".mp3") ||
              name.endsWith(".wav") ||
              name.endsWith(".m4a") ||
              name.endsWith(".mp4") ||
              name.endsWith(".avi") ||
              name.endsWith(".mkv"))) {

            System.out.println("Unsupported file type!");
            return;
        }

        DatagramSocket socket = new DatagramSocket();

        InetAddress address = InetAddress.getByName(ip);

        // Send file name and file size
        String info = file.getName() + "|" + file.length();

        byte[] infoData = info.getBytes();

        DatagramPacket infoPacket =
            new DatagramPacket(infoData, infoData.length,
                               address, 5000);

        socket.send(infoPacket);

        // Send file data
        FileInputStream fis = new FileInputStream(file);

        byte[] buffer = new byte[1024];

        int bytesRead;

        while ((bytesRead = fis.read(buffer)) != -1) {

            DatagramPacket packet =
                new DatagramPacket(buffer, bytesRead,
                                   address, 5000);

            socket.send(packet);
        }

        fis.close();
        socket.close();
        sc.close();

        System.out.println("File sent successfully!");
    }
}
//server code

import java.net.*;
import java.io.*;

public class UDPReceiver {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);

        System.out.println("Waiting for file...");

        // Receive file information
        byte[] infoBuffer = new byte[1024];

        DatagramPacket infoPacket =
            new DatagramPacket(infoBuffer, infoBuffer.length);

        socket.receive(infoPacket);

        String info = new String(
            infoPacket.getData(), 0, infoPacket.getLength()
        );

        String[] details = info.split("\\|", 2);

        String fileName = details[0];
        long fileSize = Long.parseLong(details[1]);

        System.out.println("Receiving: " + fileName);

        // Receive file data
        FileOutputStream fos =
            new FileOutputStream("received_" + fileName);

        long received = 0;

        while (received < fileSize) {

            byte[] buffer = new byte[1024];

            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            fos.write(packet.getData(), 0, packet.getLength());

            received += packet.getLength();
        }

        fos.close();
        socket.close();

        System.out.println("File received successfully!");
        System.out.println("Saved as: received_" + fileName);
    }
}
