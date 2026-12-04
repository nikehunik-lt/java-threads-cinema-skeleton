package org.threads.cinema;

/**
 * Hall implementation without synchronization.
 * It demonstrates races in concurrent seat booking.
 */
class HallUnsafe extends Hall {
    @Override
    public boolean tryBook(int seatNumber, String customer) {
        if (seatNumber < 0 || seatNumber >= seats.length) {
            return false;
        }
        return checkAndBook(seats[seatNumber], customer);
    }

    @Override
    public boolean tryBook(int[] seatsToBook, String customer) {
        if (!validSeatGroup(seatsToBook)) {
            return false;
        }
        // Check all places before booking (without locking: a race condition is possible between the check and the write)
        for (int seatNumber : seatsToBook) {
            CinemaBooking.sleepMs(1);
            if (!seats[seatNumber].isFree()) {
                return false;
            }
        }
        for (int seatNumber : seatsToBook) {
            CinemaBooking.sleepMs(5);
            seats[seatNumber].book(customer);
        }
        return true;
    }
}