
import java.io.*;
import java.net.*;
import java.util.Scanner;


public class SenderGBN {


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        Socket s = new Socket("127.0.0.1", 3333);


        s.setSoTimeout(2000);


        DataInputStream din =
                new DataInputStream(s.getInputStream());


        DataOutputStream dout =
                new DataOutputStream(s.getOutputStream());


        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();


        System.out.print("Enter window size: ");
        int windowSize = sc.nextInt();


        int base = 0;


        while (base < n) {


            int end = Math.min(base + windowSize, n);


            while (base < end) {


                System.out.println("\nSending window:");


                for (int i = base; i < end; i++) {


                    System.out.println("Sending Frame " + i);


                    dout.writeUTF("FRAME " + i);
                    dout.flush();
                }


                try {


                    while (base < end) {


                        String str = din.readUTF();


                        System.out.println(str + " received");


                        int ack = Integer.parseInt(str.split(" ")[1]);


                        if (ack >= base && ack < end) {


                            base = ack + 1;
                        }
                    }


                } catch (SocketTimeoutException e) {


                    System.out.println("\nTimeout for Frame " + base);


                    System.out.println(
                            "Go-Back-N: Retransmitting from Frame " + base);
                }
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




//receiver code
import java.io.*;
import java.net.*;
import java.util.Scanner;


public class ReceiverGBN {


    public static void main(String[] args) throws Exception {


        Scanner sc = new Scanner(System.in);


        ServerSocket ss = new ServerSocket(3333);


        System.out.print("Enter frame number to simulate loss: ");
        int lostFrame = sc.nextInt();


        System.out.println("Waiting for sender...");


        Socket s = ss.accept();


        System.out.println("Sender connected!");


        DataInputStream din =
                new DataInputStream(s.getInputStream());


        DataOutputStream dout =
                new DataOutputStream(s.getOutputStream());


        int expected = 0;


        while (true) {


            String str = din.readUTF();


            if (str.equals("stop")) {
                break;
            }


            int frame = Integer.parseInt(str.split(" ")[1]);


            if (frame == lostFrame) {


                System.out.println("\nFrame " + frame + " LOST!");


                lostFrame = -1;
                continue;
            }


            if (frame == expected) {


                System.out.println("\nFrame " + frame + " received");


                expected++;


            } else {


                System.out.println("\nFrame " + frame +
                        " discarded (waiting for Frame " + expected + ")");
            }


            dout.writeUTF("ACK " + (expected - 1));
            dout.flush();


            System.out.println("ACK " + (expected - 1) + " sent");
        }


        din.close();
        dout.close();
        s.close();
        ss.close();
        sc.close();


        System.out.println("Receiver stopped.");
    }
}
