package org.threads.cinema;

import java.util.Arrays;

/**
 * Hall implementation that protects each seat with its own lock.
 * Group requests (all or nothing). Lock order acquisition, to avoid deadlocks,
 * is controlled by {@code orderedGroups} flag.
 */
class HallPerSeatLock extends Hall {
    private final boolean orderedGroups;
    private final Object[] seatLocks;

    /**
     * Creates a hall that acquires group locks seat-number ordering.
     */
    HallPerSeatLock() {
        this(false);
    }

    /**
     * Creates a per-seat-lock hall with the requested lock-order strategy.
     *
     * @param orderedGroups {@code true} to sort seats before acquiring locks
     */
    HallPerSeatLock(boolean orderedGroups) {
        this.orderedGroups = orderedGroups;
        this.seatLocks = new Object[seats.length];
        for (int i = 0; i < seats.length; i++) {
            seatLocks[i] = new Object();
        }
    }

    /**
     * Books a single seat.
     *
     * @param seatNumber seat to book
     * @param customer customer name
     * @return true if seat is booked
     */
    @Override
    public boolean tryBook(int seatNumber, String customer) {
        if (seatNumber < 0 || seatNumber >= seats.length) {
            return false;
        }
        synchronized (seatLocks[seatNumber]) {
            return checkAndBook(seats[seatNumber], customer);
        }
    }

    /**
     * Books a group of seats (all or nothing).
     * This method is used by a {@link CustomerGroupBooking} thread
     * that picks group different random seats per attempt.
     *
     * @param seatsToBook seat numbers to book
     * @param customer customer name
     * @return true if seats group is booked
     */
    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) {
            return false;
        }
        int[] order = Arrays.copyOf(seatsToBook, seatsToBook.length);
        if (orderedGroups) {
            Arrays.sort(order);
        }
        return acquireLocksAndBook(order, 0, customer);
    }

    /**
     * Recursively locks the slots in the array {@code order[index..end]},
     * then checks whether all slots are available (all-or-nothing) and reserves them.
     */
    private boolean acquireLocksAndBook(int[] order, int index, String customer) {
        if (index == order.length) {
            // All group locks have been acquired: checking whether each slot is free
            for (int seatNumber : order) {
                CinemaBooking.sleepMs(1);
                if (!seats[seatNumber].isFree()) {
                    return false;
                }
            }
            for (int seatNumber : order) {
                CinemaBooking.sleepMs(5);
                seats[seatNumber].book(customer);
            }
            return true;
        }

        int seatNumber = order[index];
        synchronized (seatLocks[seatNumber]) {
            return acquireLocksAndBook(order, index + 1, customer);
        }
    }
}