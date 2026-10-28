
package hotelreservation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    
    //enum created to indicate the status of a reservation
    public enum Status {REQUESTED, CONFIRMED, COMPLETED, CANCELLED}; 
    
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Status status;

    public Reservation(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = Status.REQUESTED;
        HotelReservation.reservationList.add(this);
    }

    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
    
    public double getTotalCost(){
        return ChronoUnit.DAYS.between(checkIn, checkOut) * room.getNightlyRate();
    }

    @Override
    public String toString() {
        return String.format("Room: %d | Guest: %s | Check in: %s | Check out: %s | Status: %s", room.getRoomNumber(), guest.getUsername(), checkIn.toString(), checkOut.toString(), status.toString());
    }
    
    
    
}
