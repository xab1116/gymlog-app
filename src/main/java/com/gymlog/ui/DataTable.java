package com.gymlog.ui;

import com.gymlog.util.TextFormat;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The JTable used on every screen. On top of a normal JTable it:
 * - shows a short message when there are no rows (empty state),
 * - shows kg numbers right-aligned with thousands separators,
 * - shows dates as "Today" / "Yesterday" / "N days ago" (only the display changes, so sorting still uses the real date),
 * - shows the full cell value as a tooltip, for text cut off with "...".
 */
public class DataTable extends JTable {
    private String emptyMessage = "";

    public DataTable(TableModel model) {
        super(model);
        setFillsViewportHeight(true);                        // the table fills the scroll pane, so the message has room
        setDefaultRenderer(BigDecimal.class, new KgRenderer());
        setDefaultRenderer(LocalDate.class, new DateRenderer());
    }

    /** The text shown in the middle of the table while it has no rows. */
    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() > 0 || emptyMessage.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.MUTED_TEXT);
        FontMetrics fm = g2.getFontMetrics();
        Rectangle visible = getVisibleRect();                // the part of the table you can see
        int x = visible.x + (visible.width - fm.stringWidth(emptyMessage)) / 2;
        int y = visible.y + visible.height / 2;
        g2.drawString(emptyMessage, x, y);
        g2.dispose();
    }

    /** Tooltip = the full value of the cell under the mouse, e.g. a long exercise name or the exact date. */
    @Override
    public String getToolTipText(MouseEvent e) {
        int row = rowAtPoint(e.getPoint());
        int column = columnAtPoint(e.getPoint());
        if (row < 0 || column < 0) {
            return null;
        }
        Object value = getValueAt(row, column);
        return value == null ? null : value.toString();
    }

    /** kg values: right-aligned, "1,000,000.00". */
    private static class KgRenderer extends DefaultTableCellRenderer {
        KgRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value == null ? "" : TextFormat.kg((BigDecimal) value));
        }
    }

    /** Dates: "Today", "Yesterday", "3 days ago", or yyyy-MM-dd. The cell still holds the LocalDate. */
    private static class DateRenderer extends DefaultTableCellRenderer {
        @Override
        protected void setValue(Object value) {
            setText(value == null ? "" : TextFormat.relativeDate((LocalDate) value, LocalDate.now()));
        }
    }
}
