package ac.uk.southampton.sddp.group45.application;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingManager {
    private static BookingManager instance;
    private List<TimeSlot> slots;

    public static synchronized BookingManager getInstance() {
        if (instance == null) instance = new BookingManager();
        return instance;
    }

    private BookingManager() {
        slots = new ArrayList<>();
        loadTestData();
    }

    private void loadTestData() {
        LocalDateTime now = LocalDateTime.now();
        slots.add(new TimeSlot(now.plusDays(1).withHour(10).withMinute(0), now.plusDays(1).withHour(11).withMinute(0), "Dr. Smith"));
        slots.add(new TimeSlot(now.plusDays(1).withHour(14).withMinute(0), now.plusDays(1).withHour(15).withMinute(0), "Dr. Johnson"));
        slots.add(new TimeSlot(now.plusDays(2).withHour(9).withMinute(0), now.plusDays(2).withHour(10).withMinute(0), "Dr. Lee"));
    }

    public synchronized boolean addSlot(LocalDateTime start, LocalDateTime end, String doctorName) {
        if (start == null || end == null || doctorName == null) return false;
        if (start.isBefore(LocalDateTime.now().plusHours(1))) return false;
        if (!end.isAfter(start)) return false;
        if (java.time.Duration.between(start, end).toHours() > 4) return false;

        TimeSlot newSlot = new TimeSlot(start, end, doctorName);
        for (TimeSlot existing : slots) {
            if (existing.getDoctorName().equals(doctorName) && existing.conflictsWith(newSlot)) return false;
        }
        slots.add(newSlot);
        return true;
    }

    public synchronized List<TimeSlot> getAvailableSlots() {
        List<TimeSlot> available = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (TimeSlot slot : slots) {
            if (slot.isAvailable() && slot.getStartTime().isAfter(now)) available.add(slot);
        }
        return available;
    }

    public synchronized boolean bookSlot(int slotId, String patientName, String type) {
        TimeSlot slot = findById(slotId);
        if (slot != null && slot.isAvailable()) return slot.book(patientName, type);
        return false;
    }

    public synchronized boolean cancelBooking(int slotId) {
        TimeSlot slot = findById(slotId);
        if (slot != null && slot.isBooked()) { slot.cancel(); return true; }
        return false;
    }

    public synchronized List<TimeSlot> getPatientBookings(String patientName) {
        List<TimeSlot> bookings = new ArrayList<>();
        for (TimeSlot slot : slots) {
            if (slot.isBooked() && slot.getPatientName().equals(patientName)) bookings.add(slot);
        }
        return bookings;
    }

    private TimeSlot findById(int id) {
        for (TimeSlot slot : slots) if (slot.getId() == id) return slot;
        return null;
    }

    public synchronized List<TimeSlot> getAllSlots() { return new ArrayList<>(slots); }
}