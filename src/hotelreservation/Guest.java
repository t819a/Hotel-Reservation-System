
package hotelreservation;

import java.time.LocalDate;
import java.util.List;

public class Guest extends User{

    public Guest(String username, String password) {
        super(username, password);
    }
    
    //the guest can search for a room using the room number. if the room does not exist, returns null
    public Room searchRoom(int roomNumber){
        for (Room r : HotelReservation.roomList){
            if (roomNumber == r.getRoomNumber())
                return r;
        }
        return null;
    }
    
    //creates a reservation object. uses the viewAvailableRooms method in the super class to allow the guest to pick their desired room
    public void requestReservation(int choice, LocalDate checkIn, LocalDate checkOut){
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
    public List<Reservation> getPendingReservation(){
        return HotelReservation.listWithCondition(
                        HotelReservation.reservationList, r -> r.getGuest().equals(this) 
                                && (r.getStatus() == Reservation.Status.REQUESTED || r.getStatus() == Reservation.Status.CONFIRMED));
    }
    
    public void viewPendingReservations(){
        HotelReservation.printNumbered(this.getPendingReservation());
    }
    
    public void cancelPendingReservation(int choice){
        int counter = 1;
        for (Reservation r : this.getPendingReservation()) {
            if (counter == choice) {
                r.setStatus(Reservation.Status.CANCELLED);
                if (r.getStatus() == Reservation.Status.CONFIRMED)
                    r.getRoom().setAvailable(true);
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
    public void viewHistory(){
        HotelReservation.print(HotelReservation.listWithCondition(HotelReservation.reservationList, r -> r.getGuest().equals(this)));
    }
    
    @Override
    public void showMenu(){
        
    }
    
}
