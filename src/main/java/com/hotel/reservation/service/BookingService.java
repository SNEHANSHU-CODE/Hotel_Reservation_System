package com.hotel.reservation.service;

import com.hotel.reservation.entity.Booking;
import com.hotel.reservation.entity.UserAccount;
import com.hotel.reservation.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    private final BookingRepository bookingRepo;

    public BookingService(BookingRepository bookingRepo) {
        this.bookingRepo = bookingRepo;
    }

    public Booking saveBooking(Booking booking) {
        return bookingRepo.save(booking);
    }

    public List<Booking> getBookingsByUser(UserAccount user) {
        return bookingRepo.findByUser(user);
    }

    public Optional<Booking> getBookingById(Integer id) {
        return bookingRepo.findById(id);
    }

    public void deleteBooking(Integer id) {
        bookingRepo.deleteById(id);
    }
}
