package com.mycompany.hotelreservationsystem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Administrator extends User implements Reportable {

    public Administrator(String username, String password) {
        super(username, password);
    }

    public void viewUsers(HotelData data) {
        HotelData.printNumbered(data.getUsers(), "No users found.");
    }

    //details of the n-th user. returns null if the number is not valid
    public String getUserDetails(HotelData data, int choice) {
        User u = HotelData.pick(data.getUsers(), choice);
        if (u == null) {
            return null;
        }
        return u.getRole() + " | Username: " + u.getUsername();
    }

    //adds the user. usernames must be unique. returns the user, or null if it was not added
    public User addUser(HotelData data, User user) {
        if (user == null || data.findUser(user.getUsername()) != null) {
            return null;
        }
        data.addUser(user);
        return user;
    }

    //removes the n-th user. returns the removed user, or null if not removed (invalid number / own account)
    public User removeUser(HotelData data, int choice) {
        User u = HotelData.pick(data.getUsers(), choice);
        if (u == null || u.getUsername().equals(this.getUsername())) {
            return null;
        }
        data.removeUser(u);
        return u;
    }

    //add room records & nightly rates. room numbers must be unique. returns the room, or null if not added
    public Room addRoom(HotelData data, int roomNumber, double nightlyRate) {
        if (roomNumber <= 0 || nightlyRate <= 0 || data.findRoom(roomNumber) != null) {
            return null;
        }
        Room room = new Room(roomNumber, nightlyRate);
        data.addRoom(room);
        return room;
    }

    public void viewRooms(HotelData data) {
        HotelData.printNumbered(data.getRooms(), "No rooms found.");
    }

    //update room number. returns the room, or null if not updated
    public Room updateRoomNumber(HotelData data, int choice, int roomNumber) {
        Room room = HotelData.pick(data.getRooms(), choice);
        Room existing = data.findRoom(roomNumber);
        if (room == null || roomNumber <= 0 || (existing != null && existing != room)) {
            return null;
        }
        room.setRoomNumber(roomNumber);
        return room;
    }

    //update nightly rates. returns the room, or null if not updated
    public Room updateRoomRate(HotelData data, int choice, double newRate) {
        Room room = HotelData.pick(data.getRooms(), choice);
        if (room == null || newRate <= 0) {
            return null;
        }
        room.setNightlyRate(newRate);
        return room;
    }

    @Override
    public String getRole() {
        return "ADMINISTRATOR";
    }

    @Override
    public void showMenu(HotelData data, Scanner scanner) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n----- Administrator Menu -----");
            System.out.println("1. View Users");
            System.out.println("2. View User Details");
            System.out.println("3. Generate Reservation Report");
            System.out.println("4. Add User");
            System.out.println("5. Remove User");
            System.out.println("6. View Available Rooms");
            System.out.println("7. Add New Room");
            System.out.println("8. Update Room Nightly Rate");
            System.out.println("9. Update Room Number");
            System.out.println("10. Logout");
            System.out.print("Choose an option (1-10): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        viewUsers(data);
                        break;
                    case 2:
                        while (true) {
                            try {
                                viewUsers(data);
                                System.out.print("Enter user number (0. Back): ");
                                int userChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (userChoice == 0) {
                                    break;
                                }
                                String details = getUserDetails(data, userChoice);
                                if (details == null) {
                                    System.out.println("Invalid user number. Please try again.");
                                    continue;
                                }
                                System.out.println(details);
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 3:
                        try {
                            // Create the report text from the current data before starting the worker.
                            // A String is immutable, so the background thread can safely use it.
                            String report = generateReservationReport(data);

                            System.out.println("\n--- Reservation Report Preview ---");
                            System.out.println(report);

                            // File export runs on a separate thread, so the administrator can
                            // continue using the application while the report is being saved.
                            Thread reportThread = new Thread(
                                    new ReservationReportTask(report),
                                    "ReservationReportThread"
                            );
                            reportThread.start();
                            System.out.println("Report export started in the background.");
                        } catch (Exception e) {
                            System.out.println("Error! Could not generate the report: " + e.getMessage());
                        }
                        break;
                    case 4:
                        while (true) {
                            System.out.print("Enter new username (0. Back): ");
                            String newUser = scanner.nextLine().trim();
                            if (newUser.equals("0")) {
                                break;
                            }
                            if (newUser.isEmpty()) {
                                System.out.println("Username cannot be empty. Please try again.");
                                continue;
                            }
                            System.out.print("Enter password: ");
                            String newPass = scanner.nextLine().trim();
                            if (newPass.isEmpty()) {
                                System.out.println("Password cannot be empty. Please try again.");
                                continue;
                            }
                            System.out.println("User type: 1. Receptionist  2. Administrator");
                            System.out.print("Choose type (1-2): ");
                            String type = scanner.nextLine().trim();
                            User newU;
                            if (type.equals("1")) {
                                newU = new Receptionist(newUser, newPass);
                            } else if (type.equals("2")) {
                                newU = new Administrator(newUser, newPass);
                            } else {
                                System.out.println("Invalid user type. Please try again.");
                                continue;
                            }
                            if (addUser(data, newU) == null) {
                                System.out.println("Username already exists. Please try again.");
                                continue;
                            }
                            System.out.println("User added successfully.");
                            break;
                        }
                        break;
                    case 5:
                        while (true) {
                            try {
                                viewUsers(data);
                                System.out.print("Enter user number to remove (0. Back): ");
                                int removeChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (removeChoice == 0) {
                                    break;
                                }
                                User removed = removeUser(data, removeChoice);
                                if (removed == null) {
                                    if (HotelData.pick(data.getUsers(), removeChoice) == null) {
                                        System.out.println("Invalid user number. Please try again.");
                                    } else {
                                        System.out.println("You cannot remove your own account. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("User removed successfully.");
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
                        while (true) {
                            try {
                                System.out.print("Enter room number (0. Back): ");
                                int rNum = Integer.parseInt(scanner.nextLine().trim());
                                if (rNum == 0) {
                                    break;
                                }
                                System.out.print("Enter nightly rate: ");
                                double rate = Double.parseDouble(scanner.nextLine().trim());

                                Room added = addRoom(data, rNum, rate);
                                if (added == null) {
                                    if (rNum <= 0) {
                                        System.out.println("Room number must be greater than 0. Please try again.");
                                    } else if (rate <= 0) {
                                        System.out.println("Rate must be greater than 0. Please try again.");
                                    } else {
                                        System.out.println("Room number already exists. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("Room added successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers for room and rate.");
                            }
                        }
                        break;
                    case 8:
                        while (true) {
                            try {
                                viewRooms(data);
                                System.out.print("Enter room choice from the list to update its rate (0. Back): ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (roomChoice == 0) {
                                    break;
                                }
                                System.out.print("Enter new nightly rate: ");
                                double newRate = Double.parseDouble(scanner.nextLine().trim());

                                Room updated = updateRoomRate(data, roomChoice, newRate);
                                if (updated == null) {
                                    if (newRate <= 0) {
                                        System.out.println("Rate must be greater than 0. Please try again.");
                                    } else {
                                        System.out.println("Invalid room choice. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("Room rate updated successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers.");
                            }
                        }
                        break;
                    case 9:
                        while (true) {
                            try {
                                viewRooms(data);
                                System.out.print("Enter room choice from the list to update its number (0. Back): ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                if (roomChoice == 0) {
                                    break;
                                }
                                System.out.print("Enter new room number: ");
                                int newRNum = Integer.parseInt(scanner.nextLine().trim());

                                Room updated = updateRoomNumber(data, roomChoice, newRNum);
                                if (updated == null) {
                                    if (HotelData.pick(data.getRooms(), roomChoice) == null) {
                                        System.out.println("Invalid room choice. Please try again.");
                                    } else if (newRNum <= 0) {
                                        System.out.println("Room number must be greater than 0. Please try again.");
                                    } else {
                                        System.out.println("This room number is already used. Please try again.");
                                    }
                                    continue;
                                }
                                System.out.println("Room number updated successfully.");
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter valid numbers.");
                            }
                        }
                        break;
                    case 10:
                        loggedIn = false;
                        System.out.println("Logged out successfully.");
                        break;
                    default:
                        System.out.println("Invalid option. Choose between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error! " + e.getMessage());
            }
        }
    }

    @Override
    public String generateReservationReport(HotelData data) {
        List<Reservation> reservations = new ArrayList<>(data.getReservations());
        DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("                 HOTEL RESERVATION REPORT\n");
        report.append("============================================================\n");
        report.append("Generated at: ")
                .append(LocalDateTime.now().format(dateTimeFormat))
                .append("\n");
        report.append("Total reservations: ").append(reservations.size()).append("\n");
        report.append("------------------------------------------------------------\n\n");

        Map<Reservation.Status, Integer> statusCounts =
                new EnumMap<>(Reservation.Status.class);
        for (Reservation.Status status : Reservation.Status.values()) {
            statusCounts.put(status, 0);
        }

        if (reservations.isEmpty()) {
            report.append("No reservations found.\n");
        } else {
            for (Reservation reservation : reservations) {
                Reservation.Status status = reservation.getStatus();
                statusCounts.put(status, statusCounts.get(status) + 1);

                report.append("Reservation #")
                        .append(reservation.getReservationNumber()).append("\n");
                report.append("  Guest: ").append(reservation.getGuest().getUsername()).append("\n");
                report.append("  Room: ").append(reservation.getRoom().getRoomNumber()).append("\n");
                report.append("  Check-in: ").append(reservation.getCheckIn()).append("\n");
                report.append("  Check-out: ").append(reservation.getCheckOut()).append("\n");
                report.append("  Nights: ").append(reservation.getNights()).append("\n");
                report.append("  Status: ").append(status).append("\n");
                report.append(String.format(Locale.US, "  Total cost: %.2f%n",
                        reservation.getTotalCost()));
                report.append("------------------------------------------------------------\n");
            }
        }

        report.append("\nRESERVATION STATUS SUMMARY\n");
        for (Reservation.Status status : Reservation.Status.values()) {
            report.append(String.format(Locale.US, "%-12s : %d%n", status, statusCounts.get(status)));
        }
        report.append("============================================================\n");
        report.append("End of report.\n");

        return report.toString();
    }

}
