
package hotelreservation;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

public class HotelReservation {

    //public static lists of all users, rooms, and reservations. objects are added to these lists automatically when they are created.
    public static ArrayList<User> userList = new ArrayList<>();
    public static ArrayList<Room> roomList = new ArrayList<>();
    public static ArrayList<Reservation> reservationList = new ArrayList<>();
    
    //returns a modified list with a certain condition. when specifying a concition, i used lambda notation (element -> condition).
    public static <E> List<E> listWithCondition(List<E> list, Predicate<E> condition) {
        List<E> result = new ArrayList<>();
        for (E e : list){
            if (condition.test(e))
                result.add(e);
        }
        return result;
    }
    
    //prints a list
    public static <E> void print(List<E> list){
        for(E e : list){
            System.out.println(e);
        }
    }
    
    //prints a numbered list. useful for when we need the user to choose from a list, so they only need to input a number.
    public static <E> void printNumbered(List<E> list){
        int counter = 1;
        for(E e : list){
            System.out.println(counter++ + ". " + e);
        }
    }
    
    
    public static void main(String[] args) {
        
        Scanner scanner = new Scanner(System.in);
        boolean exitApp = false;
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
                        guest.showMenu();
                        break;

                    case 2:
                        System.out.print("Enter Receptionist Username: ");
                        String recUser = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String recPass = scanner.nextLine().trim();

                        Receptionist receptionist = new Receptionist(recUser, recPass);
                        receptionist.showMenu();
                        break;

                    case 3:
                        System.out.print("Enter Administrator Username: ");
                        String adminUser = scanner.nextLine().trim();
                        System.out.print("Enter Password: ");
                        String adminPass = scanner.nextLine().trim();

                        Administrator admin = new Administrator(adminUser, adminPass);
                        admin.showMenu();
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
    

