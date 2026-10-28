
package hotelreservation;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

public class HotelReservation {

    //public static lists of all users, rooms, and reservations. objects are added to these lists automatically when they are created.
    public static ArrayList<User> userList = new ArrayList<>();
    public static ArrayList<Room> roomList = new ArrayList<>();
    public static ArrayList<Reservation> reservationList = new ArrayList<>();
    
    //returns a modified list with a certain condition. when specifying a concition, i used lambda notation (element -> condition).
    public static <E> List<E> listWithCondition(List<E> list, Predicate<E> condition) {
        List<E> result = new ArrayList<>();
        for (E e : list){
            if (condition.test(e))
                result.add(e);
        }
        return result;
    }
    
    //prints a list
    public static <E> void print(List<E> list){
        for(E e : list){
            System.out.println(e);
        }
    }
    
    //prints a numbered list. useful for when we need the user to choose from a list, so they only need to input a number.
    public static <E> void printNumbered(List<E> list){
        int counter = 1;
        for(E e : list){
            System.out.println(counter++ + ". " + e);
        }
    }
    
    
    public static void main(String[] args) {
        
        
    }
    
}
