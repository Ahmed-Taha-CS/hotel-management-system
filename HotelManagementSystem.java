package com.mycompany.hotelmanagementsystem;

import java.util.*;
import java.io.*;

public class HotelManagementSystem {
    // Main storage lists for all hotel data
    private static List<User> users = new ArrayList<>();        // All users (Admin, Receptionist, Guest)
    private static List<Room> rooms = new ArrayList<>();        // All available rooms
    private static List<Service> services = new ArrayList<>();  // Additional services
    private static List<Reservation> reservations = new ArrayList<>(); // All bookings
    private static Scanner scanner = new Scanner(System.in);    // For user input
    
    public static void main(String[] args) {
        // Start the hotel management system
        loadData();  // Load existing data from files
        
        // Create a default admin if no admin exists
        if (users.isEmpty()) {
            users.add(new Admin(1, "System Admin"));
            System.out.println("Default admin created: ID 1, Name: System Admin");
        }
        
        showMainMenu();  // Show the main menu
    }
    
    // Load all data from files
    private static void loadData() {
        users = FileHandler.loadUsers();          // Load users from file
        rooms = FileHandler.loadRooms();          // Load rooms from file
        services = FileHandler.loadServices();    // Load services from file
        reservations = FileHandler.loadReservations(); // Load reservations from file
        System.out.println("✓ Data loaded successfully!");
    }
    
    // Save all data to files
    private static void saveData() {
        FileHandler.saveData(users, rooms, services, reservations);
    }
    
