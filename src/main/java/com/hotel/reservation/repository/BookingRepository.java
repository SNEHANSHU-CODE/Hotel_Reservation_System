package com.hotel.reservation.repository;

import com.hotel.reservation.entity.Booking;
import com.hotel.reservation.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByUser(UserAccount user);
}
