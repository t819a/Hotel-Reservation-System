package hotelreservation;

import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;

public class Receptionist extends User {

    public Receptionist(String username, String password) {
        super(username, password);
    }

    //the following four methods 1) create a list of all requested reservations, 2) prints the list in numbered form, 3) allows the receptionist to confirm a reservation of their choice and mark the room an unavailable, and 4) vice verse
    public List<Reservation> getRequestedReservations() {
        return HotelReservation.listWithCondition(
                HotelReservation.reservationList, r -> r.getStatus() == Reservation.Status.REQUESTED);
    }

    public void viewRequestedReservations() {
        HotelReservation.printNumbered(this.getRequestedReservations());
    }

    public void confirmReservation(int choice) {
        int counter = 1;
        for (Reservation r : this.getRequestedReservations()) {
            if (counter == choice) {
                r.setStatus(Reservation.Status.CONFIRMED);
                r.getRoom().setAvailable(false);
                break;
            }
            counter++;
        }
    }

    public void rejectReservation(int choice) {
        int counter = 1;
        for (Reservation r : this.getRequestedReservations()) {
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

    public List<Reservation> getConfirmedReservations() {
        return HotelReservation.listWithCondition(HotelReservation.reservationList, r -> r.getStatus() == Reservation.Status.CONFIRMED);
    }

    public List<Reservation> getCheckedInReservations() {
        return HotelReservation.listWithCondition(HotelReservation.reservationList, r -> r.getStatus() == Reservation.Status.CHECKED_IN);
    }

    public void viewConfirmedReservations() {
        HotelReservation.printNumbered(getConfirmedReservations());
    }

    public void viewCheckedInReservations() {
        HotelReservation.printNumbered(getCheckedInReservations());
    }

    //managing check-in 
    public void checkInGuest(int choice) {
        Reservation r = getConfirmedReservations().get(choice - 1);
        r.setCheckOut(LocalDate.now());
        r.setStatus(Reservation.Status.CHECKED_IN);
    }

    //managing check-out and freeing up the room to make it available
    public void checkOutGuest(int choice) {
        Reservation r = getCheckedInReservations().get(choice - 1);
        r.setCheckOut(LocalDate.now());
        r.getRoom().setAvailable(true);
        r.setStatus(Reservation.Status.COMPLETED);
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
            System.out.println("\n----- Receptionist Menu -----");
            System.out.println("1. View Requested Reservations");
            System.out.println("2. Confirm Reservation");
            System.out.println("3. Reject Reservation");
            System.out.println("4. Manage Check-in");
            System.out.println("5. Manage Check-out");
            System.out.println("6. View Available Rooms");
            System.out.println("7. Logout");
            System.out.print("Choose an option (1-7): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        viewRequestedReservations();
                        break;
                    case 2:
                        while (true) {
                            try {
                                viewRequestedReservations();
                                System.out.print("Enter reservation choice to confirm: ");
                                int confChoice = Integer.parseInt(scanner.nextLine().trim());
                                confirmReservation(confChoice);
                                System.out.println("Reservation confirmed successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid reservation number. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 3:
                        while (true) {
                            try {
                                viewRequestedReservations();
                                System.out.print("Enter reservation choice to reject: ");
                                int rejChoice = Integer.parseInt(scanner.nextLine().trim());
                                rejectReservation(rejChoice);
                                System.out.println("Reservation rejected.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid reservation number. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 4:
                        while (true) {
                            try {
                                viewConfirmedReservations();
                                System.out.print("Enter choice to Check-in guest: ");
                                int inChoice = Integer.parseInt(scanner.nextLine().trim());
                                checkInGuest(inChoice);
                                System.out.println("Guest checked-in successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid choice. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 5:
                        while (true) {
                            try {
                                viewCheckedInReservations();
                                System.out.print("Enter choice to Check-out guest: ");
                                int outChoice = Integer.parseInt(scanner.nextLine().trim());
                                checkOutGuest(outChoice);
                                System.out.println("Guest checked-out successfully.");
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! Invalid choice. Please try again.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 6:
                        viewAvailableRooms();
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
