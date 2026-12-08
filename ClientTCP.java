import java.io.*;
import java.net.*;


public class ClientTCP {


    static final String SERVER_IP = "127.0.0.1";
    static final int PORT = 5000;


    public static void main(String[] args) {


        System.out.println(
            "Connecting to peer/server..."
        );


        try (
            Socket socket =
                new Socket(SERVER_IP, PORT);


            DataInputStream din =
                new DataInputStream(
                    socket.getInputStream()
                );


            DataOutputStream dout =
                new DataOutputStream(
                    socket.getOutputStream()
                )
        ) {


            System.out.println(
                "Connected to peer/server."
            );


            while (true) {


                String command = din.readUTF();


                // 1. Hello


                if (command.equals("HELLO")) {


                    String message = din.readUTF();


                    System.out.println(
                        "Message received: " + message
                    );


                    dout.writeUTF("Hello");
                    dout.flush();
                }


                // 2. File Transfer


                else if (command.equals("FILE")) {


                    String fileName =
                        din.readUTF();


                    long fileSize =
                        din.readLong();


                    System.out.println(
                        "Receiving file: " + fileName
                    );


                    System.out.println(
                        "File size: " +
                        fileSize +
                        " bytes"
                    );


                    String receivedFileName =
                        "received_" + fileName;


                    try (
                        FileOutputStream fos =
                            new FileOutputStream(
                                receivedFileName
                            )
                    ) {


                        byte[] buffer =
                            new byte[4096];


                        long remaining =
                            fileSize;


                        while (remaining > 0) {


                            int bytesToRead =
                                (int) Math.min(
                                    buffer.length,
                                    remaining
                                );


                            int bytesRead =
                                din.read(
                                    buffer,
                                    0,
                                    bytesToRead
                                );


                            if (bytesRead == -1) {


                                throw new EOFException(
                                    "Connection closed while receiving file."
                                );
                            }


                            fos.write(
                                buffer,
                                0,
                                bytesRead
                            );


                            remaining -= bytesRead;
                        }
                    }


                    System.out.println(
                        "File received: " +
                        receivedFileName
                    );


                    dout.writeUTF(
                        "File received successfully."
                    );


                    dout.flush();
                }


                // 3. Exit


                else if (command.equals("EXIT")) {


                    System.out.println(
                        "Server closed the connection."
                    );


                    break;
                }
            }


        }
        catch (Exception e) {


            System.out.println(
                "Connection error: " +
                e.getMessage()
            );
        }
    }
}
