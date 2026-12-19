/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package util;

import model.Parcel;
import model.ParcelMap;
import model.Worker;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Writes the end-of-day report: collected parcels (and their fees, if
 * known), uncollected parcels, and summary counts/totals.
 *
 * Since the ParcelMap only tracks whether a parcel is collected (not the
 * fee it was collected for), the report recomputes each collected
 * parcel's fee afresh using {@link Worker#calculateFee}, via a
 * short-lived Worker instance, so the report and the live processing use
 * exactly the same, single formula.
 */
public final class ReportWriter {

    /** The pound sign, as an escape so the source compiles under any encoding. */
    private static final String POUND = "\u00A3";

    private ReportWriter() {
        // utility class: no instances
    }

    /**
     * Writes the end-of-day report to the given file, using UTF-8 encoding.
     * The report contains, in this order:
     *   - a heading line "=== END OF DAY REPORT ===";
     *   - a "COLLECTED PARCELS:" section listing each collected parcel's ID and
     *     fee (recalculated with Worker.calculateFee), or "(none)";
     *   - an "UNCOLLECTED PARCELS:" section listing each uncollected parcel's
     *     ID, weight, dimensions and days in depot, or "(none)";
     *   - a "SUMMARY:" section with the lines "Total parcels: [n]",
     *     "Collected: [n]", "Uncollected: [n]" and
     *     "Total fees collected: £[total]" (total rounded to 2 decimal places).
     *
     * @param filePath  path of the report file to write
     * @param parcelMap the parcels to report on
     * @throws IOException if the file cannot be written
     */
    public static void writeReport(String filePath, ParcelMap parcelMap) throws IOException {
        // A short-lived Worker so the report uses the one and only fee formula.
        Worker feeCalculator = new Worker("ReportWriter");
        List<Parcel> all = parcelMap.getAllParcels();
        List<Parcel> uncollected = parcelMap.getUncollectedParcels();

        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), StandardCharsets.UTF_8))) {

            out.println("=== END OF DAY REPORT ===");
            out.println();

            out.println("COLLECTED PARCELS:");
            double totalFees = 0.0;
            int collectedCount = 0;
            for (Parcel p : all) {
                if (p.isCollected()) {
                    double fee = feeCalculator.calculateFee(p);
                    totalFees += fee;
                    collectedCount++;
                    out.println("  " + p.getId() + " - fee " + POUND + formatMoney(fee));
                }
            }
            if (collectedCount == 0) {
                out.println("  (none)");
            }
            out.println();

            out.println("UNCOLLECTED PARCELS:");
            for (Parcel p : uncollected) {
                out.println("  " + p.getId()
                        + " - weight " + p.getWeight()
                        + ", dimensions " + p.getLength() + " x " + p.getWidth() + " x " + p.getHeight()
                        + ", days in depot " + p.getDaysInDepot());
            }
            if (uncollected.isEmpty()) {
                out.println("  (none)");
            }
            out.println();

            out.println("SUMMARY:");
            out.println("Total parcels: " + all.size());
            out.println("Collected: " + collectedCount);
            out.println("Uncollected: " + uncollected.size());
            double roundedTotal = Math.round(totalFees * 100.0) / 100.0;
            out.println("Total fees collected: " + POUND + formatMoney(roundedTotal));

            out.flush();
            if (out.checkError()) {
                throw new IOException("Failed to write report file: " + filePath);
            }
        }
    }

    /** Formats an amount of money with exactly two decimal places. */
    private static String formatMoney(double amount) {
        return String.format(Locale.UK, "%.2f", amount);
    }
}