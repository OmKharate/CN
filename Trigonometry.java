import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TrigonometryClient {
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
                String expression = sc.nextLine().trim();

                if (expression.equalsIgnoreCase("exit")) {
                    out.println("exit");
                    break;
                }

                // Accept sin, cos, tan followed by any integer/decimal angle
                if (!expression.matches("(?i)(sin|cos|tan)\\s+-?\\d+(\\.\\d+)?")) {
                    System.out.println(
                            "Invalid expression. Example: sin 34, cos 72.5, tan -45");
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

public class TrigonometryServer {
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

            while (true) {
                String expression = in.readLine();

                if (expression == null || expression.equalsIgnoreCase("exit")) {
                    break;
                }

                System.out.println("Client sent: " + expression);

                try {
                    double result = calculate(expression);
                    out.println(result);
                } catch (Exception e) {
                    out.println("Invalid expression");
                }
            }

            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    static double calculate(String expression) {
        String[] parts = expression.split(" ");

        String function = parts[0];
        double angle = Double.parseDouble(parts[1]);

        double radians = Math.toRadians(angle);

        switch (function) {
            case "sin":
                return Math.sin(radians);

            case "cos":
                return Math.cos(radians);

            case "tan":
                if (Math.abs(Math.cos(radians)) < 1e-10) {
                    throw new ArithmeticException("Undefined");
                }
                return Math.tan(radians);

            default:
                throw new IllegalArgumentException("Invalid function");
        }
    }
}