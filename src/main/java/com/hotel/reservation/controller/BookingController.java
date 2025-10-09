package com.hotel.reservation.controller;

import com.hotel.reservation.entity.Booking;
import com.hotel.reservation.entity.UserAccount;
import com.hotel.reservation.repository.UserAccountRepository;
import com.hotel.reservation.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/reservations")
public class BookingController {

    private final BookingService bookingService;
    private final UserAccountRepository userRepo;

    public BookingController(BookingService bookingService, UserAccountRepository userRepo) {
        this.bookingService = bookingService;
        this.userRepo = userRepo;
    }

    @GetMapping
    public String listUserReservations(Authentication auth, Model model) {
        try {
            if (auth == null) {
                return "redirect:/login";
            }
            
            String username = auth.getName();
            System.out.println("Loading reservations for user: " + username);
            
            UserAccount user = userRepo.findByUsername(username)
                .or(() -> userRepo.findByEmail(username))
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            model.addAttribute("reservations", bookingService.getBookingsByUser(user));
            return "reservations";
        } catch (Exception e) {
            System.err.println("Error loading reservations: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error loading reservations: " + e.getMessage());
            model.addAttribute("reservations", java.util.Collections.emptyList());
            return "reservations";
        }
    }

    @GetMapping("/new")
    public String showNewReservationForm(Authentication auth, Model model) {
        if (auth == null) {
            return "redirect:/login";
        }
        model.addAttribute("booking", new Booking());
        model.addAttribute("isEdit", false);
        return "new-reservation";
    }

    @PostMapping("/new")
    public String createReservation(
            @RequestParam("roomType") String roomType,
            @RequestParam("numRooms") Integer numRooms,
            @RequestParam("numPersons") Integer numPersons,
            @RequestParam(value = "numChildren", defaultValue = "0") Integer numChildren,
            @RequestParam(value = "openBuffet", defaultValue = "NO") String openBuffet,
            @RequestParam("checkInDate") String checkInDateStr,
            @RequestParam("checkOutDate") String checkOutDateStr,
            @RequestParam(value = "stayDays", defaultValue = "1") Integer stayDays,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            if (auth == null) {
                return "redirect:/login";
            }
            
            String username = auth.getName();
            System.out.println("Creating reservation for user: " + username);
            System.out.println("Room Type: " + roomType);
            System.out.println("Check-in: " + checkInDateStr);
            System.out.println("Check-out: " + checkOutDateStr);
            
            UserAccount user = userRepo.findByUsername(username)
                .or(() -> userRepo.findByEmail(username))
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Create new booking
            Booking booking = new Booking();
            booking.setUser(user);
            booking.setRoomType(roomType);
            booking.setNumRooms(numRooms);
            booking.setNumPersons(numPersons);
            booking.setNumChildren(numChildren);
            booking.setOpenBuffet(openBuffet);

            // Parse and set check-in date
            LocalDate checkInDate = LocalDate.parse(checkInDateStr);
            booking.setCheckInDate(checkInDate.atStartOfDay());

            // Calculate stay days if not provided or invalid
            if (stayDays == null || stayDays <= 0) {
                LocalDate checkOutDate = LocalDate.parse(checkOutDateStr);
                long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate);
                stayDays = (int) Math.max(1, daysBetween);
            }
            booking.setStayDays(stayDays);

            // Calculate price
            int totalPrice = calculatePrice(booking);
            booking.setTotalPrice(totalPrice);

            // Save booking
            Booking savedBooking = bookingService.saveBooking(booking);
            System.out.println("Reservation created successfully with ID: " + savedBooking.getId());
            
