package com.mycompany.hotelreservationsystem;

import java.io.IOException;
import java.io.PrintWriter;

// A task (Runnable) that writes a report to a text file.
// It runs in its own thread, so the menu stays usable while the report is being exported.
public class ReportExporter implements Runnable {

    private final String fileName;
    private final String content;

    public ReportExporter(String fileName, String content) {
        this.fileName = fileName;
        this.content = content;
    }

    @Override
    public void run() {
        try {
            // Short delay only to simulate a long-running task, so the user can see
            // that the menu keeps working. It can be removed.
            Thread.sleep(2000);

            writeToFile(fileName, content);
            System.out.println("\n[Report] Export completed successfully: " + fileName);
        } catch (InterruptedException ex) {
            System.out.println("\n[Report] Export was interrupted.");
        } catch (IOException ex) {
            System.out.println("\n[Report] Export failed: " + ex.getMessage());
        }
    }

    // synchronized: if two exports run at the same time, only one thread writes at a time.
    private static synchronized void writeToFile(String fileName, String content) throws IOException {
        try (PrintWriter output = new PrintWriter(fileName)) {
            output.print(content);
            // PrintWriter does not throw write errors, so we check for them.
            if (output.checkError()) {
                throw new IOException("could not write to " + fileName);
            }
        }
    }
}
