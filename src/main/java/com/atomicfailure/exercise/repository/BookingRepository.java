package com.atomicfailure.exercise.repository;

import com.atomicfailure.exercise.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
    @Query("SELECT b FROM BookingEntity b LEFT JOIN FETCH b.property p where p.externalId = :externalId")
    List<BookingEntity> findByProperty(String externalId);
}
