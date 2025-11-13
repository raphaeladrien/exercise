# 🧩 BookingService Concurrency Challenge

## 🧠 Goal

The goal of this challenge is to **implement a thread-safe booking system** that ensures **no overlapping bookings** for the same property — even under high concurrency.

Your implementation must pass the provided stress test:

```java
@RepeatedTest(value = 10000, failureThreshold = 9999)
@DisplayName("ensure that the system won't overlap a booking")
void ensureNoOverbookingTest()
```

This test runs **10,000 concurrent booking attempts** with overlapping date ranges and expects that only **one booking** will be successfully created for a property in that time range.

---

## 🧩 The Scenario

Imagine a vacation rental platform where multiple guests may try to book the **same property** for the **same dates** at the same time.

For example:

- **Guest A** tries to book property `#101` from `2025-01-10` to `2025-01-15`.
- **Guest B** tries to book property `#101` for the exact same dates.

Even if both requests reach the backend at the same time, the system must **guarantee atomicity** and ensure that **only one booking** is created.  
No duplicates, no overlapping bookings.

---

## 🧪 The Test Explained

The test does the following:

1. **Spawns two concurrent threads** using `ExecutorService`.
2. Both threads wait on a latch to **start simultaneously**.
3. Each thread calls `BookingService.create(...)` for the same property and date range.
4. The test then verifies:
    - Only **one booking** exists in the repository.
    - The `create()` method was called twice (once per guest).
    - No concurrent overlap occurred.

This test is repeated **10,000 times** to ensure **consistency and thread safety**.

---

## ⚙️ Requirements

You can change:
- The **database layer** (e.g., use an in-memory database, JPA, etc.)
- The **transactional logic**
- The **locking mechanism**
- Add **local caching** or **synchronization utilities**

You **cannot**:
- Depend on **external services** (e.g., Redis, RabbitMQ, etc.)
- Introduce distributed systems or cloud-based locks.

Enjoy!!!!