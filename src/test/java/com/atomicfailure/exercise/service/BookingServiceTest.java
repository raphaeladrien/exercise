package com.atomicfailure.exercise.service;

import com.atomicfailure.exercise.entity.BookingEntity;
import com.atomicfailure.exercise.entity.PropertyEntity;
import com.atomicfailure.exercise.repository.BookingRepository;
import com.atomicfailure.exercise.repository.PropertyRepository;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.*;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
public class BookingServiceTest {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingService bookingService;

    private final String propertyId = "PROP-0001";
    private final String guest = "a-guest";
    private final String guest2 = "a-guest-2";
    private final int numberGuest = 2;
    private final LocalDate startDate = LocalDate.now();
    private final LocalDate endDate = LocalDate.now().plusDays(1);

    @BeforeEach
    void setup() {
        propertyRepository.save(new PropertyEntity(propertyId, "Beach House", "Beach baby!"));
    }

    @Test
    @DisplayName("ensure booking is persisted in DB")
    void ensureBookingPersistedDB() {
        final BookingEntity result = bookingService.create(propertyId, startDate, endDate, guest, numberGuest);
        Assertions.assertEquals(1, bookingRepository.findByProperty(propertyId).size());
    }

    @RepeatedTest(value = 10000, failureThreshold = 9999)
    @DisplayName("ensure that the system won't overlap a booking")
    void ensureNoOverbookingTest() throws InterruptedException, ExecutionException {
        final BookingService spyCreateBooking = Mockito.spy(new BookingService(propertyRepository, bookingRepository));

        final ExecutorService executor = Executors.newFixedThreadPool(2);
        final CountDownLatch latch = new CountDownLatch(1);

        Callable<BookingEntity> task1 = () -> {
            latch.await();
            return spyCreateBooking.create(propertyId, startDate, endDate, guest, numberGuest);
        };

        Callable<BookingEntity> task2 = () -> {
            latch.await();
            return spyCreateBooking.create(propertyId, startDate, endDate, guest2, numberGuest);
        };

        final Future<BookingEntity> result1 = executor.submit(task1);
        final Future<BookingEntity> result2 = executor.submit(task2);

        latch.countDown();

        BookingEntity booking1 = null;
        BookingEntity booking2 = null;
        Exception exception = null;

        try {
            booking1 = result1.get();
        } catch (ExecutionException e) {
            e.getCause();
        }

        try {
            booking2 = result2.get();
        } catch (ExecutionException e) {
            e.getCause();
        }

        executor.shutdown();

        Assertions.assertEquals(1, bookingRepository.findByProperty(propertyId).size());

        verify(spyCreateBooking, times(1)).create(propertyId, startDate, endDate, guest, numberGuest);
        verify(spyCreateBooking, times(1)).create(propertyId, startDate, endDate, guest2, numberGuest);
    }

    private String generateExternalId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        return new Random().ints(8, 0, chars.length()).mapToObj(i -> "" + chars.charAt(i)).reduce("", String::concat);
    }
}
