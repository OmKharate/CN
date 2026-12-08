import java.io.*;
import java.net.*;


public class ServerTCP {


    static final int PORT = 5000;


    public static void main(String[] args) {


        System.out.println("Server started.");
        System.out.println(
            "Waiting for peer connection on port " + PORT + "..."
        );


        try (
            ServerSocket serverSocket = new ServerSocket(PORT);
            Socket socket = serverSocket.accept();


            DataInputStream din =
                new DataInputStream(socket.getInputStream());


            DataOutputStream dout =
                new DataOutputStream(socket.getOutputStream());


            BufferedReader br =
                new BufferedReader(new InputStreamReader(System.in))
        ) {


            System.out.println(
                "Peer connected: " +
                socket.getInetAddress().getHostAddress()
            );


            while (true) {


                System.out.println();
                System.out.println("--- TCP PEER MENU ---");
                System.out.println("1. Say Hello");
                System.out.println("2. File Transfer");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");


                String choice = br.readLine();


                // 1. Hello


                if (choice.equals("1")) {


                    System.out.print("Enter message: ");
                    String message = br.readLine();


                    dout.writeUTF("HELLO");


                    dout.writeUTF(message);


                    dout.flush();


                    String response = din.readUTF();


                    System.out.println(
                        "Peer: " + response
                    );
                }


                // 2. File Transfer


                else if (choice.equals("2")) {


                    System.out.print("Enter file path: ");
                    String filePath = br.readLine();


                    File file = new File(filePath);


                    if (!file.exists() || !file.isFile()) {


                        System.out.println("File not found.");


                        dout.writeUTF("FILE_ERROR");
                        dout.flush();


                        continue;
                    }


                    dout.writeUTF("FILE");


                    dout.writeUTF(file.getName());


                    dout.writeLong(file.length());


                    dout.flush();


                    try (
                        FileInputStream fis =
                            new FileInputStream(file)
                    ) {


                        byte[] buffer = new byte[4096];


                        int bytesRead;


                        while (
                            (bytesRead = fis.read(buffer)) != -1
                        ) {
                            dout.write(
                                buffer,
                                0,
                                bytesRead
                            );
                        }
                        dout.flush();
                    }


                    System.out.println(
                        "File sent successfully."
                    );


                    String response = din.readUTF();


                    System.out.println(
                        "Peer response: " + response
                    );
                }


                // 3. Exit


                else if (choice.equals("3")) {


                    dout.writeUTF("EXIT");
                    dout.flush();


                    System.out.println(
                        "Connection closed."
                    );


                    break;
                }




                else {


                    System.out.println(
                        "Invalid choice."
                    );
                }
            }


        }
        catch (Exception e) {


            System.out.println(
                "Error: " + e.getMessage()
            );
        }
    }
}
