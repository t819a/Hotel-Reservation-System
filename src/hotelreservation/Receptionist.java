
package hotelreservation;

import java.util.List;

public class Receptionist extends User {
    
    public Receptionist(String username, String password) {
        super(username, password);
    }
    
    //the following four methods 1) create a list of all requested reservations, 2) prints the list in numbered form, 3) allows the receptionist to confirm a reservation of their choice and mark the room an unavailable, and 4) vice verse
    public List<Reservation> getRequestedReservations(){
        return HotelReservation.listWithCondition(
                        HotelReservation.reservationList, r -> r.getStatus() == Reservation.Status.REQUESTED);
    }
    
    public void viewRequestedReservations(){
        HotelReservation.printNumbered(this.getRequestedReservations());
    }
    
    public void confirmReservation(int choice){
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
    
    public void rejectReservation(int choice){
        int counter = 1;
        for (Reservation r : this.getRequestedReservations()) {
            if (counter == choice) {
                r.setStatus(Reservation.Status.CANCELLED);
                if (r.getStatus() == Reservation.Status.CONFIRMED)
                    r.getRoom().setAvailable(true);
                break;
            }
            counter++;
        }
    }
    
    //the following methods manage check ins and check outs
    
    
    
    @Override
    public String toString() {
        return super.toString();
    }
    
    @Override
    public void showMenu(){
        
    }
    
}
