
package com.mycompany.hotelreservationsystem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Handles exporting a reservation report to a text file. */
public final class ReservationReportFileHandler {

    private static final Path REPORT_DIRECTORY = Paths.get("reports");
    private static final DateTimeFormatter FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ReservationReportFileHandler() {
        // Utility class: no objects are needed.
    }

    /**
     * Saves the supplied report as a UTF-8 text file.
     * The reports directory is created automatically if it does not exist.
     *
     * @param reportContent text that will be written to the file
     * @return path of the created report file
     * @throws IOException if the directory or file cannot be created/written
     */
    public static Path saveReport(String reportContent) throws IOException {
        if (reportContent == null) {
            throw new IllegalArgumentException("Report content cannot be null.");
        }

        Files.createDirectories(REPORT_DIRECTORY);

        String fileName = "reservation_report_"
                + LocalDateTime.now().format(FILE_DATE_FORMAT)
                + ".txt";
        Path reportPath = REPORT_DIRECTORY.resolve(fileName);

        Files.writeString(
                reportPath,
                reportContent,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );

        return reportPath;
    }
}
