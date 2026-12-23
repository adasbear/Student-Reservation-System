package ui;

import model.Computer;
import model.ComputerStatus;

import javax.swing.table.AbstractTableModel;
import java.awt.Color;
import java.util.ArrayList;

// Table model that shows a list of computers in a JTable.
// It only formats Computer objects for display. All data changes go through LabService.
public class ComputerTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Name", "Room", "Status", "Installed Software"};
    private ArrayList<Computer> computers = new ArrayList<>();

    // Replace the rows shown in the table
    public void setComputers(ArrayList<Computer> list) {
        computers = list;
        fireTableDataChanged();
    }

    // Get the Computer object for a table row (used when reserving or reporting)
    public Computer getComputerAt(int row) {
        if (row < 0 || row >= computers.size()) {
            return null;
        }
        return computers.get(row);
    }

    // Color for the Status column, taken from the shared SIT theme:
    // Available = teal, Reserved = orange, Occupied = aqua, Maintenance/Failed = grey
    public Color getStatusColor(int row) {
        if (row < 0 || row >= computers.size()) {
            return UiTheme.SUB;
        }
        ComputerStatus status = computers.get(row).getStatus();
        if (status == ComputerStatus.AVAILABLE) {
            return UiTheme.PRIMARY;
        } else if (status == ComputerStatus.RESERVED) {
            return UiTheme.ACCENT;
        } else if (status == ComputerStatus.OCCUPIED) {
            return new Color(0x2F8F96); // darker aqua so it is easy to read on white
        } else {
            return UiTheme.GREY; // UNDER_MAINTENANCE, FAILED
        }
    }

    @Override
    public int getRowCount() {
        return computers.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Computer pc = computers.get(row);
        if (column == 0) {
            return pc.getComputerId();
        } else if (column == 1) {
            return pc.getName();
        } else if (column == 2) {
            return pc.getRoom();
        } else if (column == 3) {
            return pc.getStatus();
        } else {
            return String.join(", ", pc.getInstalledSoftware());
        }
    }
}
