public class hamming {
    
}
import java.net.*;
import java.util.Scanner;


public class HammingSender {


    static int calculateParity(int h[], int n, int p) {
        int parity = 0;


        for (int i = p; i <= n; i += 2 * p) {
            for (int j = i; j < i + p && j <= n; j++) {
                parity ^= h[j];
            }
        }


        return parity;
    }


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        System.out.print("Enter ASCII character: ");
        char ch = sc.nextLine().charAt(0);


        System.out.print("Enter number of data bits (7 or 8): ");
        int m = sc.nextInt();


        if ((m != 7 && m != 8) || ch > 127) {
            System.out.println("Invalid input");
            return;
        }


        // Convert character to binary
        String data = String.format("%" + m + "s",
                Integer.toBinaryString(ch)).replace(' ', '0');


        System.out.println("Original Data: " + data);


        // Calculate number of parity bits
        int r = 0;


        while ((1 << r) < m + r + 1) {
            r++;
        }


        int n = m + r;
        int h[] = new int[n + 1];


        // Insert data bits
        int index = 0;


        for (int i = n; i >= 1; i--) {
            if ((i & (i - 1)) != 0) {
                h[i] = data.charAt(index++) - '0';
            }
        }


        // Calculate parity bits
        for (int p = 1; p <= n; p *= 2) {
            h[p] = calculateParity(h, n, p);
        }


        String codeword = "";


        for (int i = n; i >= 1; i--) {
            codeword += h[i];
        }


        System.out.println("Hamming Code: " + codeword);


        // Introduce error
        System.out.print("Enter error position (0 for no error): ");
        int error = sc.nextInt();


        if (error > 0 && error <= n) {
            h[error] ^= 1;
        }


        codeword = "";


        for (int i = n; i >= 1; i--) {
            codeword += h[i];
        }


        // NETWORK COMMUNICATION


        DatagramSocket socket = new DatagramSocket();


        byte[] buffer = codeword.getBytes();


        InetAddress ip = InetAddress.getByName("127.0.0.1");


        DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length, ip, 5000);


        socket.send(packet);


        System.out.println("Transmitted Message: " + codeword);


        socket.close();
        sc.close();
    }
}


//receiver code


import java.net.*;


public class HammingReceiver {


    static int calculateParity(int h[], int n, int p) {
        int parity = 0;


        for (int i = p; i <= n; i += 2 * p) {
            for (int j = i; j < i + p && j <= n; j++) {
                parity ^= h[j];
            }
        }


        return parity;
    }


    public static void main(String[] args) throws Exception {


        // NETWORK COMMUNICATION


        DatagramSocket socket = new DatagramSocket(5000);


        byte[] buffer = new byte[1024];


        DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length);


        System.out.println("Waiting for sender...");


        socket.receive(packet);


        String received = new String(
                packet.getData(), 0, packet.getLength());


        System.out.println("Received Message: " + received);


        socket.close();


        // HAMMING CODE LOGIC


        int n = received.length();
        int h[] = new int[n + 1];


        // Store bits in reverse order
        for (int i = n; i >= 1; i--) {
            h[i] = received.charAt(n - i) - '0';
        }


        // Detect error
        int error = 0;


        for (int p = 1; p <= n; p *= 2) {
            if (calculateParity(h, n, p) != 0) {
                error += p;
            }
        }


        // Correct error
        if (error == 0) {
            System.out.println("No error detected.");
        } else if (error <= n) {
            System.out.println("Error at position: " + error);


            h[error] ^= 1;


            System.out.print("Corrected Message: ");


            for (int i = n; i >= 1; i--) {
                System.out.print(h[i]);
            }


            System.out.println();
        } else {
            System.out.println("Error cannot be corrected.");
            return;
        }


        // Extract original data
        String data = "";


        for (int i = n; i >= 1; i--) {
            if ((i & (i - 1)) != 0) {
                data += h[i];
            }
        }


        System.out.println("Original Data: " + data);


        // Convert binary to ASCII
        char ch = (char) Integer.parseInt(data, 2);


        System.out.println("Original Character: " + ch);
    }
}
