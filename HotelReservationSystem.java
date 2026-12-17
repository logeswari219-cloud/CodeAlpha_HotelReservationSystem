import java.util.*;
import java.io.*;

class Room {

    int roomNumber;
    String category;
    double price;

    Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
    }
}

class Booking {

    int bookingId;
    String customerName;
    int roomNumber;
    String category;
    int nights;
    double amount;
    String paymentStatus;
    boolean active;

    Booking(int bookingId, String customerName,
            int roomNumber, String category,
            int nights, double amount) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.nights = nights;
        this.amount = amount;
        this.paymentStatus = "PENDING";
        this.active = true;
    }
}

public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static int nextBookingId = 1001;

    static final String FILE_NAME = "hotel_bookings.txt";

    // Initialize hotel rooms
    static void initializeRooms() {

        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));

        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));

        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
    }

    // Check room availability
    static boolean isRoomAvailable(int roomNumber) {

        for (Booking b : bookings) {

            if (b.roomNumber == roomNumber && b.active) {
                return false;
            }
        }

        return true;
    }

    // Display available rooms
    static void viewAvailableRooms() {

        System.out.println("\n------ AVAILABLE ROOMS ------");

        boolean found = false;

        for (Room r : rooms) {

            if (isRoomAvailable(r.roomNumber)) {

                System.out.println(
                    "Room: " + r.roomNumber +
                    " | Category: " + r.category +
                    " | Price: Rs." + r.price
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No rooms available!");
        }
    }

    // Search rooms by category
    static void searchRooms() {

        System.out.print("\nEnter Category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine().trim();

        boolean found = false;

        System.out.println("\n------ SEARCH RESULTS ------");

        for (Room r : rooms) {

            if (r.category.equalsIgnoreCase(category)
                    && isRoomAvailable(r.roomNumber)) {

                System.out.println(
                    "Room Number: " + r.roomNumber +
                    " | Price: Rs." + r.price + " per night"
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No available rooms in this category!");
        }
    }

    // Book a room
    static void bookRoom() {

        viewAvailableRooms();

        System.out.print("\nEnter Room Number: ");
        int roomNumber = readInt();

        Room selectedRoom = null;

        for (Room r : rooms) {

            if (r.roomNumber == roomNumber) {
                selectedRoom = r;
                break;
            }
        }

        if (selectedRoom == null ||
                !isRoomAvailable(roomNumber)) {

            System.out.println("Room is not available!");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }

        System.out.print("Enter Number of Nights: ");
        int nights = readInt();

        if (nights <= 0) {
            System.out.println("Invalid number of nights!");
            return;
        }

        double amount = selectedRoom.price * nights;

        Booking booking = new Booking(
            nextBookingId++,
            name.replace("|", " "),
            roomNumber,
            selectedRoom.category,
            nights,
            amount
        );

        bookings.add(booking);
        saveBookings();

        System.out.println("\n------ BOOKING SUCCESSFUL ------");

        displayBooking(booking);

        System.out.print(
            "\nDo you want to make payment now? (yes/no): "
        );

        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            simulatePayment(booking);
        }
    }

    // Payment simulation
    static void simulatePayment(Booking booking) {

        if (!booking.active) {
            System.out.println("This booking is cancelled!");
            return;
        }

        if (booking.paymentStatus.equals("PAID")) {
            System.out.println("Payment already completed!");
            return;
        }

        System.out.println("\n------ PAYMENT SIMULATION ------");

        System.out.println("1. Card");
        System.out.println("2. UPI");
        System.out.println("3. Cash");

        System.out.print("Choose Payment Method: ");
        int choice = readInt();

        if (choice < 1 || choice > 3) {
            System.out.println("Invalid payment method!");
            return;
        }

        System.out.println("Amount: Rs." + booking.amount);

        System.out.print("Confirm simulated payment? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {

            booking.paymentStatus = "PAID";

            saveBookings();

            System.out.println("Payment Successful!");
            System.out.println("Payment Status: PAID");

        } else {

            System.out.println("Payment Cancelled!");
        }
    }

    // Cancel reservation
    static void cancelBooking() {

        System.out.print("\nEnter Booking ID: ");
        int id = readInt();

        for (Booking b : bookings) {

            if (b.bookingId == id && b.active) {

                b.active = false;

                saveBookings();

                System.out.println("Booking Cancelled Successfully!");
                return;
            }
        }

        System.out.println("Active Booking Not Found!");
    }

    // Display booking details
    static void displayBooking(Booking b) {

        System.out.println("\n------------------------------");
        System.out.println("Booking ID    : " + b.bookingId);
        System.out.println("Customer Name : " + b.customerName);
        System.out.println("Room Number   : " + b.roomNumber);
        System.out.println("Room Category : " + b.category);
        System.out.println("Nights        : " + b.nights);
        System.out.println("Total Amount  : Rs." + b.amount);
        System.out.println("Payment       : " + b.paymentStatus);
        System.out.println("Status        : " +
                (b.active ? "Active" : "Cancelled"));
        System.out.println("------------------------------");
    }

    static void viewBookings() {

        if (bookings.isEmpty()) {
            System.out.println("No bookings found!");
            return;
        }

        System.out.println("\n------ BOOKING DETAILS ------");

        for (Booking b : bookings) {
            displayBooking(b);
        }
    }

    // Save booking details into file
    static void saveBookings() {

        try (PrintWriter pw = new PrintWriter(
                new FileWriter(FILE_NAME))) {

            for (Booking b : bookings) {

                pw.println(
                    b.bookingId + "|" +
                    b.customerName + "|" +
                    b.roomNumber + "|" +
                    b.category + "|" +
                    b.nights + "|" +
                    b.amount + "|" +
                    b.paymentStatus + "|" +
                    b.active
                );
            }

        } catch (IOException e) {

            System.out.println("Error saving booking details!");
        }
    }

    // Load booking details from file
    static void loadBookings() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (Scanner fileReader = new Scanner(file)) {

            while (fileReader.hasNextLine()) {

                String line = fileReader.nextLine();

                String[] data = line.split("\\|", -1);

                if (data.length != 8) {
                    continue;
                }

                Booking b = new Booking(
                    Integer.parseInt(data[0]),
                    data[1],
                    Integer.parseInt(data[2]),
                    data[3],
                    Integer.parseInt(data[4]),
                    Double.parseDouble(data[5])
                );

                b.paymentStatus = data[6];
                b.active = Boolean.parseBoolean(data[7]);

                bookings.add(b);

                if (b.bookingId >= nextBookingId) {
                    nextBookingId = b.bookingId + 1;
                }
            }

        } catch (Exception e) {

            System.out.println("Error loading booking details!");
        }
    }

    // Read integer safely
    static int readInt() {

        while (true) {

            try {

                int value = Integer.parseInt(sc.nextLine().trim());

                return value;

            } catch (NumberFormatException e) {

                System.out.print("Enter a valid number: ");
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        initializeRooms();
        loadBookings();

        int choice;

        System.out.println("==================================");
        System.out.println("      HOTEL RESERVATION SYSTEM");
        System.out.println("==================================");

        do {

            System.out.println("\n1. View Available Rooms");
            System.out.println("2. Search Rooms");
            System.out.println("3. Book a Room");
            System.out.println("4. Cancel Booking");
            System.out.println("5. View Booking Details");
            System.out.println("6. Make Payment");
            System.out.println("7. Exit");

            System.out.print("\nEnter Your Choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    viewAvailableRooms();
                    break;

                case 2:
                    searchRooms();
                    break;

                case 3:
                    bookRoom();
                    break;

                case 4:
                    cancelBooking();
                    break;

                case 5:
                    viewBookings();
                    break;

                case 6:

                    System.out.print("Enter Booking ID: ");
                    int id = readInt();

                    boolean found = false;

                    for (Booking b : bookings) {

                        if (b.bookingId == id && b.active) {

                            simulatePayment(b);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println("Active Booking Not Found!");
                    }

                    break;

                case 7:
                    System.out.println("Thank You! Visit Again!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 7);

        sc.close();
    }
}