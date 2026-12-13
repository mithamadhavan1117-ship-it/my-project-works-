package com.beautyzone.repository;

import com.beautyzone.entity.Booking;
import com.beautyzone.entity.Payment;
import com.beautyzone.entity.PaymentStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByOrderByCreatedAtDesc();

    List<Payment> findByBookingOrderByCreatedAtDesc(Booking booking);

    List<Payment> findByBookingIn(Collection<Booking> bookings);

    List<Payment> findByStatus(PaymentStatus status);
}
