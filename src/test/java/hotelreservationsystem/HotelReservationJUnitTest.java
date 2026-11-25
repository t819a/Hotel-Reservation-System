
package hotelreservationsystem;

import com.mycompany.hotelreservationsystem.*;
import java.time.LocalDate;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** JUnit 5 tests for the original Hotel Reservation System. */
public class HotelReservationJUnitTest {
    private HotelData data;
    private Guest guest;
    private Receptionist receptionist;
    private Room room;
    private LocalDate start;
    private LocalDate end;

    @BeforeEach
    void setUp() {
        data = new HotelData();
        guest = new Guest("guest1", "pass123");
        receptionist = new Receptionist("reception1", "secret");
        room = new Room(101, 200.0);
        data.addUser(guest);
        data.addUser(receptionist);
        data.addRoom(room);
        start = LocalDate.now().plusDays(2);
        end = start.plusDays(3);
    }

    @Test void roomStartsAvailable() {
        assertTrue(room.isAvailable());
        assertEquals(101, room.getRoomNumber());
    }

    @Test void roomRateCanBeUpdated() {
        room.setNightlyRate(250.0);
        assertEquals(250.0, room.getNightlyRate(), 0.001);
    }

    @Test void reservationStartsRequested() {
        Reservation r = new Reservation(1, guest, room, start, end);
        assertEquals(Reservation.Status.REQUESTED, r.getStatus());
        assertFalse(r.isActive());
    }

    @Test void reservationNightsAndCost() {
        Reservation r = new Reservation(1, guest, room, start, end);
        assertEquals(3L, r.getNights());
        assertEquals(600.0, r.getTotalCost(), 0.001);
    }

    @Test void dateValidation() {
        assertTrue(Reservation.areDatesValid(start, end));
        assertFalse(Reservation.areDatesValid(start, start));
        assertFalse(Reservation.areDatesValid(end, start));
        assertFalse(Reservation.areDatesValid(null, end));
        assertFalse(Reservation.areDatesValid(start, null));
    }

    @Test void guestCanRequestReservation() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        assertNotNull(r);
        assertSame(room, r.getRoom());
        assertEquals(1, data.getReservations().size());
        assertEquals(1, guest.getPendingReservation(data).size());
    }

    @Test void invalidReservationRequestIsRejected() {
        assertNull(guest.requestReservation(data, 2, start, end));
        assertNull(guest.requestReservation(data, 1, end, start));
        assertNull(guest.requestReservation(data, 1, LocalDate.now().minusDays(1), end));
        assertTrue(data.getReservations().isEmpty());
    }

    @Test void guestCanCancelPendingReservation() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        assertSame(r, guest.cancelPendingReservation(data, 1));
        assertEquals(Reservation.Status.CANCELLED, r.getStatus());
        assertTrue(guest.getPendingReservation(data).isEmpty());
        assertNull(guest.cancelPendingReservation(data, 1));
    }

    @Test void receptionistCanConfirmReservation() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        assertSame(r, receptionist.confirmReservation(data, 1));
        assertEquals(Reservation.Status.CONFIRMED, r.getStatus());
        assertTrue(r.isActive());
        assertFalse(room.isAvailable());
    }

    @Test void receptionistCannotConfirmAlreadyOccupiedRoom() {
        guest.requestReservation(data, 1, start, end);
        guest.requestReservation(data, 1, start.plusDays(5), end.plusDays(5));
        assertNotNull(receptionist.confirmReservation(data, 1));
        assertNull(receptionist.confirmReservation(data, 1));
        assertEquals(1, receptionist.getRequestedReservations(data).size());
    }

    @Test void receptionistCanRejectReservation() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        assertSame(r, receptionist.rejectReservation(data, 1));
        assertEquals(Reservation.Status.CANCELLED, r.getStatus());
        assertTrue(room.isAvailable());
    }

    @Test void checkInAndCheckOutLifecycle() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        receptionist.confirmReservation(data, 1);
        assertSame(r, receptionist.checkInGuest(data, 1));
        assertEquals(Reservation.Status.CHECKED_IN, r.getStatus());
        assertFalse(room.isAvailable());
        assertSame(r, receptionist.checkOutGuest(data, 1));
        assertEquals(Reservation.Status.COMPLETED, r.getStatus());
        assertTrue(room.isAvailable());
        assertFalse(r.isActive());
    }

    @Test void authenticationChecksPassword() {
        assertSame(guest, data.authenticate("guest1", "pass123"));
        assertNull(data.authenticate("guest1", "wrong"));
        assertNull(data.authenticate("missing", "pass123"));
    }

    @Test void roomLookupAndAvailability() {
        assertSame(room, data.findRoom(101));
        assertNull(data.findRoom(999));
        assertEquals(1, data.getAvailableRooms().size());
        room.setAvailable(false);
        assertTrue(data.getAvailableRooms().isEmpty());
    }

    @Test void duplicateReservationIdIsRejected() {
        Reservation first = new Reservation(5, guest, room, start, end);
        Reservation duplicate = new Reservation(5, guest, room, start, end);
        assertTrue(data.addReservation(first));
        assertFalse(data.addReservation(duplicate));
        assertEquals(6, data.generateReservationNumber());
    }

    @Test void removingGuestReleasesActiveRoom() {
        Reservation r = guest.requestReservation(data, 1, start, end);
        receptionist.confirmReservation(data, 1);
        data.removeUser(guest);
        assertTrue(room.isAvailable());
        assertTrue(data.getReservations().isEmpty());
        assertNull(data.findUser("guest1"));
    }

    @Test void listSelectionUsesOneBasedIndex() {
        assertEquals("a", HotelData.pick(Arrays.asList("a", "b"), 1));
        assertNull(HotelData.pick(Arrays.asList("a", "b"), 0));
        assertNull(HotelData.pick(Arrays.asList("a", "b"), 3));
    }
}
