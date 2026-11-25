
package com.mycompany.hotelreservationsystem;

public interface Reportable {
    
    //implemented by the adminstrator to generate reservation reports.
    public String generateReservationReport(HotelData data);
    
}
