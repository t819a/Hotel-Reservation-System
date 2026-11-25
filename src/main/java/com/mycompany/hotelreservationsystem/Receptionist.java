
package com.mycompany.hotelreservationsystem;

import java.util.List;
import java.util.Scanner;

public class Receptionist extends User {

    public Receptionist(String username, String password) {
        super(username, password);
    }

    public List<Reservation> getRequestedReservations(HotelData data) {
        return data.getReservationsByStatus(Reservation.Status.REQUESTED);
    }

    public List<Reservation> getConfirmedReservations(HotelData data) {
        return data.getReservationsByStatus(Reservation.Status.CONFIRMED);
    }

    public List<Reservation> getCheckedInReservations(HotelData data) {
        return data.getReservationsByStatus(Reservation.Status.CHECKED_IN);
    }

    public void viewRequestedReservations(HotelData data) {
        HotelData.printNumbered(getRequestedReservations(data), "No requested reservations found.");
    }

    public void viewConfirmedReservations(HotelData data) {
        HotelData.printNumbered(getConfirmedReservations(data), "No confirmed reservations found.");
    }

    public void viewCheckedInReservations(HotelData data) {
        HotelData.printNumbered(getCheckedInReservations(data), "No checked-in reservations found.");
    }

    //the methods below return the changed reservation (its room is r.getRoom()) so the database can be updated,
    //or null if nothing was changed (invalid number, or the room is already taken).
    //confirms the n-th requested reservation and marks its room unavailable.
    //a room can have only one active confirmed reservation.
    public Reservation confirmReservation(HotelData data, int choice) {
        Reservation r = HotelData.pick(getRequestedReservations(data), choice);
        if (r == null || !r.getRoom().isAvailable()) {
            return null;
        }
        r.setStatus(Reservation.Status.CONFIRMED);
        r.getRoom().setAvailable(false);
        return r;
    }

    //a requested reservation never held the room, so rejecting only changes the status
    public Reservation rejectReservation(HotelData data, int choice) {
        Reservation r = HotelData.pick(getRequestedReservations(data), choice);
        if (r != null) {
            r.setStatus(Reservation.Status.CANCELLED);
        }
        return r;
    }

    //managing check-in (the room stays unavailable)
    public Reservation checkInGuest(HotelData data, int choice) {
        Reservation r = HotelData.pick(getConfirmedReservations(data), choice);
        if (r != null) {
            r.setStatus(Reservation.Status.CHECKED_IN);
        }
        return r;
    }

    //managing check-out: completes the reservation and frees the room
    public Reservation checkOutGuest(HotelData data, int choice) {
        Reservation r = HotelData.pick(getCheckedInReservations(data), choice);
        if (r != null) {
            r.setStatus(Reservation.Status.COMPLETED);
            r.getRoom().setAvailable(true);
        }
        return r;
    }

    @Override
    public String getRole() {
        return "RECEPTIONIST";
    }

    @Override
    public void showMenu(HotelData data, Scanner scanner) {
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
                        viewRequestedReservations(data);
                        break;
                    case 2:
                        while (true) {
                            try {
                                viewRequestedReservations(data);
                                System.out.print("Enter reservation choice to confirm (0. Back): ");
                                int confChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (confChoice == 0) {
                                    break;
                                }
                                Reservation r = confirmReservation(data, confChoice);
                                if (r == null) {
                                    if (HotelData.pick(getRequestedReservations(data), confChoice) == null) {
                                        System.out.println("Invalid reservation number. Please try again.");
                                    } else {
                                        System.out.println("This room is already booked by another reservation. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("Reservation confirmed successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 3:
                        while (true) {
                            try {
                                viewRequestedReservations(data);
                                System.out.print("Enter reservation choice to reject (0. Back): ");
                                int rejChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (rejChoice == 0) {
                                    break;
                                }
                                Reservation r = rejectReservation(data, rejChoice);
                                if (r == null) {
                                    System.out.println("Invalid choice. Please try again.");
                                    continue;
                                }
                                System.out.println("Reservation rejected.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 4:
                        while (true) {
                            try {
                                viewConfirmedReservations(data);
                                System.out.print("Enter choice to Check-in guest (0. Back): ");
                                int inChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (inChoice == 0) {
                                    break;
                                }
                                Reservation r = checkInGuest(data, inChoice);
                                if (r == null) {
                                    System.out.println("Invalid choice. Please try again.");
                                    continue;
                                }
                                System.out.println("Guest checked-in successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 5:
                        while (true) {
                            try {
                                viewCheckedInReservations(data);
                                System.out.print("Enter choice to Check-out guest (0. Back): ");
                                int outChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (outChoice == 0) {
                                    break;
                                }
                                Reservation r = checkOutGuest(data, outChoice);
                                if (r == null) {
                                    System.out.println("Invalid choice. Please try again.");
                                    continue;
                                }
                                System.out.println("Guest checked-out successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 6:
                        viewAvailableRooms(data);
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
