/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package model;

/**
 * Represents a depot worker: the class responsible for processing
 * customers from the queue, calculating the collection fee for their
 * parcel, and releasing (marking as collected) that parcel.
 *
 * Fee formula (fixed and deterministic, for testability):
 *   fee = (weight * 0.5) + (volume * 0.1) + (daysInDepot * 0.2)
 *   if the parcel ID starts with 'X', a 10% discount is then applied
 *   the result is rounded to 2 decimal places
 */
public class Worker {

    private String name;

    /**
     * Creates a worker.
     *
     * @param name the worker's name (must not be null or blank)
     * @throws IllegalArgumentException if name is null or blank
     */
    public Worker(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Worker name must not be null or blank");
        }
        this.name = name;
    }

    /**
     * @return the worker's name
     */
    public String getName() {
        return name;
    }

    /**
     * Calculates the collection fee for the given parcel using the fixed
     * formula described in the class documentation above.
     */
    public double calculateFee(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel must not be null");
        }
        double fee = (parcel.getWeight() * 0.5)
                + (parcel.getVolume() * 0.1)
                + (parcel.getDaysInDepot() * 0.2);
        if (parcel.getId().startsWith("X")) {
            fee = fee * 0.9; // 10% discount for X parcels
        }
        return Math.round(fee * 100.0) / 100.0;
    }

    /**
     * Processes the customer at the front of the queue: looks up their
     * parcel, calculates the fee, marks the parcel as collected, logs the
     * event, and returns a ProcessingResult describing what happened.
     *
     * Returns a failure ProcessingResult (never null, never throws) if the
     * queue is empty, if the customer's parcel cannot be found, or if that
     * parcel has already been collected.
     */
    public ProcessingResult processNextCustomer(CustomerQueue queue, ParcelMap parcels) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue must not be null");
        }
        if (parcels == null) {
            throw new IllegalArgumentException("Parcel map must not be null");
        }

        Log log = Log.getInstance();

        if (queue.isEmpty()) {
            String message = "No customer in queue to process";
            log.logEvent(message);
            return ProcessingResult.failure(message);
        }

        // The customer leaves the queue whatever the outcome below.
        Customer customer = queue.dequeue();
        Parcel parcel = parcels.getParcel(customer.getParcelId());

        if (parcel == null) {
            String message = "Parcel " + customer.getParcelId() + " not found for customer "
                    + customer.getName();
            log.logEvent(message);
            return ProcessingResult.failure(message);
        }
        if (parcel.isCollected()) {
            String message = "Parcel " + parcel.getId() + " already collected (customer "
                    + customer.getName() + ")";
            log.logEvent(message);
            return ProcessingResult.failure(message);
        }

        double fee = calculateFee(parcel);
        parcel.setCollected(true);
        ProcessingResult result = ProcessingResult.success(customer, parcel, fee);
        log.logEvent(name + " processed: " + result.getMessage());
        return result;
    }
}