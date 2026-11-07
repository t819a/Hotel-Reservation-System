package hotelreservation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Guest extends User {

    public Guest(String username, String password) {
        super(username, password);
    }

    //the guest can search for a room using the room number. if the room does not exist, returns null
    public Room searchRoom(int roomNumber) {
        for (Room r : HotelReservation.roomList) {
            if (roomNumber == r.getRoomNumber()) {
                return r;
            }
        }
        return null;
    }

    //creates a reservation object. uses the viewAvailableRooms method in the super class to allow the guest to pick their desired room
    public void requestReservation(int choice, LocalDate checkIn, LocalDate checkOut) {
        int counter = 1;
        for (Room r : super.getAvailableRooms()) {
            if (counter == choice) {
                Reservation reservation = new Reservation(this, r, checkIn, checkOut);
                break;
            }
            counter++;
        }
    }

    //the following 3 methods are used to 1) create a list of a guest's pending reservations, 2) print the list in numbered format, 3) let the guest pick a number from the list to cancel the reservation and mark the room as available.
    public List<Reservation> getPendingReservation() {
        return HotelReservation.listWithCondition(
                HotelReservation.reservationList, r -> r.getGuest().equals(this)
                && (r.getStatus() == Reservation.Status.REQUESTED || r.getStatus() == Reservation.Status.CONFIRMED));
    }

    public void viewPendingReservations() {
        HotelReservation.printNumbered(this.getPendingReservation());
    }

    public void cancelPendingReservation(int choice) {
        int counter = 1;
        for (Reservation r : this.getPendingReservation()) {
            if (counter == choice) {
                r.setStatus(Reservation.Status.CANCELLED);
                if (r.getStatus() == Reservation.Status.CONFIRMED) {
                    r.getRoom().setAvailable(true);
                }
                break;
            }
            counter++;
        }
    }

    @Override
    public String toString() {
        return super.toString();
    }

    //allows a guest to view all their reservations
    public void viewHistory() {
        HotelReservation.print(HotelReservation.listWithCondition(HotelReservation.reservationList, r -> r.getGuest().equals(this)));
    }

    @Override
    public void showMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Guest Menu ---");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Search Room by Room Number");
            System.out.println("3. Request Reservation");
            System.out.println("4. View Pending Reservations");
            System.out.println("5. Cancel Pending Reservation");
            System.out.println("6. View Reservation History");
            System.out.println("7. Logout");
            System.out.print("Choose an option (1-7): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        viewAvailableRooms();
                        break;

                    case 2:
                        while (true) {
                            try {
                                System.out.print("Enter room number to search: ");
                                int searchRoomNum = Integer.parseInt(scanner.nextLine().trim());
                                Room foundRoom = searchRoom(searchRoomNum);

                                if (foundRoom != null) {
                                    System.out.println("Room Found: " + foundRoom.toString());
                                } else {
                                    System.out.println("Room with number " + searchRoomNum + " does not exist.");
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid room number.");
                            }
                        }
                        break;

                    case 3:
                        while (true) {
                            try {
                                viewAvailableRooms();
                                System.out.print("Enter room choice from the list to book: ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());

                                LocalDate checkIn = null;
                                while (checkIn == null) {
                                    try {
                                        System.out.print("Enter Check-in (YYYY-MM-DD): ");
                                        checkIn = LocalDate.parse(scanner.nextLine().trim());
                                    } catch (DateTimeParseException e) {
                                        System.out.println("Invalid date format! Please use YYYY-MM-DD.");
                                    }
                                }

                                LocalDate checkOut = null;
                                while (checkOut == null) {
                                    try {
                                        System.out.print("Enter Check-out (YYYY-MM-DD): ");
                                        checkOut = LocalDate.parse(scanner.nextLine().trim());
                                    } catch (DateTimeParseException e) {
                                        System.out.println("Invalid date format! Please use YYYY-MM-DD.");
                                    }
                                }

                                requestReservation(roomChoice, checkIn, checkOut);
                                System.out.println("Reservation requested successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid room choice. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;

                    case 4:
                        viewPendingReservations();
                        break;

                    case 5:
                        while (true) {
                            try {
                                viewPendingReservations();
                                System.out.print("Enter reservation choice to cancel: ");
                                int resChoice = Integer.parseInt(scanner.nextLine().trim());
                                cancelPendingReservation(resChoice);
                                System.out.println("Reservation cancelled successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid reservation choice. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;

                    case 6:
                        viewHistory();
                        break;

                    case 7:
                        loggedIn = false;
                        System.out.println("Logged out successfully.");
                        break;

                    default:
                        System.out.println("Invalid option. Choose between 1 and 7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error! " + e.getMessage());
            }
        }
    }
}
