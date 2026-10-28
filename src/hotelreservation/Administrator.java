
package hotelreservation;

public class Administrator extends User implements Reportable {
    
    public Administrator(String username, String password) {
        super(username, password);
    }
    
    public void viewUsers(){
        HotelReservation.printNumbered(HotelReservation.userList);
    }
    
    public void viewUserDetails(int choice){
        User u = HotelReservation.userList.get(choice - 1);
        System.out.println(u.getClass().getSimpleName() + " | Username: " + u.getUsername() + " | Password: " + u.getPassword());
    }
    
    public void removeUser(int choice){
        HotelReservation.userList.remove(choice - 1);
    }
    
    @Override
    public String toString() {
        return super.toString();
    }
    
    @Override
    public void showMenu(){
        
    }
    
    @Override
    public String generateReservationReport(){
        return "";
    }
    
}
