# Hotel Reservation System (Core Java + Swing)

A complete, beginner-friendly, object-oriented **Hotel Reservation System** built using **Core Java (Java 17+)**, **Java Swing** for the desktop GUI, and **Java File I/O** for persistent storage.

## Features

1. **Welcome Dashboard**
   - Live summary KPIs (Total Rooms, Available Today, Active Reservations, Confirmed Revenue)
   - Quick-action shortcuts and Recent Reservations overview table
2. **Hotel Room Listing & Availability**
   - 11 pre-configured sample rooms across 3 categories:
     - **Standard Room** (Rooms 101–104)
     - **Deluxe Room** (Rooms 201–204)
     - **Suite Room** (Rooms 301–303)
   - Filter by category or check availability for any custom Check-In / Check-Out date range
   - Toggle manual room availability or jump directly to booking the selected room
3. **Search & Booking Form**
   - Search available rooms by category and dates
   - Enter customer name, phone number, and guest count
   - Automatic & manual total amount calculation (`nights × price per night`)
   - Full input & overlap validation
4. **Simulated Payment Section**
   - Supports **Cash Payment**, **UPI Payment**, and **Card Payment**
   - Supports **Pending**, **Successful**, and **Failed** simulated payment states
   - Complete or retry pending payments directly from the Payment Center or Reservation Details
5. **Reservation Management & Booking History**
   - Unique Booking ID generation (`BK-1001`, `BK-1002`, ...)
   - Search by Booking ID, customer name, phone number, or room number
   - View full booking & payment details
   - Cancel reservations and automatically release room availability
6. **File I/O Persistence (`data/` directory)**
   - Automatically saves and reloads `rooms.csv`, `customers.csv`, `payments.csv`, and `reservations.csv`
   - All bookings and room states persist across application restarts

---

## OOP Concepts Demonstrated

- **Abstraction:** `abstract class Room` defines abstract contract methods (`getRoomType()`, `getMaxGuests()`, `getAmenities()`).
- **Inheritance:** `StandardRoom`, `DeluxeRoom`, and `SuiteRoom` extend `Room`.
- **Polymorphism:** Rooms are managed uniformly through `Room` references with overridden category behavior and `calculatePrice(long nights)`.
- **Encapsulation:** Private fields with validated getters/setters across `Room`, `Customer`, `Payment`, `Reservation`, and `Hotel`.
- **Separation of Concerns:** Dedicated `model`, `service` (`BookingManager`), `storage` (`FileManager`), and `ui` (`HotelReservationGUI`) layers.

---

## Project Structure

```text
hotel reservation/
├── data/                                  # Auto-generated CSV files for File I/O persistence
├── src/
│   ├── main/java/com/hotelreservation/
│   │   ├── Main.java                      # Application entry point
│   │   ├── model/
│   │   │   ├── Hotel.java
│   │   │   ├── Room.java                  # Abstract base class
│   │   │   ├── StandardRoom.java
│   │   │   ├── DeluxeRoom.java
│   │   │   ├── SuiteRoom.java
│   │   │   ├── Customer.java
│   │   │   ├── Reservation.java
│   │   │   └── Payment.java
│   │   ├── service/
│   │   │   └── BookingManager.java        # Validation, search, booking, cancellation
│   │   ├── storage/
│   │   │   └── FileManager.java           # Java File I/O CSV persistence
│   │   └── ui/
│   │       └── HotelReservationGUI.java   # Swing graphical user interface
│   └── test/java/com/hotelreservation/
│       └── HotelSystemTest.java           # Automated feature & validation tests
├── pom.xml
└── README.md
```

---

## How to Compile and Run

### Option 1: Using Standard JDK (`javac` & `java`) — No extra tools required

1. Open PowerShell or Command Prompt in the project root directory.
2. Compile the application:
   ```powershell
   mkdir out -Force
   javac -d out (Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName })
   ```
   *(Or on Command Prompt / Git Bash with Java 17+)*:
   ```bash
   mkdir -p out
   javac -d out $(find src/main/java -name "*.java")
   ```
3. Run the application:
   ```powershell
   java -cp out com.hotelreservation.Main
   ```

### Option 2: Run the Automated Test Suite

```powershell
mkdir out-test -Force
$files = (Get-ChildItem -Recurse -Filter *.java src\main\java, src\test\java | ForEach-Object { $_.FullName })
javac -d out-test $files
java -cp out-test com.hotelreservation.HotelSystemTest
```

### Option 3: Using Maven (if installed)

```bash
mvn compile exec:java
```
