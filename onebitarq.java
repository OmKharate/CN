
import java.io.*;
import java.net.*;
import java.util.Scanner;


public class SenderARQ {


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        Socket s = new Socket("127.0.0.1", 3333);


        s.setSoTimeout(2000);


        DataInputStream din = new DataInputStream(s.getInputStream());


        DataOutputStream dout = new DataOutputStream(s.getOutputStream());


        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();


        int base = 0;
        int seq = 0;


        while (base < n) {


            System.out.println("\nSending Frame " + base + " (Seq " + seq + ")");


            dout.writeUTF("FRAME " + base + " " + seq);
            dout.flush();


            try {


                String ack = din.readUTF();


                System.out.println(ack + " received");


                if (ack.equals("ACK " + seq)) {


                    base++;
                    seq = 1 - seq;
                }


            } catch (SocketTimeoutException e) {


                System.out.println("Timeout for Frame " + base);
                System.out.println("Retransmitting Frame " + base);
            }
        }


        dout.writeUTF("stop");
        dout.flush();


        System.out.println("\nAll frames transmitted successfully.");


        din.close();
        dout.close();
        s.close();
        sc.close();
    }
}



import java.io.*;
import java.net.*;
import java.util.Scanner;


public class ReceiverARQ {


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        ServerSocket ss = new ServerSocket(3333);


        System.out.print("Enter frame number whose ACK is lost: ");
        int lostFrame = sc.nextInt();


        System.out.println("Waiting for sender...");


        Socket s = ss.accept();


        System.out.println("Sender connected!");


        DataInputStream din = new DataInputStream(s.getInputStream());


        DataOutputStream dout = new DataOutputStream(s.getOutputStream());


        int expected = 0;


        while (true) {


            String str = din.readUTF();


            if (str.equals("stop")) {
                break;
            }


            String[] parts = str.split(" ");


            int frame = Integer.parseInt(parts[1]);
            int seq = Integer.parseInt(parts[2]);


            if (seq == expected) {


                System.out.println("\nFrame " + frame + " received (Seq " + seq + ")");


                expected = 1 - expected;


            } else {


                System.out.println("\nDuplicate frame discarded");
            }


            if (frame == lostFrame) {


                System.out.println("ACK " + seq + " LOST!");


                lostFrame = -1;
                continue;
            }


            dout.writeUTF("ACK " + seq);
            dout.flush();


            System.out.println("ACK " + seq + " sent");
        }


        din.close();
        dout.close();
        s.close();
        ss.close();
        sc.close();


        System.out.println("Receiver stopped.");
    }
}