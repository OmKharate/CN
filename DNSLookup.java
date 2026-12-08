
import java.net.*;
import java.util.Scanner;

public class DNSLookup {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("===== DNS LOOKUP =====");
            System.out.print("Enter IP address or domain name: ");

            String input = sc.nextLine().trim();

            InetAddress address = InetAddress.getByName(input);

            // Check whether input is an IP address
            if (input.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {

                System.out.println("\nReverse DNS Lookup");
                System.out.println("IP Address: " + input);
                System.out.println("Domain Name: " +
                        address.getCanonicalHostName());

            } else {

                System.out.println("\nForward DNS Lookup");
                System.out.println("Domain Name: " + input);
                System.out.println("IP Address: " +
                        address.getHostAddress());
            }

        } catch (UnknownHostException e) {
            System.out.println("Unable to resolve the address!");
        }

        sc.close();
    }
}
