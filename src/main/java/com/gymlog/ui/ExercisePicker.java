package com.gymlog.ui;

import com.gymlog.model.Exercise;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.Timer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;

/**
 * A search box for the exercise library: type any part of the name ("incl db" finds "Incline Dumbbell Press"),
 * optionally narrow by muscle group, then double-click, press Enter, or click Add.
 */
public final class ExercisePicker {
    private static final String ALL_GROUPS = "All groups";

    private ExercisePicker() {
    }

    /** @return the chosen exercise, or null if the user cancelled */
    public static Exercise pick(Component parent, String title, List<Exercise> exercises) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title, JDialog.DEFAULT_MODALITY_TYPE);
        JTextField search = new JTextField(26);
        search.putClientProperty("JTextField.placeholderText", "Search " + exercises.size() + " exercises");
        JComboBox<String> group = new JComboBox<>();
        group.addItem(ALL_GROUPS);
        exercises.stream().map(Exercise::getMuscleGroup).distinct().forEach(group::addItem);

        JList<Exercise> list = new JList<>(new DefaultListModel<>());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Fixed row size: Swing does not have to measure all 893 rows to lay out the list.
        list.setFixedCellHeight(30);
        list.setFixedCellWidth(520);
        list.setCellRenderer(new Row());
        JLabel count = Ui.muted(" ");

        Runnable filter = () -> {
            String[] words = search.getText().toLowerCase(Locale.ROOT).trim().split("\\s+");
            Object picked = group.getSelectedItem();
            DefaultListModel<Exercise> model = new DefaultListModel<>();   // filled first, then shown in one step
            for (Exercise e : exercises) {
                String name = e.getName().toLowerCase(Locale.ROOT);
                boolean groupOk = ALL_GROUPS.equals(picked) || e.getMuscleGroup().equals(picked);
                boolean wordsOk = true;
                for (String w : words) {
                    if (!w.isEmpty() && !name.contains(w)) {
                        wordsOk = false;
                        break;
                    }
                }
                if (groupOk && wordsOk) {
                    model.addElement(e);
                }
            }
            list.setModel(model);
            if (!model.isEmpty()) {
                list.setSelectedIndex(0);
            }
            count.setText(model.size() + (model.size() == 1 ? " match" : " matches"));
        };
        // filter once the user pauses typing for a moment, not on every single key
        Timer typing = new Timer(150, e -> filter.run());
        typing.setRepeats(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { typing.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { typing.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { typing.restart(); }
        });
        group.addActionListener(e -> filter.run());

        Exercise[] chosen = new Exercise[1];
        Runnable choose = () -> {
            chosen[0] = list.getSelectedValue();
            if (chosen[0] != null) {
                dialog.dispose();
            }
        };
        search.addActionListener(e -> {                        // Enter takes the highlighted match
            if (typing.isRunning()) {                          // the list is not up to date yet
                typing.stop();
                filter.run();
            }
            choose.run();
        });
        search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {              // arrow keys move through the list while typing
                int i = list.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN && i < list.getModel().getSize() - 1) {
                    list.setSelectedIndex(i + 1);
                    list.ensureIndexIsVisible(i + 1);
                } else if (e.getKeyCode() == KeyEvent.VK_UP && i > 0) {
                    list.setSelectedIndex(i - 1);
                    list.ensureIndexIsVisible(i - 1);
                }
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    choose.run();
                }
            }
        });

        JButton add = Ui.primary("Add");
        JButton cancel = Ui.secondary("Cancel");
        add.addActionListener(e -> choose.run());
        cancel.addActionListener(e -> dialog.dispose());

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(560, 380));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(count, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(cancel);
        buttons.add(add);
        bottom.add(buttons, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(Ui.row(search, group), BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        filter.run();
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(add);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);                               // waits here until the dialog closes
        return chosen[0];
    }

    /**
     * One row: the name in black and "muscle  ·  equipment" in gray, as two plain labels.
     * (The first version used HTML for the two colors; Swing lays out HTML so slowly that every key press froze
     * the window for seconds.)
     */
    private static final class Row extends JPanel implements ListCellRenderer<Exercise> {
        private final JLabel name = new JLabel();
        private final JLabel details = new JLabel();

        Row() {
            super(new FlowLayout(FlowLayout.LEFT, 8, 6));
            details.setForeground(Theme.MUTED_TEXT);
            add(name);
            add(details);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Exercise> list, Exercise e, int index,
                                                      boolean selected, boolean focused) {
            name.setText(e.getName());
            details.setText(e.getMuscle() + (e.getEquipment() == null ? "" : "  ·  " + e.getEquipment()));
            setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            name.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            return this;
        }
    }
}
