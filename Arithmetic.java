import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Arithmetic {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 8080);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.print("Enter expression: ");
                String expression = sc.nextLine();

                if (expression.equalsIgnoreCase("exit")) {
                    out.println("exit");
                    break;
                }

                if (!expression.matches("\\d+(\\.\\d+)?[+\\-*/]\\d+(\\.\\d+)?")) {
                    System.out.println("Invalid expression. Use format like 10+20");
                    continue;
                }

                out.println(expression);

                String result = in.readLine();

                System.out.println("Result: " + result);
            }

            socket.close();
            sc.close();

        } catch (ConnectException e) {
            System.out.println("Could not connect to server.");
        } catch (IOException e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
//server code

import java.io.*;
import java.net.*;

public class ArithmeticServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8080);

            System.out.println("Server is waiting for connection...");

            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            String expression = in.readLine();

            System.out.println("Client sent: " + expression);

            double result = calculate(expression);

            out.println(result);

            socket.close();
            serverSocket.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static double calculate(String expression) {
        if (expression.contains("+")) {
            String[] parts = expression.split("\\+");
            return Double.parseDouble(parts[0]) + Double.parseDouble(parts[1]);
        }

        if (expression.contains("-")) {
            String[] parts = expression.split("-");
            return Double.parseDouble(parts[0]) - Double.parseDouble(parts[1]);
        }

        if (expression.contains("*")) {
            String[] parts = expression.split("\\*");
            return Double.parseDouble(parts[0]) * Double.parseDouble(parts[1]);
        }

        if (expression.contains("/")) {
            String[] parts = expression.split("/");
            return Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
        }

        return 0;
    }
}