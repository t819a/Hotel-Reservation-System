
package com.mycompany.hotelreservationsystem;

import java.util.List;
import java.util.Scanner;

public abstract class User {

    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public List<Room> getAvailableRooms(HotelData data) {
        return data.getAvailableRooms();
    }

    //all children must be able to view available rooms.
    public void viewAvailableRooms(HotelData data) {
        HotelData.printNumbered(getAvailableRooms(data), "No available rooms.");
    }

    @Override
    public String toString() {
        return username;
    }

    //all children return their role name.
    public abstract String getRole();

    //all children must create their own menu. the scanner is shared with the main.
    public abstract void showMenu(HotelData data, Scanner scanner);

}
