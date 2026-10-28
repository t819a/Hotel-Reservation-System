
package hotelreservation;

import java.util.ArrayList;
import java.util.List;

public abstract class User {
    
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        HotelReservation.userList.add(this); //this automatically adds any instance of this class to the userList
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
    
    public List<Room> getAvailableRooms(){
        return HotelReservation.listWithCondition(HotelReservation.roomList, room -> room.isAvailable());
    }
    
    //all children must be able to view available rooms.
    public void viewAvailableRooms(){
        HotelReservation.printNumbered(this.getAvailableRooms());
    }

    @Override
    public String toString() {
        return username;
    }
    
    //all children must create their own menu.
    public abstract void showMenu();
    
}
