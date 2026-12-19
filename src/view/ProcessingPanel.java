/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package view;

import model.ProcessingResult;

import javax.swing.*;
import java.awt.*;

/** Displays details of the parcel most recently processed by the worker. */
public class ProcessingPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextArea detailsArea = new JTextArea(6, 24);

    /**
     * Creates the panel that shows the outcome of the most recent
     * processing of a customer.
     */
    public ProcessingPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Most recent processing result"));
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        setPreferredSize(new Dimension(300, 360));
        showResult(null);
    }

    /**
     * Shows the given result: for a successful result, the customer's name,
     * the parcel ID and the fee; for a failed result, the failure message.
     * A null result clears the display.
     *
     * @param result the result to show (may be null)
     */
    public void showResult(ProcessingResult result) {
        if (result == null) {
            detailsArea.setText("No customer processed yet.");
        } else if (result.isSuccess()) {
            // \u00A3 is the pound sign (escaped so the file compiles under any encoding)
            detailsArea.setText("Customer: " + result.getCustomer().getName() + "\n"
                    + "Parcel:   " + result.getParcel().getId() + "\n"
                    + "Fee:      \u00A3" + String.format(java.util.Locale.UK, "%.2f", result.getFee()));
        } else {
            detailsArea.setText("Could not process customer:\n" + result.getMessage());
        }
        detailsArea.setCaretPosition(0);
    }
}