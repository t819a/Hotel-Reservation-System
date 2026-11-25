
package com.mycompany.hotelreservationsystem;

import java.util.Scanner;

public class HotelReservationSystem {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        boolean exitApp = false;
        HotelData data = new HotelData();

        if (!HotelDatabase.load(data)) {
            scanner.close();
            return;
        }

        System.out.println("====================================================");
        System.out.println("       Welcome to the Hotel Reservation System      ");
        System.out.println("====================================================");

        while (!exitApp) {
            System.out.println("\n---------------------");
            System.out.println("    SYSTEM LOGIN ");
            System.out.println("---------------------");
            System.out.println("1. Login as Guest");
            System.out.println("2. Login as Receptionist");
            System.out.println("3. Login as Administrator");
            System.out.println("4. Register as Guest");
            System.out.println("5. Exit Application");
            System.out.print("Choose an option (1-5): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                    case 2:
                    case 3:
                        String roleName = choice == 1 ? "Guest" : choice == 2 ? "Receptionist" : "Administrator";
                        System.out.print("Enter " + roleName + " Username: ");
                        String username = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String password = scanner.nextLine().trim();

                        User u = data.authenticate(username, password);
                        boolean roleMatches = (choice == 1 && u instanceof Guest)
                                || (choice == 2 && u instanceof Receptionist)
                                || (choice == 3 && u instanceof Administrator);

                        if (u == null || !roleMatches) {
                            System.out.println("Invalid credentials.");
                        } else {
                            u.showMenu(data, scanner);
                            HotelDatabase.save(data); // after logout
                        }
                        break;

                    case 4:
                        // Self-registration is for guests only. Receptionists and administrators are created by an admin.
                        System.out.print("Choose a username: ");
                        String newUser = scanner.nextLine().trim();
                        System.out.print("Choose a password: ");
                        String newPass = scanner.nextLine().trim();

                        if (newUser.isEmpty() || newPass.isEmpty()) {
                            System.out.println("Username and password cannot be empty.");
                        } else if (data.findUser(newUser) != null) {
                            System.out.println("Username already exists.");
                        } else {
                            data.addUser(new Guest(newUser, newPass));
                            HotelDatabase.save(data); // after guest registration
                            System.out.println("Registered successfully. You can now log in as Guest.");
                        }
                        break;

                    case 5:
                        System.out.println("\nThank you for choosing our hotel. We hope to see you again soon!");
                        exitApp = true;
                        break;

                    default:
                        System.out.println("Invalid choice! Please enter a number between 1 and 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error! An unexpected error occurred: " + e.getMessage());
            }
        }
        scanner.close();
    }
    
}
