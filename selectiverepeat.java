
import java.io.*;
import java.net.*;
import java.util.Scanner;


public class SenderSR {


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


        dout.writeInt(n);
        dout.flush();


        boolean[] acked = new boolean[n];


        int base = 0;


        while (base < n) {


            int end = Math.min(base + windowSize, n);


            while (base < end) {


                System.out.println("\nSending window:");


                for (int i = base; i < end; i++) {


                    if (!acked[i]) {


                        System.out.println("Sending Frame " + i);


                        dout.writeUTF("FRAME " + i);
                        dout.flush();
                    }
                }


                try {


                    while (base < end) {


                        String str = din.readUTF();


                        System.out.println(str + " received");


                        int ack = Integer.parseInt(str.split(" ")[1]);


                        acked[ack] = true;


                        while (base < end && acked[base]) {
                            base++;
                        }
                    }


                } catch (SocketTimeoutException e) {


                    System.out.println("\nTimeout for Frame " + base);


                    System.out.println(
                            "Retransmitting unacknowledged frames only");
                }
            }
        }


        dout.writeUTF("stop");
        dout.flush();


        System.out.println("\nAll frames transmitted successfully.");


        s.close();
        sc.close();
    }
}
import java.io.*;
import java.net.*;
import java.util.Scanner;


public class ReceiverSR {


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


        int n = din.readInt();


        boolean[] received = new boolean[n];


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


            if (!received[frame]) {


                received[frame] = true;


                System.out.println("\nFrame " + frame +
                        " received and buffered");


            } else {


                System.out.println("\nDuplicate frame discarded");
            }


            dout.writeUTF("ACK " + frame);
            dout.flush();


            System.out.println("ACK " + frame + " sent");


            while (expected < n && received[expected]) {


                System.out.println("Frame " + expected + " delivered");


                expected++;
            }
        }


        s.close();
        ss.close();
        sc.close();


        System.out.println("Receiver stopped.");
    }
}
