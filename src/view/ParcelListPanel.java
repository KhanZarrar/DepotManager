/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package view;

import model.Parcel;
import model.ParcelMap;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Displays the list of parcels still awaiting collection. */
public class ParcelListPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> parcelList = new JList<>(listModel);

    /**
     * Creates the panel that lists the parcels awaiting collection.
     */
    public ParcelListPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Parcels awaiting collection"));
        parcelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        parcelList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(parcelList), BorderLayout.CENTER);
        setPreferredSize(new Dimension(300, 360));
    }

    /**
     * Redisplays the uncollected parcels in the given ParcelMap, longest
     * waiting first (see ParcelMap.getUncollectedSortedByDaysInDepot).
     *
     * @param parcelMap the parcels to display
     */
    public void refresh(ParcelMap parcelMap) {
        listModel.clear();
        List<Parcel> waiting = parcelMap.getUncollectedSortedByDaysInDepot();
        for (Parcel parcel : waiting) {
            listModel.addElement(String.format("%-5s  %5.1f kg  %2d day(s)",
                    parcel.getId(), parcel.getWeight(), parcel.getDaysInDepot()));
        }
        setBorder(BorderFactory.createTitledBorder(
                "Parcels awaiting collection (" + waiting.size() + ")"));
    }
}