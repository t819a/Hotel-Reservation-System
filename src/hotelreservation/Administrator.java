
package hotelreservation;

import java.util.Scanner;

public class Administrator extends User implements Reportable {
    
    public Administrator(String username, String password) {
        super(username, password);
    }
    
    public void viewUsers(){
        HotelReservation.printNumbered(HotelReservation.userList);
    }
    
    public void viewUserDetails(int choice){
        User u = HotelReservation.userList.get(choice - 1);
        System.out.println(u.getClass().getSimpleName() + " | Username: " + u.getUsername() + " | Password: " + u.getPassword());
    }
    
    public void removeUser(int choice){
        HotelReservation.userList.remove(choice - 1);
    }
    
    @Override
    public String toString() {
        return super.toString();
    }
    
    @Override
    public void showMenu(){
        Scanner scanner = new Scanner(System.in);
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n----- Administrator Menu -----");
            System.out.println("1. View Users");
            System.out.println("2. View User Details");
            System.out.println("3. Generate Reservation Report");
            System.out.println("4. Remove User");
            System.out.println("5. View Available Rooms ");
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        viewUsers();
                        break;
                    case 2:
                        while (true) {
                            try {
                                System.out.print("Enter user number: ");
                                int userChoice = Integer.parseInt(scanner.nextLine());
                                viewUserDetails(userChoice);
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! This user does not exist. Please enter a valid number.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 3:
                        String report = generateReservationReport();
                        System.out.println("\n--- Reservation Report ---");
                        System.out.println(report);
                        break;

                    case 4:
                        while (true) {
                            try {
                                System.out.print("Enter user number to remove: ");
                                int removeChoice = Integer.parseInt(scanner.nextLine().trim());
                                removeUser(removeChoice);
                                System.out.println("User removed successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! This user number does not exist. Please enter a valid number.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 5:
                        viewAvailableRooms();
                        break;
                    case 6:
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("Invalid option. Choose between 1 and 6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error! " + e.getMessage());
            }
        }
    }
    
    @Override
    public String generateReservationReport(){
        return "";
    }
    
}
