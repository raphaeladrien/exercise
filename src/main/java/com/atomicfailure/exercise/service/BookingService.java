package com.atomicfailure.exercise.service;

import com.atomicfailure.exercise.entity.BookingEntity;
import com.atomicfailure.exercise.entity.PropertyEntity;
import com.atomicfailure.exercise.repository.BookingRepository;
import com.atomicfailure.exercise.repository.PropertyRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
@AllArgsConstructor
public class BookingService {

    private PropertyRepository propertyRepository;
    private BookingRepository bookingRepository;

    @Transactional
    public BookingEntity create(
            String property, LocalDate startDate, LocalDate endDate, String guest, int numberGuest
    ) {

        List<BookingEntity> bookings = bookingRepository.findByProperty(property);

        boolean overlapped = bookings.stream().anyMatch(booking ->
                booking.getStatus().equals(BookingEntity.BookingStatus.CONFIRMED));

        if(overlapped) {
            return null;
        }

        final PropertyEntity propertyEntity = propertyRepository.findByExternalId(property)
                .orElseThrow(() -> new RuntimeException("Property not found by ID provided"));

        propertyEntity.setStatus(PropertyEntity.PropertyEntityStatus.BOOKED);
        propertyRepository.save(propertyEntity);

        final BookingEntity booking = new BookingEntity(
                generateExternalId(),
                propertyEntity,
                guest,
                numberGuest,
                BookingEntity.BookingStatus.CONFIRMED,
                startDate,
                endDate
        );

        return bookingRepository.save(booking);
    }

    private String generateExternalId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        return new Random().ints(8, 0, chars.length()).mapToObj(i -> "" + chars.charAt(i)).reduce("", String::concat);
    }
}
