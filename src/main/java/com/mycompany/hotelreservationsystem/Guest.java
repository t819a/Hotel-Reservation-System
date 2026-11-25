
package com.mycompany.hotelreservationsystem;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Guest extends User {

    public Guest(String username, String password) {
        super(username, password);
    }

    //the guest can search for a room using the room number. if the room does not exist, returns null
    public Room searchRoom(HotelData data, int roomNumber) {
        return data.findRoom(roomNumber);
    }

    public Reservation requestReservation(HotelData data, int choice, LocalDate checkIn, LocalDate checkOut) {
        Room room = HotelData.pick(getAvailableRooms(data), choice);
        if (room == null || !Reservation.areDatesValid(checkIn, checkOut) || checkIn.isBefore(LocalDate.now())) {
            return null;
        }
        Reservation r = new Reservation(data.generateReservationNumber(), this, room, checkIn, checkOut);
        data.addReservation(r);
        return r;
    }

    //pending = requested but not yet confirmed
    public List<Reservation> getPendingReservation(HotelData data) {
        return HotelData.listWithCondition(data.getReservationsOf(this), r -> r.getStatus() == Reservation.Status.REQUESTED);
    }

    public void viewPendingReservations(HotelData data) {
        HotelData.printNumbered(getPendingReservation(data), "No pending reservations found.");
    }

    //cancels the n-th pending reservation. returns it, or null if the number is not valid
    public Reservation cancelPendingReservation(HotelData data, int choice) {
        Reservation r = HotelData.pick(getPendingReservation(data), choice);
        if (r != null) {
            r.setStatus(Reservation.Status.CANCELLED);
        }
        return r;
    }

    //allows a guest to view all their reservations
    public List<Reservation> getHistory(HotelData data) {
        return data.getReservationsOf(this);
    }

    public void viewHistory(HotelData data) {
        HotelData.printNumbered(getHistory(data), "No reservations found.");
    }

    @Override
    public String getRole() {
        return "GUEST";
    }

    @Override
    public void showMenu(HotelData data, Scanner scanner) {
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
                        viewAvailableRooms(data);
                        break;

                    case 2:
                        while (true) {
                            try {
                                System.out.print("Enter room number to search (0. Back): ");
                                int searchRoomNum = Integer.parseInt(scanner.nextLine().trim());
                                if (searchRoomNum == 0) {
                                    break;
                                }
                                Room foundRoom = searchRoom(data, searchRoomNum);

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
                                viewAvailableRooms(data);
                                System.out.print("Enter room choice from the list to book (0. Back): ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (roomChoice == 0) {
                                    break;
                                }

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

                                Reservation r = requestReservation(data, roomChoice, checkIn, checkOut);
                                if (r == null) {
                                    if (HotelData.pick(getAvailableRooms(data), roomChoice) == null) {
                                        System.out.println("Invalid room choice. Please try again.");
                                    } else if (!Reservation.areDatesValid(checkIn, checkOut)) {
                                        System.out.println("Check-out must be after check-in. Please try again.");
                                    } else {
                                        System.out.println("Check-in date cannot be in the past. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("Reservation requested successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;

                    case 4:
                        viewPendingReservations(data);
                        break;

                    case 5:
                        while (true) {
                            try {
                                viewPendingReservations(data);
                                System.out.print("Enter reservation choice to cancel (0. Back): ");
                                int resChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (resChoice == 0) {
                                    break;
                                }
                                Reservation r = cancelPendingReservation(data, resChoice);
                                if (r == null) {
                                    System.out.println("Invalid choice. Please try again.");
                                    continue;
                                }
                                System.out.println("Reservation cancelled successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;

                    case 6:
                        viewHistory(data);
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
