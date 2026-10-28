
package hotelreservation;

public class Room {
    
    private int roomNumber;
    private boolean available;
    private double nightlyRate;

    public Room(int RoomNumber, double nightlyRate) {
        this.roomNumber = RoomNumber;
        this.nightlyRate = nightlyRate;
        this.available = true;
        HotelReservation.roomList.add(this);
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getNightlyRate() {
        return nightlyRate;
    }

    public void setNightlyRate(double nightlyRate) {
        this.nightlyRate = nightlyRate;
    }

    @Override
    public String toString() {
        return String.format("Room number: %d | Available: %s | Nightly rate: %.2f", roomNumber, (available)?"Yes":"No", nightlyRate);
    }
    
    
    
}
