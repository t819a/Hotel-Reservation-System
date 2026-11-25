
package com.mycompany.hotelreservationsystem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Database layer for HotelData (the existing classes are not changed).
 *
 *   HotelData data = new HotelData();
 *   HotelDatabase.load(data);   // once, at start: MySQL -> data
 *   ...
 *   HotelDatabase.save(data);   // after operations that change data: data -> MySQL
 *
 * save() runs in ONE transaction (commit, or rollback if anything fails) and returns false with a
 * clear message on error. Room availability is recalculated from the reservations on every save
 * (a room is unavailable only while it has a CONFIRMED or CHECKED_IN reservation).
 */
public class HotelDatabase {

    // database keys of the objects that already exist in MySQL (objects are compared by identity)
    private static final Map<User, Integer> userIds = new IdentityHashMap<>();
    private static final Map<Room, Integer> roomIds = new IdentityHashMap<>();

    // =====================================================================
    //  LOAD
    // =====================================================================

    /** Reads users, rooms and reservations from MySQL into an empty HotelData. */
    public static boolean load(HotelData data) {
        try (Connection c = DBConnection.getConnection()) {
            userIds.clear();
            roomIds.clear();
            Map<Integer, User> usersById = new HashMap<>();
            Map<Integer, Room> roomsById = new HashMap<>();
            loadUsers(c, data, usersById);
            loadRooms(c, data, roomsById);
            loadReservations(c, data, usersById, roomsById);
            return true;
        } catch (SQLException e) {
            System.out.println("Could not load data from the database: " + friendlyMessage(e));
            return false;
        }
    }

