package hotelreservation;

import java.util.Scanner;

public class Administrator extends User implements Reportable {

    public Administrator(String username, String password) {
        super(username, password);
    }

    public void viewUsers() {
        HotelReservation.printNumbered(HotelReservation.userList);
    }

    public void viewUserDetails(int choice) {
        User u = HotelReservation.userList.get(choice - 1);
        System.out.println(u.getClass().getSimpleName() + " | Username: " + u.getUsername() + " | Password: " + u.getPassword());
    }

    //when the user to be removed is a guest, any rooms reserved to them are freed
    public void removeUser(int choice) {
        User u = HotelReservation.userList.get(choice - 1);
        if(u instanceof Guest){
            for(Reservation r : HotelReservation.reservationList) {
                if (r.getGuest().getUsername().equals(u.getUsername())
                        && (r.getStatus() == Reservation.Status.REQUESTED
                        || r.getStatus() == Reservation.Status.CONFIRMED
                        || r.getStatus() == Reservation.Status.CHECKED_IN)) {
                    r.getRoom().setAvailable(true);
                }
            }
            HotelReservation.reservationList.removeIf(r -> r.getGuest().getUsername().equals(u.getUsername()));
        }
        HotelReservation.userList.remove(choice - 1);
    }

    //add room records & nightly rates
    public void addRoom(int roomNumber, double nightlyRate) {
        new Room(roomNumber, nightlyRate);
    }

    public void viewRooms() {
        HotelReservation.printNumbered(HotelReservation.roomList);
    }

    //update room number
    public void updateRoomNumber(int choice, int roomNumber) {
        HotelReservation.roomList.get(choice - 1).setRoomNumber(roomNumber);
    }

    //update nightly rates
    public void updateRoomRate(int choice, double newRate) {
        HotelReservation.roomList.get(choice - 1).setNightlyRate(newRate);
    }

    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public void showMenu() {

        Scanner scanner = new Scanner(System.in);
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n----- Administrator Menu -----");
            System.out.println("1. View Users");
            System.out.println("2. View User Details");
            System.out.println("3. Generate Reservation Report");
            System.out.println("4. Remove User");
            System.out.println("5. View Available Rooms");
            System.out.println("6. Add New Room");
            System.out.println("7. Update Room Nightly Rate");
            System.out.println("8. Update Room Number");
            System.out.println("9. Logout");
            System.out.print("Choose an option (1-9): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        viewUsers();
                        break;
                    case 2:
                        while (true) {
                            try {
                                viewUsers();
                                System.out.print("Enter user number: ");
                                int userChoice = Integer.parseInt(scanner.nextLine().trim());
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
                                viewUsers();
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
                        while (true) {
                            try {
                                System.out.print("Enter room number: ");
                                int rNum = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter nightly rate: ");
                                double rate = Double.parseDouble(scanner.nextLine().trim());

                                addRoom(rNum, rate);
                                System.out.println("Room added successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers for room and rate.");
                            }
                        }
                        break;
                    case 7:
                        while (true) {
                            try {
                                viewRooms();
                                System.out.print("Enter room choice from the list to update its rate: ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter new nightly rate: ");
                                double newRate = Double.parseDouble(scanner.nextLine().trim());

                                updateRoomRate(roomChoice, newRate);
                                System.out.println("Room rate updated successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Room does not exist. Please enter a valid number.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers.");
                            }
                        }
                        break;
                    case 8:
                        while (true) {
                            try {
                                viewRooms();
                                System.out.print("Enter room choice from the list to update its number: ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter new room number: ");
                                int newRNum = Integer.parseInt(scanner.nextLine().trim());

                                updateRoomNumber(roomChoice, newRNum);
                                System.out.println("Room number updated successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Room does not exist. Please enter a valid number.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers.");
                            }
                        }
                        break;
                    case 9:
                        loggedIn = false;
                        System.out.println("Logged out successfully.");
                        break;
                    default:
                        System.out.println("Invalid option. Choose between 1 and 9.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error! " + e.getMessage());
            }
        }
    }

    @Override
    public String generateReservationReport() {
        return "";
    }

}
