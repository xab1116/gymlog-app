package com.gymlog.ui;

import javax.swing.table.DefaultTableModel;

/** A table model the user cannot type into. Column types let the sorter sort numbers as numbers. */
public class ReadOnlyTableModel extends DefaultTableModel {
    private final Class<?>[] types;

    public ReadOnlyTableModel(String[] columns, Class<?>[] types) {
        super(columns, 0);
        this.types = types;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return types[column];
    }
}
