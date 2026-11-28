# Hotel Reservation System - setup and run instructions

Requirements: JDK 17+, Maven (NetBeans bundles it), MySQL 8.0.16+.

## 1. Create the database

1. Open MySQL Workbench, connect to your local server, then File > Open SQL Script and choose `database/hotel_reservation.sql`.
2. Run the whole script (lightning bolt). It drops and recreates the `hotel_reservation` database with sample data.

## 2. Set the database password

Open `src/main/java/com/mycompany/hotelreservationsystem/DBConnection.java` and set `PASSWORD` to your MySQL root password
(or run with `-Ddb.user=... -Ddb.password=...`).

## 3. Build, test and run

* NetBeans: open the folder as a Maven project, Clean and Build, then run `HotelReservationSystem.java` (Run File).
* Tests: right-click the project > Test (17 JUnit 5 tests), or `mvn test`.
* Command line: `mvn compile exec:java` (main class is set in `pom.xml`).

## Sample logins (from the SQL script)

| Role | Username | Password |
|---|---|---|
| Administrator | admin | admin123 |
| Receptionist | reception1 | rec123 |
| Guest | sara / noura / lama | sara123 / noura123 / lama123 |

New guests can register from the login menu.

## Reports

Administrator menu > "Generate Reservation Report" displays the report and exports it to a text file in the project's working directory using a separate thread. The file name includes the current date and time. A completion or error message is displayed when the export task finishes, while the administrator can continue using the menu.