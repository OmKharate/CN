
import java.net.*;
import java.util.Scanner;


public class CRCSender {


    static void divide(int data[], String gen, int n, int k) {


        for (int i = 0; i <= n - k; i++) {


            if (data[i] == 1) {


                for (int j = 0; j < k; j++) {
                    data[i + j] ^= gen.charAt(j) - '0';
                }
            }
        }
    }


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        System.out.print("Enter ASCII character: ");
        char ch = sc.nextLine().charAt(0);


        System.out.print("Enter number of data bits (7 or 8): ");
        int n = sc.nextInt();


        if ((n != 7 && n != 8) || ch > 127) {
            System.out.println("Invalid input");
            return;
        }


        // Convert character to binary
        String data = String.format("%" + n + "s",
                Integer.toBinaryString(ch)).replace(' ', '0');


        System.out.println("Original Data: " + data);


        System.out.print("Enter generator: ");
        String gen = sc.next();


        if (!gen.matches("1[01]*1")) {
            System.out.println("Invalid generator");
            return;
        }


        int k = gen.length();
        int total = n + k - 1;


        // Copy data and append zeros
        int temp[] = new int[total];


        for (int i = 0; i < n; i++) {
            temp[i] = data.charAt(i) - '0';
        }


        // Perform XOR division
        divide(temp, gen, total, k);


        // Generate CRC remainder
        String crc = "";


        for (int i = n; i < total; i++) {
            crc += temp[i];
        }


        System.out.println("CRC Remainder: " + crc);


        String codeword = data + crc;


        System.out.println("CRC Codeword: " + codeword);


        // Introduce error
        System.out.print("Enter error position (0 for no error): ");
        int error = sc.nextInt();


        if (error > 0 && error <= total) {


            char bits[] = codeword.toCharArray();


            int pos = total - error;


            bits[pos] = (bits[pos] == '0') ? '1' : '0';


            codeword = new String(bits);
        }


        // NETWORK COMMUNICATION


        DatagramSocket socket = new DatagramSocket();


        byte[] buffer = codeword.getBytes();


        InetAddress ip = InetAddress.getByName("127.0.0.1");


        DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length, ip, 6000);


        socket.send(packet);


        System.out.println("Transmitted Message: " + codeword);


        socket.close();
        sc.close();
    }
}

import java.net.*;
import java.util.Scanner;


public class CRCReceiver {


    static void divide(int data[], String gen, int n, int k) {


        for (int i = 0; i <= n - k; i++) {


            if (data[i] == 1) {


                for (int j = 0; j < k; j++) {
                    data[i + j] ^= gen.charAt(j) - '0';
                }
            }
        }
    }


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        System.out.print("Enter generator: ");
        String gen = sc.next();


        if (!gen.matches("1[01]*1")) {
            System.out.println("Invalid generator");
            return;
        }


        int k = gen.length();


        // NETWORK COMMUNICATION


        DatagramSocket socket = new DatagramSocket(6000);


        byte[] buffer = new byte[1024];


        DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length);


        System.out.println("Waiting for sender...");


        socket.receive(packet);


        String received = new String(
                packet.getData(), 0, packet.getLength());


        System.out.println("Received Message: " + received);


        socket.close();


        // CRC LOGIC


        int total = received.length();
        int n = total - k + 1;


        if (n <= 0) {
            System.out.println("Invalid received message");
            return;
        }


        int temp[] = new int[total];


        for (int i = 0; i < total; i++) {
            temp[i] = received.charAt(i) - '0';
        }


        // Perform XOR division
        divide(temp, gen, total, k);


        int error = 0;


        System.out.print("Receiver Remainder: ");


        for (int i = n; i < total; i++) {


            System.out.print(temp[i]);


            if (temp[i] != 0) {
                error = 1;
            }
        }


        System.out.println();


        // Check for error
        if (error == 0) {


            System.out.println("No error detected.");


            String data = received.substring(0, n);


            System.out.println("Original Data: " + data);


            char ch = (char) Integer.parseInt(data, 2);


            System.out.println("Original Character: " + ch);


        } else {
            System.out.println("Error detected.");
        }


        sc.close();
    }
}
