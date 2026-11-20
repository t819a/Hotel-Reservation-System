
package hotelreservation;

import java.util.*;

public class HotelReservation {

    public static void main(String[] args) {
        
        Scanner scanner = new Scanner(System.in);
        boolean exitApp = false;
        HotelData data = new HotelData();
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
            System.out.println("4. Exit Application");
            System.out.print("Choose an option (1-4): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        System.out.print("Enter Guest Username: ");
                        String guestUser = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String guestPass = scanner.nextLine().trim();

                        Guest guest = new Guest(guestUser, guestPass);
                        guest.showMenu(data);
                        break;

                    case 2:
                        System.out.print("Enter Receptionist Username: ");
                        String recUser = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String recPass = scanner.nextLine().trim();

                        Receptionist receptionist = new Receptionist(recUser, recPass);
                        receptionist.showMenu(data);
                        break;

                    case 3:
                        System.out.print("Enter Administrator Username: ");
                        String adminUser = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String adminPass = scanner.nextLine().trim();

                        Administrator admin = new Administrator(adminUser, adminPass);
                        admin.showMenu(data);
                        break;

                    case 4:
                        System.out.println("\nThank you for choosing our hotel. We hope to see you again soon!");
                        exitApp = true;
                        break;

                    default:
                        System.out.println("Invalid choice! Please enter a number between 1 and 4.");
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
    

