package com.beautyzone.repository;

import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.BookingStatus;
import com.beautyzone.entity.ServiceItem;
import com.beautyzone.entity.User;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerOrderByCreatedAtDesc(User customer);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);

    List<Booking> findTop6ByOrderByCreatedAtDesc();

    long countByStatus(BookingStatus status);

    long countByCustomer(User customer);

    boolean existsByCustomer(User customer);

    boolean existsByService(ServiceItem service);

    boolean existsBySlot(AppointmentSlot slot);

    @Query("select b from Booking b where b.slot.slotDate between :from and :to "
            + "order by b.slot.slotDate, b.slot.startTime")
    List<Booking> findBySlotDateBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
