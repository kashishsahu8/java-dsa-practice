import java.io.*;
import java.util.*;

/**
 * ===================================================================
 *  Hotel Reservation System
 *  A simple console-based Java application for managing hotel rooms
 *  and reservations. Designed to be beginner-friendly and easy to
 *  read, while still covering booking, cancellation, and file-based
 *  persistence.
 * ===================================================================
 */
public class HotelReservationSystem {

    public static void main(String[] args) {
        HotelManager manager = new HotelManager();
        manager.run();
    }
}

/**
 * Represents a single hotel room.
 */
class Room {
    private int roomNumber;
    private String category;      // Standard, Deluxe, Suite
    private double pricePerNight;
    private boolean isBooked;

    public Room(int roomNumber, String category, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        this.isBooked = booked;
    }

    @Override
    public String toString() {
        String status = isBooked ? "BOOKED" : "AVAILABLE";
        return String.format("Room #%-4d | %-8s | Rs.%-8.2f/night | %s",
                roomNumber, category, pricePerNight, status);
    }
}

/**
 * Represents a confirmed reservation made by a guest.
 */
class Reservation {
    private int bookingId;
    private String guestName;
    private Room room;
    private int nights;
    private double totalAmount;
    private String paymentStatus; // "PAID" or "PENDING"

    public Reservation(int bookingId, String guestName, Room room, int nights,
                        double totalAmount, String paymentStatus) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.room = room;
        this.nights = nights;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getGuestName() {
        return guestName;
    }

    public Room getRoom() {
        return room;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Converts this reservation into a single pipe-delimited line for
     * saving to the reservations file.
     * Format:
     * bookingId|guestName|roomNumber|category|pricePerNight|nights|totalAmount|paymentStatus
     */
    public String toFileLine() {
        return bookingId + "|" + guestName + "|" + room.getRoomNumber() + "|" +
                room.getCategory() + "|" + room.getPricePerNight() + "|" +
                nights + "|" + totalAmount + "|" + paymentStatus;
    }

    @Override
    public String toString() {
        return String.format(
                "Booking #%-4d | Guest: %-15s | Room #%-4d (%-8s) | %d night(s) | Total: Rs.%-9.2f | Payment: %s",
                bookingId, guestName, room.getRoomNumber(), room.getCategory(),
                nights, totalAmount, paymentStatus);
    }
}

/**
 * Handles all hotel operations: room setup, searching, booking,
 * cancellation, persistence, and the main menu loop.
 */
class HotelManager {
    private static final String FILE_NAME = "reservations.txt";

    private List<Room> rooms = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private int nextBookingId = 1;

    private Scanner scanner = new Scanner(System.in);

    public HotelManager() {
        initializeRooms();
        loadReservations();
    }

    /**
     * Sets up a fixed inventory of rooms every time the program starts.
     * (Room inventory itself is not persisted -- only bookings are.)
     */
    private void initializeRooms() {
        // Standard rooms
        rooms.add(new Room(101, "Standard", 1500.00));
        rooms.add(new Room(102, "Standard", 1500.00));
        rooms.add(new Room(103, "Standard", 1600.00));
        rooms.add(new Room(104, "Standard", 1600.00));

        // Deluxe rooms
        rooms.add(new Room(201, "Deluxe", 2500.00));
        rooms.add(new Room(202, "Deluxe", 2500.00));
        rooms.add(new Room(203, "Deluxe", 2700.00));

        // Suite rooms
        rooms.add(new Room(301, "Suite", 4500.00));
        rooms.add(new Room(302, "Suite", 5000.00));
    }

    /**
     * Loads any previously saved reservations from reservations.txt,
     * rebuilds the Reservation objects, and marks the corresponding
     * rooms as booked. Also restores the next booking ID counter.
     */
    private void loadReservations() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return; // Nothing to load on first run
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int maxId = 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length != 8) {
                    continue; // Skip malformed lines
                }

                int bookingId = Integer.parseInt(parts[0]);
                String guestName = parts[1];
                int roomNumber = Integer.parseInt(parts[2]);
                // parts[3] = category, parts[4] = pricePerNight (used only to display/verify)
                int nights = Integer.parseInt(parts[5]);
                double totalAmount = Double.parseDouble(parts[6]);
                String paymentStatus = parts[7];