    // Display the main menu
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n=== HOTEL MANAGEMENT SYSTEM ===");
            System.out.println("1. Admin Functions");
            System.out.println("2. Receptionist Functions");
            System.out.println("3. Guest Functions");
            System.out.println("4. Save Data");
            System.out.println("5. Exit");
            System.out.print("Select option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: adminMenu(); break;          // Go to admin menu
                    case 2: receptionistMenu(); break;   // Go to receptionist menu
                    case 3: guestMenu(); break;          // Go to guest menu
                    case 4: saveData(); break;           // Save data to files
                    case 5:                               // Exit program
                        saveData();                      // Save before exiting
                        System.out.println("Goodbye!");
                        return;
                    default: System.out.println("✗ Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number!");
            }
        }
    }
    
    // Admin menu - only accessible by admin
    private static void adminMenu() {
        Admin admin = getAdmin();  // Get the admin user
        if (admin == null) {
            System.out.println("✗ No admin found!");
            return;
        }
        
        while (true) {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Manage Rooms");
            System.out.println("2. Manage Services");
            System.out.println("3. Manage Users");
            System.out.println("4. View Reports");
            System.out.println("5. Back to Main");
            System.out.print("Select option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: manageRooms(admin); break;
                    case 2: manageServices(admin); break;
                    case 3: manageUsers(admin); break;
                    case 4: viewReports(admin); break;
                    case 5: return;  // Go back to main menu
                    default: System.out.println("✗ Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number!");
            }
        }
    }
    
    // Room management section for admin
    private static void manageRooms(Admin admin) {
        while (true) {
            System.out.println("\n=== ROOM MANAGEMENT ===");
            System.out.println("1. Add Room");
            System.out.println("2. Remove Room");
            System.out.println("3. Edit Room");
            System.out.println("4. List All Rooms");
            System.out.println("5. Search Rooms");
            System.out.println("6. Back");
            System.out.print("Select option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: addRoom(admin); break;
                    case 2: removeRoom(admin); break;
                    case 3: editRoom(admin); break;
                    case 4: listRooms(); break;
                    case 5: searchRooms(admin); break;
                    case 6: return;  // Back to admin menu
                    default: System.out.println("✗ Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number!");
            }
        }
    }
    
    // Add a new room to the system
    private static void addRoom(Admin admin) {
        try {
            System.out.print("Enter room number: ");
            int roomNumber = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter category (Standard/Deluxe/Suite): ");
            String category = scanner.nextLine();
            
            System.out.print("Enter price per night: ");
            double price = Double.parseDouble(scanner.nextLine());
            
            Room room = new Room(roomNumber, category, price);
            admin.addRoom(rooms, room);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter numbers for room number and price.");
        }
    }
    
    // Remove a room from the system
    private static void removeRoom(Admin admin) {
        try {
            System.out.print("Enter room number to remove: ");
            int roomNumber = Integer.parseInt(scanner.nextLine());
            admin.removeRoom(rooms, roomNumber);
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid room number!");
        }
    }
    
    // Edit room information
    private static void editRoom(Admin admin) {
        try {
            System.out.print("Enter room number to edit: ");
            int roomNumber = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter new category (press Enter to skip): ");
            String newCategory = scanner.nextLine();
            if (newCategory.trim().isEmpty()) newCategory = null;
            
            System.out.print("Enter new price (0 to skip): ");
            double newPrice = Double.parseDouble(scanner.nextLine());
            
            admin.editRoom(rooms, roomNumber, newCategory, newPrice);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter numbers for room number and price.");
        }
    }
    
    // List all rooms in the system
    private static void listRooms() {
        System.out.println("\n=== ALL ROOMS ===");
        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        
        for (Room room : rooms) {
            System.out.println(room);
        }
    }
    
    // Search rooms based on different criteria
    private static void searchRooms(Admin admin) {
        System.out.println("\n=== SEARCH ROOMS ===");
        System.out.println("Search by: 1. Category 2. Room Number 3. Price");
        System.out.print("Select option: ");
        
        try {
            int option = Integer.parseInt(scanner.nextLine());
            String field = "";
            String value = "";
            
            switch (option) {
                case 1:
                    field = "category";
                    System.out.print("Enter category: ");
                    value = scanner.nextLine();
                    break;
                case 2:
                    field = "roomnumber";
                    System.out.print("Enter room number: ");
                    value = scanner.nextLine();
                    break;
                case 3:
                    field = "price";
                    System.out.print("Enter price: ");
                    value = scanner.nextLine();
                    break;
                default:
                    System.out.println("✗ Invalid option!");
                    return;
            }
            
            List<Room> results = admin.searchRooms(rooms, field, value);
            if (results.isEmpty()) {
                System.out.println("No rooms found.");
            } else {
                System.out.println("\nSearch Results:");
                for (Room room : results) {
                    System.out.println(room);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid number!");
        }
    }
    
    // Service management for admin
    private static void manageServices(Admin admin) {
        while (true) {
            System.out.println("\n=== SERVICE MANAGEMENT ===");
            System.out.println("1. Add Service");
            System.out.println("2. Remove Service");
            System.out.println("3. List Services");
            System.out.println("4. Back");
            System.out.print("Select option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: addService(admin); break;
                    case 2: removeService(admin); break;
                    case 3: listServices(); break;
                    case 4: return;
                    default: System.out.println("✗ Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number!");
            }
        }
    }
    
    // Add a new service
    private static void addService(Admin admin) {
        try {
            System.out.print("Enter service ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter service name: ");
            String name = scanner.nextLine();
            
            System.out.print("Enter description: ");
            String description = scanner.nextLine();
            
            System.out.print("Enter price: ");
            double price = Double.parseDouble(scanner.nextLine());
            
            Service service = new Service(id, name, description, price);
            admin.addService(services, service);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter numbers for ID and price.");
        }
    }
    
    // Remove a service
    private static void removeService(Admin admin) {
        try {
            System.out.print("Enter service ID to remove: ");
            int serviceId = Integer.parseInt(scanner.nextLine());
            admin.removeService(services, serviceId);
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid service ID!");
        }
    }
    
    // List all services
    private static void listServices() {
        System.out.println("\n=== ALL SERVICES ===");
        if (services.isEmpty()) {
            System.out.println("No services available.");
            return;
        }
        
        for (Service service : services) {
            System.out.println(service);
        }
    }
    
    // User management for admin
    private static void manageUsers(Admin admin) {
        while (true) {
            System.out.println("\n=== USER MANAGEMENT ===");
            System.out.println("1. Add Receptionist");
            System.out.println("2. Add Guest");
            System.out.println("3. Remove User");
            System.out.println("4. List Users");
            System.out.println("5. Back");
            System.out.print("Select option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: addReceptionist(admin); break;
                    case 2: addGuest(admin); break;
                    case 3: removeUser(admin); break;
                    case 4: listUsers(); break;
                    case 5: return;
                    default: System.out.println("✗ Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number!");
            }
        }
    }
    
    // Add a new receptionist
    private static void addReceptionist(Admin admin) {
        try {
            System.out.print("Enter receptionist ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            
            Receptionist receptionist = new Receptionist(id, name);
            admin.addUser(users, receptionist);
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid ID!");
        }
    }
    
    // Add a new guest
    private static void addGuest(Admin admin) {
        try {
            System.out.print("Enter guest ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            
            Guest guest = new Guest(id, name);
            admin.addUser(users, guest);
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid ID!");
        }
    }
    
    // Remove a user
    private static void removeUser(Admin admin) {
        try {
            System.out.print("Enter user ID to remove: ");
            int userId = Integer.parseInt(scanner.nextLine());
            admin.removeUser(users, userId);
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid user ID!");
        }
    }
    
    // List all users
    private static void listUsers() {
        System.out.println("\n=== ALL USERS ===");
        for (User user : users) {
            String type = user.getClass().getSimpleName();
            System.out.println(type + ": " + user);
        }
    }
    
    // View reports (admin only)
    private static void viewReports(Admin admin) {
        System.out.println("\n=== REPORTS ===");
        System.out.println("1. Room Categories Report");
        System.out.println("2. User Statistics");
        System.out.println("3. Reservation Reports");
        System.out.print("Select option: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1: admin.generateRoomReport(rooms); break;
                case 2: generateUserReport(); break;
                case 3: generateReservationReport(); break;
                default: System.out.println("✗ Invalid choice!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a number!");
        }
    }
    
    // Generate user statistics report
    private static void generateUserReport() {
        System.out.println("\n=== USER STATISTICS ===");
        
        int receptionistCount = 0;
        int guestCount = 0;
        
        // Count different types of users
        for (User user : users) {
            if (user instanceof Receptionist) receptionistCount++;
            else if (user instanceof Guest) guestCount++;
        }
        
        System.out.println("Total Users: " + users.size());
        System.out.println("Receptionists: " + receptionistCount);
        System.out.println("Guests: " + guestCount);
    }
    
    // Generate reservation statistics report
    private static void generateReservationReport() {
        System.out.println("\n=== RESERVATION REPORT ===");
        System.out.println("Total Reservations: " + reservations.size());
        
        int confirmed = 0, cancelled = 0, checkedOut = 0;
        double totalRevenue = 0;
        
        // Count reservations by status and calculate revenue
        for (Reservation r : reservations) {
            switch (r.getStatus()) {
                case "Confirmed": confirmed++; break;
                case "Cancelled": cancelled++; break;
                case "Checked-Out": 
                    checkedOut++; 
                    totalRevenue += r.getTotalPrice();
                    break;
            }
        }
        
        System.out.println("Confirmed: " + confirmed);
        System.out.println("Cancelled: " + cancelled);
        System.out.println("Checked-Out: " + checkedOut);
        System.out.println("Total Revenue: $" + totalRevenue);
        
        // Calculate average revenue
        if (checkedOut > 0) {
            System.out.println("Average Revenue: $" + (totalRevenue / checkedOut));
        }
    }
    
    // Get the admin user from the list
    private static Admin getAdmin() {
        for (User user : users) {
            if (user instanceof Admin) {
                return (Admin) user;
            }
        }
        return null;
    }
    
    // Receptionist menu - for front desk operations
    private static void receptionistMenu() {
        System.out.print("Enter your receptionist ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            
            Receptionist receptionist = new Receptionist(id, name);
            
            while (true) {
                System.out.println("\n=== RECEPTIONIST MENU ===");
                System.out.println("1. Create Reservation");
                System.out.println("2. Add Service to Reservation");
                System.out.println("3. Cancel Reservation");
                System.out.println("4. Check-in Guest");
                System.out.println("5. Checkout Guest");
                System.out.println("6. View Available Rooms");
                System.out.println("7. Back to Main");
                System.out.print("Select option: ");
                
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: createReservation(receptionist); break;
                    case 2: addServiceToReservation(); break;
                    case 3: cancelReservation(); break;
                    case 4: checkInGuest(); break;
                    case 5: checkoutGuest(); break;
                    case 6: viewAvailableRooms(); break;
                    case 7: return;  // Back to main menu
                    default: System.out.println("✗ Invalid choice!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid ID!");
        }
    }
    
    // Create a new reservation
    private static void createReservation(Receptionist receptionist) {
        try {
            System.out.print("Enter guest ID: ");
            int guestId = Integer.parseInt(scanner.nextLine());
            
            Guest guest = findGuest(guestId);
            if (guest == null) {
                System.out.print("Guest not found. Enter guest name: ");
                String guestName = scanner.nextLine();
                guest = new Guest(guestId, guestName);
                users.add(guest);
            }
            
            System.out.println("\nAvailable Rooms:");
            List<Room> availableRooms = getAvailableRooms();
            
            if (availableRooms.isEmpty()) {
                System.out.println("✗ No rooms available!");
                return;
            }
            
            for (Room room : availableRooms) {
                System.out.println(room);
            }
            
            System.out.print("Select room number: ");
            int roomNumber = Integer.parseInt(scanner.nextLine());
            
            Room selectedRoom = null;
            for (Room room : availableRooms) {
                if (room.getRoomNumber() == roomNumber) {
                    selectedRoom = room;
                    break;
                }
            }
            
            if (selectedRoom == null) {
                System.out.println("✗ Invalid room selection!");
                return;
            }
            
            System.out.print("Enter check-in date (DD/MM/YYYY): ");
            String checkIn = scanner.nextLine();
            
            System.out.print("Enter check-out date (DD/MM/YYYY): ");
            String checkOut = scanner.nextLine();
            
            // Generate reservation ID
            int reservationId = reservations.isEmpty() ? 1 : 
                               reservations.get(reservations.size() - 1).getId() + 1;
            
            Reservation reservation = new Reservation(reservationId, guest, selectedRoom, 
                                                     receptionist, checkIn, checkOut);
            reservations.add(reservation);
            guest.addReservation(reservation);
            
            System.out.println("✓ Reservation created successfully!");
            System.out.println("Reservation ID: " + reservation.getId());
            System.out.println("Total Price: $" + reservation.getTotalPrice());
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter numbers for ID and room number.");
        }
    }
    
    // Get list of available rooms (not currently reserved)
    private static List<Room> getAvailableRooms() {
        List<Room> availableRooms = new ArrayList<>();
        
        // Check each room's reservation status
        for (Room room : rooms) {
            boolean isOccupied = false;
            
            for (Reservation res : reservations) {
                if (res.getRoom().getRoomNumber() == room.getRoomNumber() &&
                    (res.getStatus().equals("Confirmed") || 
                     res.getStatus().equals("Checked-In"))) {
                    isOccupied = true;
                    break;
                }
            }
            
            if (!isOccupied) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }
    
    // Add service to an existing reservation
    private static void addServiceToReservation() {
        try {
            System.out.print("Enter reservation ID: ");
            int resId = Integer.parseInt(scanner.nextLine());
            
            Reservation reservation = findReservation(resId);
            if (reservation == null) {
                System.out.println("✗ Reservation not found!");
                return;
            }
            
            System.out.println("Available Services:");
            for (Service service : services) {
                System.out.println(service);
            }
            
            System.out.print("Enter service ID to add: ");
            int serviceId = Integer.parseInt(scanner.nextLine());
            
            Service selectedService = null;
            for (Service service : services) {
                if (service.getId() == serviceId) {
                    selectedService = service;
                    break;
                }
            }
            
            if (selectedService != null) {
                reservation.addService(selectedService);
                System.out.println("✓ Service added successfully!");
                System.out.println("New Total: $" + reservation.getTotalPrice());
            } else {
                System.out.println("✗ Service not found!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input! Please enter numbers for IDs.");
        }
    }
    
    // Cancel a reservation
    private static void cancelReservation() {
        try {
            System.out.print("Enter reservation ID to cancel: ");
            int resId = Integer.parseInt(scanner.nextLine());
            
            Reservation reservation = findReservation(resId);
            if (reservation != null) {
                if (reservation.getStatus().equals("Confirmed")) {
                    reservation.setStatus("Cancelled");
                    System.out.println("✓ Reservation cancelled successfully!");
                } else {
                    System.out.println("✗ Cannot cancel this reservation! Current status: " + reservation.getStatus());
                }
            } else {
                System.out.println("✗ Reservation not found!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid reservation ID!");
        }
    }
    
    // Check-in a guest
    private static void checkInGuest() {
        try {
            System.out.print("Enter reservation ID for check-in: ");
            int resId = Integer.parseInt(scanner.nextLine());
            
            Reservation reservation = findReservation(resId);
            if (reservation != null) {
                if (reservation.getStatus().equals("Confirmed")) {
                    reservation.setStatus("Checked-In");
                    System.out.println("✓ Guest checked in successfully!");
                } else {
                    System.out.println("✗ Cannot check in this reservation! Current status: " + reservation.getStatus());
                }
            } else {
                System.out.println("✗ Reservation not found!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid reservation ID!");
        }
    }
    
    // Checkout a guest
    private static void checkoutGuest() {
        try {
            System.out.print("Enter reservation ID for checkout: ");
            int resId = Integer.parseInt(scanner.nextLine());
            
            Reservation reservation = findReservation(resId);
            if (reservation != null) {
                if (reservation.getStatus().equals("Checked-In") || 
                    reservation.getStatus().equals("Confirmed")) {
                    reservation.setStatus("Checked-Out");
                    System.out.println("✓ Guest checked out successfully!");
                    System.out.println("Final Total: $" + reservation.getTotalPrice());
                } else {
                    System.out.println("✗ Cannot checkout this reservation! Current status: " + reservation.getStatus());
                }
            } else {
                System.out.println("✗ Reservation not found!");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid reservation ID!");
        }
    }
    
    // View available rooms
    private static void viewAvailableRooms() {
        System.out.println("\n=== AVAILABLE ROOMS ===");
        List<Room> availableRooms = getAvailableRooms();
        
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available.");
        } else {
            for (Room room : availableRooms) {
                System.out.println(room);
            }
        }
    }
    
    // Guest menu - for guest operations
    private static void guestMenu() {
        System.out.print("Enter your guest ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            
            Guest guest = findGuest(id);
            if (guest == null) {
                System.out.print("Guest not found. Enter your name: ");
                String name = scanner.nextLine();
                guest = new Guest(id, name);
                users.add(guest);
            }
            
            while (true) {
                System.out.println("\n=== GUEST MENU ===");
                System.out.println("1. View Reservation History");
                System.out.println("2. View Reservation Details");
                System.out.println("3. Rate Reservation");
                System.out.println("4. Back to Main");
                System.out.print("Select option: ");
                
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1: guest.viewReservationHistory(); break;
                    case 2: 
                        System.out.print("Enter reservation ID: ");
                        int resId = Integer.parseInt(scanner.nextLine());
                        guest.viewReservationDetails(resId);
                        break;
                    case 3:
                        System.out.print("Enter reservation ID: ");
                        int ratingResId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter stars (1-5): ");
                        int stars = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter comment: ");
                        String comment = scanner.nextLine();
                        guest.rateReservation(ratingResId, stars, comment);
                        break;
                    case 4: return;  // Back to main menu
                    default: System.out.println("✗ Invalid choice!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Please enter a valid ID!");
        }
    }
    
    // Find guest by ID
    private static Guest findGuest(int id) {
        for (User user : users) {
            if (user instanceof Guest && user.getId() == id) {
                return (Guest) user;
            }
        }
        return null;
    }
    
    // Find reservation by ID
    private static Reservation findReservation(int id) {
        for (Reservation reservation : reservations) {
            if (reservation.getId() == id) {
                return reservation;
            }
        }
        return null;
    }
}