    private static void loadUsers(Connection c, HotelData data, Map<Integer, User> usersById) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT user_id, username, password, role FROM users ORDER BY user_id")) {
            while (rs.next()) {
                String username = rs.getString("username");
                String password = rs.getString("password");
                User u;
                switch (rs.getString("role")) {
                    case "ADMINISTRATOR": u = new Administrator(username, password); break;
                    case "RECEPTIONIST":  u = new Receptionist(username, password); break;
                    default:              u = new Guest(username, password);
                }
                data.addUser(u);
                userIds.put(u, rs.getInt("user_id"));
                usersById.put(rs.getInt("user_id"), u);
            }
        }
    }

    private static void loadRooms(Connection c, HotelData data, Map<Integer, Room> roomsById) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT room_id, room_number, nightly_rate, available FROM rooms ORDER BY room_number")) {
            while (rs.next()) {
                Room room = new Room(rs.getInt("room_number"), rs.getDouble("nightly_rate"));
                room.setAvailable(rs.getBoolean("available"));
                data.addRoom(room);
                roomIds.put(room, rs.getInt("room_id"));
                roomsById.put(rs.getInt("room_id"), room);
            }
        }
    }

    private static void loadReservations(Connection c, HotelData data, Map<Integer, User> usersById,
                                         Map<Integer, Room> roomsById) throws SQLException {
        String sql = "SELECT reservation_id, guest_id, room_id, check_in, check_out, status "
                   + "FROM reservations ORDER BY reservation_id";
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                User guest = usersById.get(rs.getInt("guest_id"));
                Room room = roomsById.get(rs.getInt("room_id"));
                if (!(guest instanceof Guest) || room == null) continue; // cannot happen (foreign keys)
                Reservation r = new Reservation(rs.getInt("reservation_id"), (Guest) guest, room,
                        rs.getDate("check_in").toLocalDate(), rs.getDate("check_out").toLocalDate());
                r.setStatus(Reservation.Status.valueOf(rs.getString("status")));
                data.addReservation(r); // also moves the next reservation number past the loaded ones
            }
        }
    }

    // =====================================================================
    //  SAVE
    // =====================================================================

    /** Writes the current state of HotelData to MySQL. Returns false (with a message) on error. */
    public static boolean save(HotelData data) {
        List<User> users = new ArrayList<>(data.getUsers());
        List<Room> rooms = new ArrayList<>(data.getRooms());
        List<Reservation> reservations = new ArrayList<>(data.getReservations());

        Map<User, Integer> newUsers = new IdentityHashMap<>();
        Map<Room, Integer> newRooms = new IdentityHashMap<>();
        Map<Integer, Boolean> availability;
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Map<String, Integer> userIdByName = saveUsers(c, users, newUsers);
                saveRooms(c, rooms, newRooms);
                Map<Room, Integer> allRoomIds = new IdentityHashMap<>(roomIds);
                allRoomIds.putAll(newRooms);
                saveReservations(c, reservations, userIdByName, allRoomIds);
                availability = refreshAvailability(c);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("The change could not be saved to the database: " + friendlyMessage(e));
            return false;
        }

        // committed: remember the new keys, forget removed objects, mirror room availability
        userIds.putAll(newUsers);
        roomIds.putAll(newRooms);
        userIds.keySet().retainAll(users);
        roomIds.keySet().retainAll(rooms);
        for (Room room : rooms) {
            Integer id = roomIds.get(room);
            Boolean a = id == null ? null : availability.get(id);
            if (a != null) room.setAvailable(a);
        }
        return true;
    }

    /** Returns username -> user_id for all users after the save. */
    private static Map<String, Integer> saveUsers(Connection c, List<User> users, Map<User, Integer> newUsers)
            throws SQLException {
        // 1) delete users that were removed from HotelData (their reservations go with ON DELETE CASCADE)
        Set<Integer> keepIds = new HashSet<>();
        for (User u : users) {
            Integer id = userIds.get(u);
            if (id != null) keepIds.add(id);
        }
        List<Integer> dbIds = new ArrayList<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT user_id FROM users")) {
            while (rs.next()) dbIds.add(rs.getInt(1));
        }
        try (PreparedStatement del = c.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            for (int id : dbIds) {
                if (!keepIds.contains(id)) {
                    del.setInt(1, id);
                    del.executeUpdate();
                }
            }
        }
        // 2) update existing users, insert new ones
        try (PreparedStatement upd = c.prepareStatement("UPDATE users SET username = ?, password = ? WHERE user_id = ?");
             PreparedStatement ins = c.prepareStatement(
                     "INSERT INTO users (username, password, role) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            for (User u : users) {
                Integer id = userIds.get(u);
                if (id != null) {
                    upd.setString(1, u.getUsername());
                    upd.setString(2, u.getPassword());
                    upd.setInt(3, id);
                    upd.executeUpdate();
                } else {
                    ins.setString(1, u.getUsername());
                    ins.setString(2, u.getPassword());
                    ins.setString(3, u.getRole());
                    ins.executeUpdate();
                    try (ResultSet keys = ins.getGeneratedKeys()) {
                        if (keys.next()) newUsers.put(u, keys.getInt(1));
                    }
                }
            }
        }
        Map<String, Integer> byName = new HashMap<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT username, user_id FROM users")) {
            while (rs.next()) byName.put(rs.getString(1), rs.getInt(2));
        }
        return byName;
    }

    private static void saveRooms(Connection c, List<Room> rooms, Map<Room, Integer> newRooms) throws SQLException {
        try (PreparedStatement upd = c.prepareStatement("UPDATE rooms SET room_number = ?, nightly_rate = ? WHERE room_id = ?");
             PreparedStatement ins = c.prepareStatement(
                     "INSERT INTO rooms (room_number, nightly_rate, available) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            for (Room room : rooms) {
                if (room.getRoomNumber() <= 0) throw new SQLException("chk_room_number violated");
                if (room.getNightlyRate() <= 0) throw new SQLException("chk_nightly_rate violated");
                Integer id = roomIds.get(room);
                if (id != null) {
                    upd.setInt(1, room.getRoomNumber());
                    upd.setDouble(2, room.getNightlyRate());
                    upd.setInt(3, id);
                    upd.executeUpdate();
                } else {
                    ins.setInt(1, room.getRoomNumber());
                    ins.setDouble(2, room.getNightlyRate());
                    ins.setBoolean(3, room.isAvailable());
                    ins.executeUpdate();
                    try (ResultSet keys = ins.getGeneratedKeys()) {
                        if (keys.next()) newRooms.put(room, keys.getInt(1));
                    }
                }
            }
        }
    }

    private static void saveReservations(Connection c, List<Reservation> reservations,
                                         Map<String, Integer> userIdByName, Map<Room, Integer> allRoomIds)
            throws SQLException {
        // reservation numbers that exist in MySQL now
        Set<Integer> dbNumbers = new HashSet<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT reservation_id FROM reservations")) {
            while (rs.next()) dbNumbers.add(rs.getInt(1));
        }
        // delete reservations that are no longer in HotelData
        Set<Integer> memNumbers = new HashSet<>();
        for (Reservation r : reservations) memNumbers.add(r.getReservationNumber());
        try (PreparedStatement del = c.prepareStatement("DELETE FROM reservations WHERE reservation_id = ?")) {
            for (int n : dbNumbers) {
                if (!memNumbers.contains(n)) {
                    del.setInt(1, n);
                    del.executeUpdate();
                }
            }
        }
        // non-active first, active (CONFIRMED / CHECKED_IN) last: cancelling or checking out one reservation
        // and confirming another one for the same room in the same save cannot clash with the unique rule
        List<Reservation> ordered = new ArrayList<>();
        for (Reservation r : reservations) if (!r.isActive()) ordered.add(r);
        for (Reservation r : reservations) if (r.isActive()) ordered.add(r);

        String timeColumns = "CASE WHEN ? = 'CHECKED_IN' THEN NOW() ELSE NULL END, "
                           + "CASE WHEN ? = 'COMPLETED' THEN NOW() ELSE NULL END";
        try (PreparedStatement upd = c.prepareStatement(
                     "UPDATE reservations SET guest_id = ?, room_id = ?, check_in = ?, check_out = ?, status = ?, "
                   + "checked_in_at = CASE WHEN ? = 'CHECKED_IN' THEN COALESCE(checked_in_at, NOW()) ELSE checked_in_at END, "
                   + "checked_out_at = CASE WHEN ? = 'COMPLETED' THEN COALESCE(checked_out_at, NOW()) ELSE checked_out_at END "
                   + "WHERE reservation_id = ?");
             PreparedStatement ins = c.prepareStatement(
                     "INSERT INTO reservations (guest_id, room_id, check_in, check_out, status, checked_in_at, checked_out_at, reservation_id) "
                   + "VALUES (?, ?, ?, ?, ?, " + timeColumns + ", ?)")) {
            for (Reservation r : ordered) {
                Integer guestId = userIdByName.get(r.getGuest().getUsername());
                Integer roomId = allRoomIds.get(r.getRoom());
                if (guestId == null || roomId == null) {
                    throw new SQLException("Reservation " + r.getReservationNumber() + " refers to a guest or room that is not saved.");
                }
                if (!Reservation.areDatesValid(r.getCheckIn(), r.getCheckOut())) {
                    throw new SQLException("chk_dates violated");
                }
                String status = r.getStatus().name();
                boolean exists = dbNumbers.contains(r.getReservationNumber());
                PreparedStatement ps = exists ? upd : ins;
                ps.setInt(1, guestId);
                ps.setInt(2, roomId);
                ps.setDate(3, Date.valueOf(r.getCheckIn()));
                ps.setDate(4, Date.valueOf(r.getCheckOut()));
                ps.setString(5, status);
                ps.setString(6, status);
                ps.setString(7, status);
                ps.setInt(8, r.getReservationNumber());
                ps.executeUpdate();
            }
        }
    }

    /** A room is available only if it has no CONFIRMED / CHECKED_IN reservation. Returns room_id -> available. */
    private static Map<Integer, Boolean> refreshAvailability(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE rooms SET available = NOT EXISTS (SELECT 1 FROM reservations "
                           + "WHERE reservations.room_id = rooms.room_id AND reservations.status IN ('CONFIRMED','CHECKED_IN'))");
        }
        Map<Integer, Boolean> result = new HashMap<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT room_id, available FROM rooms")) {
            while (rs.next()) result.put(rs.getInt(1), rs.getBoolean(2));
        }
        return result;
    }

    // =====================================================================
    //  ERROR MESSAGES
    // =====================================================================

    /** Turns a database error into a short message for the user. */
    public static String friendlyMessage(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (m.contains("chk_dates")) return "Check-out date must be after the check-in date.";
        if (m.contains("chk_nightly_rate")) return "Nightly rate must be greater than zero.";
        if (m.contains("chk_room_number")) return "Room number must be greater than zero.";
        if (m.contains("uq_one_active_per_room")) return "This room already has an active confirmed reservation.";
        if (m.contains("Duplicate entry")) {
            if (m.contains("users.")) return "That username already exists.";
            if (m.contains("rooms.")) return "That room number already exists.";
            return "This record already exists.";
        }
        if (state.startsWith("08") || m.contains("Communications link failure") || m.contains("Access denied")
                || m.contains("Unknown database") || m.contains("No suitable driver")) {
            return "Cannot connect to the database. Check that MySQL is running, the MySQL JDBC driver is added "
                 + "to the project, and the user/password in DBConnection.java are correct.";
        }
        return "Database error: " + m;
    }
}
