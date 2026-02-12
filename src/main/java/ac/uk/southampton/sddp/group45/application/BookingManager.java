//package ac.uk.southampton.sddp.group45.application;
//
//import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//
//// BookingManager - Singleton pattern to manage all bookings (User Story #1 & #5)
//public class BookingManager {
//
//    // Singleton Pattern
//    private static BookingManager instance;
//
//    // Get the unique instance (thread-safe)
//    public static BookingManager getInstance() {
//        if (instance == null) {
//            synchronized (BookingManager.class) {
//                if (instance == null) {
//                    instance = new BookingManager();
//                }
//            }
//        }
//        return instance;
//    }
//
//    // Data Storage
//    private List<TimeSlot> slots;
//
//    // Private constructor - Prevents external instantiation, pre-loads test data
//    private BookingManager() {
//        slots = new ArrayList<>();
//        loadTestData();
//    }
//
//    // Pre-load test data for demonstration
//    private void loadTestData() {
//        LocalDateTime now = LocalDateTime.now();
//
//        // Tomorrow 10:00 AM - 11:00 AM
//        LocalDateTime slot1 = now.plusDays(1).withHour(10).withMinute(0).withSecond(0);
//        slots.add(new TimeSlot(slot1, slot1.plusHours(1), "Dr. Smith"));
//
//        // Tomorrow 2:00 PM - 3:00 PM
//        LocalDateTime slot2 = now.plusDays(1).withHour(14).withMinute(0).withSecond(0);
//        slots.add(new TimeSlot(slot2, slot2.plusHours(1), "Dr. Johnson"));
//
//        // Day after tomorrow 9:00 AM - 10:00 AM
//        LocalDateTime slot3 = now.plusDays(2).withHour(9).withMinute(0).withSecond(0);
//        slots.add(new TimeSlot(slot3, slot3.plusHours(1), "Dr. Lee"));
//    }
//
//    // Clinician adds availability, returns true if successful
//    public synchronized boolean addSlot(LocalDateTime start, LocalDateTime end, String doctorName) {
//        // Check for null inputs
//        if (start == null || end == null || doctorName == null) {
//            return false;
//        }
//
//        // Slot must be at least 1 hour in the future
//        LocalDateTime minimumTime = LocalDateTime.now().plusHours(1);
//        if (start.isBefore(minimumTime)) {
//            return false;
//        }
//
//        // End time must be after start time
//        if (!end.isAfter(start)) {
//            return false;
//        }
//
//        // Check maximum duration (4 hours)
//        long durationHours = java.time.Duration.between(start, end).toHours();
//        if (durationHours > 4) {
//            return false;
//        }
//
//        TimeSlot newSlot = new TimeSlot(start, end, doctorName);
//
//        // Look for conflicts with existing slots for the same doctor
//        for (TimeSlot existing : slots) {
//            boolean sameDoctor = existing.getDoctorName().equals(doctorName);
//            boolean hasConflict = existing.conflictsWith(newSlot);
//
//            if (sameDoctor && hasConflict) {
//                return false;  // Found a conflict
//            }
//        }
//
//        // No conflicts found, add the slot
//        slots.add(newSlot);
//        return true;
//    }
//
//    // Clinician removes a slot (only if not booked)
//    public synchronized boolean removeSlot(int slotId) {
//        TimeSlot slot = findById(slotId);
//        if (slot != null && !slot.isBooked()) {
//            slots.remove(slot);
//            return true;
//        }
//        return false;
//    }
//
//    // Get all slots for a specific clinician
//    public synchronized List<TimeSlot> getDoctorSlots(String doctorName) {
//        List<TimeSlot> result = new ArrayList<>();
//        for (TimeSlot slot : slots) {
//            if (slot.getDoctorName().equals(doctorName)) {
//                result.add(slot);
//            }
//        }
//        return result;
//    }
//
//
//    // User Functions (User Story #1)
//
//    // Get all available slots (future, unbooked)
//    public synchronized List<Appointment> getAvailableSlots() {
//        List<TimeSlot> available = new ArrayList<>();
//        LocalDateTime now = LocalDateTime.now();
//
//        for (TimeSlot slot : slots) {
//            if (slot.isAvailable() && slot.getStartTime().isAfter(now)) {
//                available.add(slot);
//            }
//        }
//        return available;
//    }
//
//    // Filter available slots by date
//    public synchronized List<TimeSlot> getAvailableByDate(LocalDateTime date) {
//        List<TimeSlot> result = new ArrayList<>();
//        String targetDate = date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//
//        for (Appointment slot : getAvailableSlots()) {
//            if (slot.formatDate().equals(targetDate)) {
//                result.add(slot);
//            }
//        }
//        return result;
//    }
//
//    // Filter available slots by clinician
//    public synchronized List<TimeSlot> getAvailableByDoctor(String doctorName) {
//        List<TimeSlot> result = new ArrayList<>();
//
//        for (TimeSlot slot : getAvailableSlots()) {
//            if (slot.getDoctorName().equals(doctorName)) {
//                result.add(slot);
//            }
//        }
//        return result;
//    }
//
//    // User books a slot, returns true if successful
//    public synchronized boolean bookSlot(int slotId, String patientName, String type) {
//        TimeSlot slot = findById(slotId);
//        if (slot != null && slot.isAvailable()) {
//            return slot.book(patientName, type);
//        }
//        return false;
//    }
//
//    // User cancels a booking
//    public synchronized boolean cancelBooking(int slotId) {
//        TimeSlot slot = findById(slotId);
//        if (slot != null && slot.isBooked()) {
//            slot.cancel();
//            return true;
//        }
//        return false;
//    }
//
//    // Get all bookings for a patient
//    public synchronized List<TimeSlot> getPatientBookings(String patientName) {
//        List<TimeSlot> bookings = new ArrayList<>();
//        for (TimeSlot slot : slots) {
//            if (slot.isBooked() && slot.getPatientName().equals(patientName)) {
//                bookings.add(slot);
//            }
//        }
//        return bookings;
//    }
//
//    // Helper Methods
//
//    // Find slot by ID
//    private TimeSlot findById(int id) {
//        for (TimeSlot slot : slots) {
//            if (slot.getId() == id) {
//                return slot;
//            }
//        }
//        return null;
//    }
//
//    // Get all slots (for admin view)
//    public synchronized List<TimeSlot> getAllSlots() {
//        return new ArrayList<>(slots);
//    }
//
//    // Clear all data (for testing)
//    public synchronized void clearAll() {
//        slots.clear();
//    }
//
//    // Statistics methods
//    public synchronized int getTotalCount() {
//        return slots.size();
//    }
//
//    public synchronized int getAvailableCount() {
//        int count = 0;
//        for (TimeSlot slot : slots) {
//            if (slot.isAvailable()) count++;
//        }
//        return count;
//    }
//
//    public synchronized int getBookedCount() {
//        int count = 0;
//        for (TimeSlot slot : slots) {
//            if (slot.isBooked()) count++;
//        }
//        return count;
//    }
//}