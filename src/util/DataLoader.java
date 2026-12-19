/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package util;

import model.InvalidParcelDataException;
import model.Customer;
import model.Parcel;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads Parcel and Customer data from plain-text, comma-separated files.
 *
 * Expected parcel file format, one parcel per line:
 *   id,weight,length,width,height,daysInDepot
 *   e.g. C101,10,2,5,2,2
 *
 * Expected customer file format, one customer per line:
 *   sequenceNumber,name,parcelId
 *   e.g. 1,John Brown,C101
 *
 * Blank lines and lines starting with '#' are ignored in both files.
 */
public final class DataLoader {

    private DataLoader() {
        // utility class: no instances
    }

    /**
     * Reads parcels from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the parcel data file
     * @return the parcels, in file order
     * @throws IOException                if the file cannot be read
     * @throws InvalidParcelDataException if a line does not have exactly six
     *                                    fields, or holds invalid parcel data
     */
    public static List<Parcel> loadParcels(String filePath) throws IOException, InvalidParcelDataException {
        List<Parcel> parcels = new ArrayList<>();
        try (BufferedReader reader = openReader(filePath)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) {
                    line = stripBom(line);
                }
                line = line.trim();
                if (isIgnorable(line)) {
                    continue;
                }
                String[] fields = splitFields(line);
                if (fields.length != 6) {
                    throw new InvalidParcelDataException("Line " + lineNumber
                            + ": expected 6 fields but found " + fields.length);
                }
                try {
                    parcels.add(new Parcel(fields[0],
                            Double.parseDouble(fields[1]),
                            Double.parseDouble(fields[2]),
                            Double.parseDouble(fields[3]),
                            Double.parseDouble(fields[4]),
                            Integer.parseInt(fields[5])));
                } catch (NumberFormatException e) {
                    throw new InvalidParcelDataException("Line " + lineNumber
                            + ": a numeric field is not a valid number");
                }
            }
        }
        return parcels;
    }

    /**
     * Reads customers from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the customer data file
     * @return the customers, in file order
     * @throws IOException if the file cannot be read or a line does not have
     *                     three fields
     */
    public static List<Customer> loadCustomers(String filePath) throws IOException {
        List<Customer> customers = new ArrayList<>();
        try (BufferedReader reader = openReader(filePath)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) {
                    line = stripBom(line);
                }
                line = line.trim();
                if (isIgnorable(line)) {
                    continue;
                }
                String[] fields = splitFields(line);
                if (fields.length != 3) {
                    throw new IOException("Line " + lineNumber
                            + ": expected 3 fields but found " + fields.length);
                }
                try {
                    customers.add(new Customer(Integer.parseInt(fields[0]), fields[1], fields[2]));
                } catch (IllegalArgumentException e) {
                    // Covers NumberFormatException (a subclass) and invalid Customer data.
                    throw new IOException("Line " + lineNumber + ": invalid customer data ("
                            + e.getMessage() + ")");
                }
            }
        }
        return customers;
    }

    /** Opens a UTF-8 reader; throws IOException (e.g. FileNotFoundException) if unreadable. */
    private static BufferedReader openReader(String filePath) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8));
    }

    /** Removes a leading byte-order mark, which some editors add to UTF-8 files. */
    private static String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }

    /** True for blank lines and comment lines (those starting with '#'). */
    private static boolean isIgnorable(String trimmedLine) {
        return trimmedLine.isEmpty() || trimmedLine.startsWith("#");
    }

    /** Splits on commas, keeping empty fields, and trims each field. */
    private static String[] splitFields(String line) {
        String[] fields = line.split(",", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }
}