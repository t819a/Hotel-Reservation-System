
package com.mycompany.hotelreservationsystem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    
    //enum created to indicate the status of a reservation
    public enum Status {REQUESTED, CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED}; 
    
    private int reservationNumber; 
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Status status;

    public Reservation(int reservationNumber, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.reservationNumber = reservationNumber;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = Status.REQUESTED;
    }

    public int getReservationNumber() {
        return reservationNumber;
    }

    public void setReservationNumber(int reservationNumber) {
        this.reservationNumber = reservationNumber;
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
    
    //a confirmed or checked-in reservation holds its room
    public boolean isActive() {
        return status == Status.CONFIRMED || status == Status.CHECKED_IN;
    }
    
    //true when both dates exist and check-out is after check-in
    public static boolean areDatesValid(LocalDate checkIn, LocalDate checkOut) {
        return checkIn != null && checkOut != null && checkOut.isAfter(checkIn);
    }
    
    public long getNights(){
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }
    
    public double getTotalCost(){
        return getNights() * room.getNightlyRate();
    }

    @Override
    public String toString() {
        return String.format("Reservation number: %d | Room: %d | Guest: %s | Check in: %s | Check out: %s | Status: %s", reservationNumber, room.getRoomNumber(), guest.getUsername(), checkIn.toString(), checkOut.toString(), status.toString());
    }
    
    
    
}
