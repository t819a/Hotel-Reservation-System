
package com.mycompany.hotelreservationsystem;

import java.util.*;
import java.util.function.Predicate;

public class HotelData {

    private final ArrayList<User> userList = new ArrayList<>();
    private final ArrayList<Room> roomList = new ArrayList<>();
    private final ArrayList<Reservation> reservationList = new ArrayList<>();
    private int nextReservationNumber = 1;

    public static <E> List<E> listWithCondition(List<E> list, Predicate<E> condition) {
        List<E> result = new ArrayList<>();
        for (E e : list) {
            if (condition.test(e))
                result.add(e);
        }
        return result;
    }

    //prints a list
    public static <E> void print(List<E> list) {
        for (E e : list) {
            System.out.println(e);
        }
    }

    //prints a numbered list, so the user only needs to input a number.
    public static <E> void printNumbered(List<E> list) {
        printNumbered(list, "No items found.");
    }

    //same, but prints the given message when the list is empty.
    public static <E> void printNumbered(List<E> list, String emptyMessage) {
        if (list.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        int counter = 1;
        for (E e : list) {
            System.out.println(counter++ + ". " + e);
        }
    }

    //returns the n-th element (1-based) of a list, or null if the number is not valid
    public static <E> E pick(List<E> list, int choice) {
        if (choice < 1 || choice > list.size())
            return null;
        return list.get(choice - 1);
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(userList);
    }

    public User findUser(String username) {
        for (User u : userList) {
            if (u.getUsername().equals(username))
                return u;
        }
        return null;
    }

    //login check: returns the matching user, or null if the username/password is wrong
    public User authenticate(String username, String password) {
        User u = findUser(username);
        if (u != null && u.checkPassword(password))
            return u;
        return null;
    }

    public void addUser(User user) {
        userList.add(user);
    }

    //removes the user. when the user is a guest, any rooms held by them are freed and their reservations are removed
    public void removeUser(User user) {
        if (user instanceof Guest) {
            for (Reservation r : reservationList) {
                if (r.getGuest().getUsername().equals(user.getUsername()) && r.isActive()) {
                    r.getRoom().setAvailable(true);
                }
            }
            reservationList.removeIf(r -> r.getGuest().getUsername().equals(user.getUsername()));
        }
        userList.remove(user);
    }

    // ---------- rooms ----------

    public List<Room> getRooms() {
        return Collections.unmodifiableList(roomList);
    }

    public Room findRoom(int roomNumber) {
        for (Room r : roomList) {
            if (r.getRoomNumber() == roomNumber)
                return r;
        }
        return null;
    }

    public void addRoom(Room room) {
        roomList.add(room);
    }

    public List<Room> getAvailableRooms() {
        return listWithCondition(roomList, room -> room.isAvailable());
    }

    // ---------- reservations ----------

    
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservationList);
    }
 
    public Reservation findReservation(int reservationNumber) {
        for (Reservation r : reservationList) {
            if (r.getReservationNumber() == reservationNumber)
                return r;
        }
        return null;
    }
 
    //returns the next reservation number
    public int generateReservationNumber() {
        return nextReservationNumber++;
    }
 
    //adds the reservation to the list.
    public boolean addReservation(Reservation reservation) {
        if (findReservation(reservation.getReservationNumber()) != null)
            return false;
        reservationList.add(reservation);
        if (reservation.getReservationNumber() >= nextReservationNumber)
            nextReservationNumber = reservation.getReservationNumber() + 1;
        return true;
    }
 
    public List<Reservation> getReservationsByStatus(Reservation.Status status) {
        return listWithCondition(reservationList, r -> r.getStatus() == status);
    }
 
    public List<Reservation> getReservationsOf(Guest guest) {
        return listWithCondition(reservationList, r -> r.getGuest().getUsername().equals(guest.getUsername()));
    }
}
