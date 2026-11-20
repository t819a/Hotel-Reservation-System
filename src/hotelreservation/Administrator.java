package hotelreservation;

import java.util.Scanner;

public class Administrator extends User implements Reportable {

    public Administrator(String username, String password) {
        super(username, password);
    }
 
    public void viewUsers(HotelData data) {
        HotelData.printNumbered(data.getUsers());
    }
 
    //details of the n-th user. returns null if the number is not valid
    public String getUserDetails(HotelData data, int choice) {
        User u = HotelData.pick(data.getUsers(), choice);
        if (u == null)
            return null;
        return u.getRole() + " | Username: " + u.getUsername();
    }
 
    //adds the user. usernames must be unique. returns the user, or null if it was not added
    public User addUser(HotelData data, User user) {
        if (user == null || data.findUser(user.getUsername()) != null)
            return null;
        data.addUser(user);
        return user;
    }
 
    //removes the n-th user. returns the removed user, or null if not removed (invalid number / own account)
    public User removeUser(HotelData data, int choice) {
        User u = HotelData.pick(data.getUsers(), choice);
        if (u == null || u.getUsername().equals(this.getUsername()))
            return null;
        data.removeUser(u);
        return u;
    }
 
    //add room records & nightly rates. room numbers must be unique. returns the room, or null if not added
    public Room addRoom(HotelData data, int roomNumber, double nightlyRate) {
        if (roomNumber <= 0 || nightlyRate <= 0 || data.findRoom(roomNumber) != null)
            return null;
        Room room = new Room(roomNumber, nightlyRate);
        data.addRoom(room);
        return room;
    }
 
    public void viewRooms(HotelData data) {
        HotelData.printNumbered(data.getRooms());
    }
 
    //update room number. returns the room, or null if not updated
    public Room updateRoomNumber(HotelData data, int choice, int roomNumber) {
        Room room = HotelData.pick(data.getRooms(), choice);
        Room existing = data.findRoom(roomNumber);
        if (room == null || roomNumber <= 0 || (existing != null && existing != room))
            return null;
        room.setRoomNumber(roomNumber);
        return room;
    }
 
    //update nightly rates. returns the room, or null if not updated
    public Room updateRoomRate(HotelData data, int choice, double newRate) {
        Room room = HotelData.pick(data.getRooms(), choice);
        if (room == null || newRate <= 0)
            return null;
        room.setNightlyRate(newRate);
        return room;
    }
 
    
    @Override
    public String getRole() {
        return "ADMINISTRATOR";
    }

    @Override
    public void showMenu(HotelData data) {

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
                        viewUsers(data);
                        break;
                    case 2:
                        while (true) {
                            try {
                                viewUsers(data);
                                System.out.print("Enter user number: ");
                                int userChoice = Integer.parseInt(scanner.nextLine().trim());
                                System.out.println(getUserDetails(data, userChoice));
                                break;
                            } catch (IndexOutOfBoundsException e) {
                                System.out.println("Error! This user does not exist. Please enter a valid number.");
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input! Please enter a valid number.");
                            }
                        }
                        break;
                    case 3:
                        String report = generateReservationReport(data);
                        System.out.println("\n--- Reservation Report ---");
                        System.out.println(report);
                        break;
                    case 4:
                        while (true) {
                            try {
                                viewUsers(data);
                                System.out.print("Enter user number to remove: ");
                                int removeChoice = Integer.parseInt(scanner.nextLine().trim());
                                removeUser(data, removeChoice);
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
                        viewAvailableRooms(data);
                        break;
                    case 6:
                        while (true) {
                            try {
                                System.out.print("Enter room number: ");
                                int rNum = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter nightly rate: ");
                                double rate = Double.parseDouble(scanner.nextLine().trim());

                                addRoom(data, rNum, rate);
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
                                viewRooms(data);
                                System.out.print("Enter room choice from the list to update its rate: ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter new nightly rate: ");
                                double newRate = Double.parseDouble(scanner.nextLine().trim());

                                updateRoomRate(data, roomChoice, newRate);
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
                                viewRooms(data);
                                System.out.print("Enter room choice from the list to update its number: ");
                                int roomChoice = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter new room number: ");
                                int newRNum = Integer.parseInt(scanner.nextLine().trim());

                                updateRoomNumber(data, roomChoice, newRNum);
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
    public String generateReservationReport(HotelData data) {
        return "";
    }

}
