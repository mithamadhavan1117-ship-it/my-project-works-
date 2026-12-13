package com.beautyzone.repository;

import com.beautyzone.entity.AppointmentSlot;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, Long> {

    List<AppointmentSlot> findBySlotDateAndAvailableTrueAndBookedFalseOrderByStartTimeAsc(LocalDate date);

    List<AppointmentSlot> findBySlotDateOrderByStartTimeAsc(LocalDate date);

    List<AppointmentSlot> findBySlotDateGreaterThanEqualOrderBySlotDateAscStartTimeAsc(LocalDate date);

    Optional<AppointmentSlot> findBySlotDateAndStartTime(LocalDate date, LocalTime startTime);

    @Query("select s from AppointmentSlot s where s.slotDate >= :from and s.available = true and s.booked = false "
            + "order by s.slotDate, s.startTime")
    List<AppointmentSlot> findOpenFrom(@Param("from") LocalDate from);

    /** Row-level write lock: serialises concurrent attempts to book the same slot. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AppointmentSlot s where s.id = :id")
    Optional<AppointmentSlot> findByIdForUpdate(@Param("id") Long id);
}