                Room room = findRoomByNumber(roomNumber);
                if (room != null) {
                    room.setBooked(true);
                    Reservation reservation = new Reservation(
                            bookingId, guestName, room, nights, totalAmount, paymentStatus);
                    reservations.add(reservation);

                    if (bookingId > maxId) {
                        maxId = bookingId;
                    }
                }
            }

            nextBookingId = maxId + 1;

        } catch (IOException e) {
            System.out.println("Warning: Could not load existing reservations (" + e.getMessage() + ")");
        } catch (NumberFormatException e) {
            System.out.println("Warning: Found corrupted data while loading reservations.");
        }
    }

    /**
     * Saves the full current list of reservations to reservations.txt,
     * overwriting the file each time. Called after every booking or
     * cancellation so the file always reflects the current state.
     */
    private void saveReservations() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Reservation r : reservations) {
                writer.println(r.toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Error: Could not save reservations (" + e.getMessage() + ")");
        }
    }

    private Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    private Reservation findReservationById(int bookingId) {
        for (Reservation r : reservations) {
            if (r.getBookingId() == bookingId) {
                return r;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Main menu loop
    // ---------------------------------------------------------------
    public void run() {
        System.out.println("=================================================");
        System.out.println("   WELCOME TO THE JAVA HOTEL RESERVATION SYSTEM");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewAvailableRooms();
                    break;
                case "2":
                    bookRoom();
                    break;
                case "3":
                    cancelReservation();
                    break;
                case "4":
                    viewAllBookings();
                    break;
                case "5":
                    running = false;
                    System.out.println("\nThank you for using the Hotel Reservation System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 5.");
            }
        }

        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n-------------------- MAIN MENU --------------------");
        System.out.println("1. View Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel Reservation");
        System.out.println("4. View All Bookings");
        System.out.println("5. Exit");
        System.out.print("Enter your choice: ");
    }

    // ---------------------------------------------------------------
    // Feature 3: Search & Categorization
    // ---------------------------------------------------------------
    private void viewAvailableRooms() {
        System.out.println("\nView rooms by:");
        System.out.println("1. All Categories");
        System.out.println("2. Standard");
        System.out.println("3. Deluxe");
        System.out.println("4. Suite");
        System.out.print("Enter your choice: ");
        String choice = scanner.nextLine().trim();

        String filterCategory = null;
        switch (choice) {
            case "1":
                filterCategory = null;
                break;
            case "2":
                filterCategory = "Standard";
                break;
            case "3":
                filterCategory = "Deluxe";
                break;
            case "4":
                filterCategory = "Suite";
                break;
            default:
                System.out.println("Invalid choice. Showing all categories by default.");
        }

        System.out.println("\n--------------- AVAILABLE ROOMS ---------------");
        boolean anyFound = false;
        for (Room room : rooms) {
            boolean matchesCategory = (filterCategory == null) || room.getCategory().equalsIgnoreCase(filterCategory);
            if (!room.isBooked() && matchesCategory) {
                System.out.println(room);
                anyFound = true;
            }
        }
        if (!anyFound) {
            System.out.println("No available rooms found for this category.");
        }
    }

    // ---------------------------------------------------------------
    // Feature 4: Booking & Payment Simulation
    // ---------------------------------------------------------------
    private void bookRoom() {
        System.out.print("\nEnter the room number you want to book: ");
        int roomNumber;
        try {
            roomNumber = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        Room room = findRoomByNumber(roomNumber);
        if (room == null) {
            System.out.println("No room exists with number " + roomNumber + ".");
            return;
        }
        if (room.isBooked()) {
            System.out.println("Sorry, Room #" + roomNumber + " is already booked.");
            return;
        }

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();
        if (guestName.isEmpty()) {
            System.out.println("Guest name cannot be empty. Booking cancelled.");
            return;
        }

        int nights;
        System.out.print("Enter number of nights: ");
        try {
            nights = Integer.parseInt(scanner.nextLine().trim());
            if (nights <= 0) {
                System.out.println("Number of nights must be positive. Booking cancelled.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of nights. Booking cancelled.");
            return;
        }

        double totalAmount = nights * room.getPricePerNight();

        System.out.println("\n--------------- BOOKING SUMMARY ---------------");
        System.out.println("Guest Name   : " + guestName);
        System.out.println("Room         : #" + room.getRoomNumber() + " (" + room.getCategory() + ")");
        System.out.println("Nights       : " + nights);
        System.out.printf("Total Amount : Rs.%.2f%n", totalAmount);

        System.out.print("\nProceed with payment simulation? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("yes") && !confirm.equalsIgnoreCase("y")) {
            System.out.println("Booking cancelled by user.");
            return;
        }

        String paymentStatus = simulatePayment(totalAmount);

        if (paymentStatus.equals("PAID")) {
            room.setBooked(true);
            Reservation reservation = new Reservation(
                    nextBookingId, guestName, room, nights, totalAmount, paymentStatus);
            reservations.add(reservation);
            nextBookingId++;

            saveReservations();

            System.out.println("\nReservation confirmed!");
            System.out.println(reservation);
        } else {
            System.out.println("\nPayment failed. Reservation was not created. Please try again.");
        }
    }

    /**
     * Simulates a payment transaction. In a real system this would
     * connect to a payment gateway; here we simply pretend to process
     * the payment and always succeed, printing a short "processing"
     * message for realism.
     */
    private String simulatePayment(double amount) {
        System.out.printf("%nProcessing payment of Rs.%.2f...%n", amount);
        try {
            Thread.sleep(800); // Small pause to simulate transaction time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Payment successful.");
        return "PAID";
    }

    // ---------------------------------------------------------------
    // Feature 5: Cancel Reservation
    // ---------------------------------------------------------------
    private void cancelReservation() {
        System.out.print("\nEnter the Booking ID to cancel: ");
        int bookingId;
        try {
            bookingId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Booking ID.");
            return;
        }

        Reservation reservation = findReservationById(bookingId);
        if (reservation == null) {
            System.out.println("No reservation found with Booking ID " + bookingId + ".");
            return;
        }

        System.out.println("\nReservation found:");
        System.out.println(reservation);
        System.out.print("Are you sure you want to cancel this booking? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("yes") && !confirm.equalsIgnoreCase("y")) {
            System.out.println("Cancellation aborted.");
            return;
        }

        reservation.getRoom().setBooked(false);
        reservations.remove(reservation);
        saveReservations();

        System.out.println("Booking #" + bookingId + " has been cancelled. Room #" +
                reservation.getRoom().getRoomNumber() + " is now available again.");
    }

    // ---------------------------------------------------------------
    // Feature 6 (display side): View All Bookings
    // ---------------------------------------------------------------
    private void viewAllBookings() {
        System.out.println("\n--------------- ALL BOOKINGS ---------------");
        if (reservations.isEmpty()) {
            System.out.println("There are no bookings yet.");
            return;
        }
        for (Reservation r : reservations) {
            System.out.println(r);
        }
    }
}