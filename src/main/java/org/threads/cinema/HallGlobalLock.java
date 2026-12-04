package org.threads.cinema;

/**
 * Hall implementation that synchronizes every booking with a global lock.
 */
class HallGlobalLock extends Hall {
    private final Object hallLock = new Object();

    @Override
    public boolean tryBook(int seatNumber, String customer) {
        if (seatNumber < 0 || seatNumber >= seats.length) {
            return false;
        }
        synchronized (hallLock) {
            return checkAndBook(seats[seatNumber], customer);
        }
    }

    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) {
            return false;
        }
        synchronized (hallLock) {
            // Stage 1 (all-or-nothing): check that every seat in the group is vacant
            for (int seatNumber : seatsToBook) {
                CinemaBooking.sleepMs(1);
                if (!seats[seatNumber].isFree()) {
                    return false;
                }
            }
            // Stage 2: all places are available — we make the payment and register the owner
            for (int seatNumber : seatsToBook) {
                CinemaBooking.sleepMs(5);
                seats[seatNumber].book(customer);
            }
            return true;
        }
    }
}