            redirectAttributes.addFlashAttribute("successMessage", "Reservation created successfully!");
            return "redirect:/reservations";

        } catch (DateTimeParseException e) {
            System.err.println("Date parsing error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Invalid date format. Please use the date picker.");
            return "redirect:/reservations/new";
        } catch (Exception e) {
            System.err.println("Error creating reservation: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error creating reservation: " + e.getMessage());
            return "redirect:/reservations/new";
        }
    }

    @GetMapping("/edit/{id}")
    public String editReservation(@PathVariable Integer id, Authentication auth, Model model) {
        try {
            if (auth == null) {
                System.out.println("No authentication found, redirecting to login");
                return "redirect:/login";
            }
            
            System.out.println("=== EDIT RESERVATION - START ===");
            System.out.println("Loading reservation for edit with ID: " + id);
            
            // Get the booking
            Booking booking = bookingService.getBookingById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
            
            System.out.println("Found booking:");
            System.out.println("  ID: " + booking.getId());
            System.out.println("  Room Type: " + booking.getRoomType());
            System.out.println("  Num Rooms: " + booking.getNumRooms());
            System.out.println("  Num Persons: " + booking.getNumPersons());
            System.out.println("  Num Children: " + booking.getNumChildren());
            System.out.println("  Open Buffet: " + booking.getOpenBuffet());
            System.out.println("  Stay Days: " + booking.getStayDays());
            System.out.println("  Check-in Date: " + booking.getCheckInDate());
            
            // Add booking object to model
            model.addAttribute("booking", booking);
            model.addAttribute("isEdit", true);
            
            // Format dates for the input fields
            if (booking.getCheckInDate() != null) {
                LocalDate checkInDate = booking.getCheckInDate().toLocalDate();
                String checkInDateStr = checkInDate.toString();
                model.addAttribute("checkInDateStr", checkInDateStr);
                
                // Calculate checkout date
                LocalDate checkOutDate = checkInDate.plusDays(booking.getStayDays());
                String checkOutDateStr = checkOutDate.toString();
                model.addAttribute("checkOutDateStr", checkOutDateStr);
                
                System.out.println("Check-in String: " + checkInDateStr);
                System.out.println("Check-out String: " + checkOutDateStr);
            }
            
            System.out.println("=== EDIT RESERVATION - Returning to template ===");
            return "new-reservation";
            
        } catch (Exception e) {
            System.err.println("=== ERROR in editReservation ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Reservation not found: " + e.getMessage());
            return "redirect:/reservations";
        }
    }

    @PostMapping("/update/{id}")
    public String updateReservation(
            @PathVariable Integer id,
            @RequestParam("roomType") String roomType,
            @RequestParam("numRooms") Integer numRooms,
            @RequestParam("numPersons") Integer numPersons,
            @RequestParam(value = "numChildren", defaultValue = "0") Integer numChildren,
            @RequestParam(value = "openBuffet", defaultValue = "NO") String openBuffet,
            @RequestParam("checkInDate") String checkInDateStr,
            @RequestParam("checkOutDate") String checkOutDateStr,
            @RequestParam(value = "stayDays", defaultValue = "1") Integer stayDays,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            if (auth == null) {
                System.out.println("No authentication found");
                return "redirect:/login";
            }
            
            System.out.println("=== UPDATE RESERVATION - START ===");
            System.out.println("Updating reservation with ID: " + id);
            System.out.println("Room Type: " + roomType);
            System.out.println("Num Rooms: " + numRooms);
            System.out.println("Num Persons: " + numPersons);
            System.out.println("Num Children: " + numChildren);
            System.out.println("Open Buffet: " + openBuffet);
            System.out.println("Check-in Date: " + checkInDateStr);
            System.out.println("Check-out Date: " + checkOutDateStr);
            System.out.println("Stay Days: " + stayDays);
            
            String username = auth.getName();
            UserAccount user = userRepo.findByUsername(username)
                .or(() -> userRepo.findByEmail(username))
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Get existing booking
            Booking booking = bookingService.getBookingById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
            
            System.out.println("Found existing booking with ID: " + booking.getId());
            
            // Update booking fields
            booking.setUser(user);
            booking.setRoomType(roomType);
            booking.setNumRooms(numRooms);
            booking.setNumPersons(numPersons);
            booking.setNumChildren(numChildren);
            booking.setOpenBuffet(openBuffet);

            // Parse and set check-in date
            LocalDate checkInDate = LocalDate.parse(checkInDateStr);
            booking.setCheckInDate(checkInDate.atStartOfDay());

            // Calculate stay days
            if (stayDays == null || stayDays <= 0) {
                LocalDate checkOutDate = LocalDate.parse(checkOutDateStr);
                long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate);
                stayDays = (int) Math.max(1, daysBetween);
            }
            booking.setStayDays(stayDays);

            // Calculate price
            int totalPrice = calculatePrice(booking);
            booking.setTotalPrice(totalPrice);

            System.out.println("Calculated price: " + totalPrice);

            // Save updated booking
            Booking updatedBooking = bookingService.saveBooking(booking);
            System.out.println("Reservation updated successfully with ID: " + updatedBooking.getId());
            System.out.println("=== UPDATE RESERVATION - SUCCESS ===");
            
            redirectAttributes.addFlashAttribute("successMessage", "Reservation updated successfully!");
            return "redirect:/reservations";

        } catch (DateTimeParseException e) {
            System.err.println("=== DATE PARSING ERROR ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Invalid date format. Please use the date picker.");
            return "redirect:/reservations/edit/" + id;
        } catch (Exception e) {
            System.err.println("=== ERROR in updateReservation ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error updating reservation: " + e.getMessage());
            return "redirect:/reservations/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteReservation(@PathVariable Integer id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            if (auth == null) {
                return "redirect:/login";
            }
            
            System.out.println("Deleting reservation with ID: " + id);
            bookingService.deleteBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Reservation deleted successfully!");
        } catch (Exception e) {
            System.err.println("Error deleting reservation: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error deleting reservation: " + e.getMessage());
        }
        return "redirect:/reservations";
    }

    private int calculatePrice(Booking booking) {
        // Base price per room per day
        int basePrice = 100;

        // Room type multiplier
        double roomMultiplier = 1.0;
        String roomTypeLower = booking.getRoomType().toLowerCase();
        
        if (roomTypeLower.contains("single")) {
            roomMultiplier = 1.0;
        } else if (roomTypeLower.contains("double")) {
            roomMultiplier = 1.5;
        } else if (roomTypeLower.contains("family")) {
            roomMultiplier = 2.0;
        } else if (roomTypeLower.contains("deluxe")) {
            roomMultiplier = 3.0;
        } else if (roomTypeLower.contains("presidential")) {
            roomMultiplier = 5.0;
        }

        // Buffet cost per person per day
        int buffetCost = "YES".equalsIgnoreCase(booking.getOpenBuffet()) ? 50 : 0;

        // Calculate total
        int roomCost = (int) (basePrice * roomMultiplier * booking.getNumRooms() * booking.getStayDays());
        int totalBuffetCost = buffetCost * booking.getNumPersons() * booking.getStayDays();

        System.out.println("Price calculation: roomCost=" + roomCost + ", buffetCost=" + totalBuffetCost);
        return roomCost + totalBuffetCost;
    }
}