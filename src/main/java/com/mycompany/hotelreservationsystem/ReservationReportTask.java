
package com.mycompany.hotelreservationsystem;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * A background task that exports a reservation report to a text file.
 * It implements Runnable so it can be executed by a separate Thread.
 */
public class ReservationReportTask implements Runnable {

    private final String reportContent;

    public ReservationReportTask(String reportContent) {
        this.reportContent = Objects.requireNonNull(
                reportContent, "Report content cannot be null.");
    }

    @Override
    public void run() {
        try {
            Path savedFile = ReservationReportFileHandler.saveReport(reportContent);
            System.out.println("\n[" + Thread.currentThread().getName()
                    + "] Report saved successfully.");
            System.out.println("File location: " + savedFile.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("\n[" + Thread.currentThread().getName()
                    + "] Could not save the report: " + e.getMessage());
        }
    }
}
