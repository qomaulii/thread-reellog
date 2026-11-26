import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CollectionPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "TITLE", "TYPE", "GENRE", "YEAR", "PROGRESS", "STATUS", "RATING"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JButton addButton = createButton("+ Add Content", App.EMERALD, Color.WHITE);
    private final JButton editButton = createButton("Edit", App.CHAMPAGNE, App.ESPRESSO);
    private final JButton deleteButton = createButton("Delete", App.BLUSH, App.AMBER);
    private final JButton refreshButton = createButton("Refresh", new Color(248, 241, 237), App.ESPRESSO);
    private final JLabel statusLabel = new JLabel("All data is up to date");
    private final JLabel countLabel = new JLabel("0 ITEMS");

    public CollectionPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(App.BLUSH);
        setBorder(new EmptyBorder(26, 30, 22, 30));

        JLabel heading = new JLabel("My Collection");
        heading.setFont(App.font(25, Font.BOLD));
        heading.setForeground(App.ESPRESSO);

        JLabel subtitle = new JLabel("Keep track of your dramas, movies, and watching progress.");
        subtitle.setFont(App.font(13, Font.PLAIN));
        subtitle.setForeground(App.MUTED);

        countLabel.setFont(App.font(11, Font.BOLD));
        countLabel.setForeground(App.EMERALD);
        countLabel.setOpaque(true);
        countLabel.setBackground(App.CHAMPAGNE);
        countLabel.setBorder(new EmptyBorder(7, 11, 7, 11));

        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setOpaque(false);
        headingRow.add(heading, BorderLayout.WEST);
        headingRow.add(countLabel, BorderLayout.EAST);

        JPanel titleBlock = new JPanel(new BorderLayout(0, 5));
        titleBlock.setOpaque(false);
        titleBlock.add(headingRow, BorderLayout.NORTH);
        titleBlock.add(subtitle, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout(0, 17));
        top.setOpaque(false);
        top.add(titleBlock, BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        table.setFont(App.font(13, Font.PLAIN));
        table.setForeground(App.ESPRESSO);
        table.setBackground(Color.WHITE);
        table.setRowHeight(43);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 226, 218));
        table.setSelectionBackground(new Color(246, 231, 222));
        table.setSelectionForeground(App.ESPRESSO);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(App.font(11, Font.BOLD));
        header.setBackground(App.EMERALD);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 42));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : new int[]{1, 3, 4, 6}) {
            table.getColumnModel().getColumn(col).setCellRenderer(centered);
        }
        
        table.getColumnModel().getColumn(0).setPreferredWidth(55);  
        table.getColumnModel().getColumn(1).setPreferredWidth(200); 
        table.getColumnModel().getColumn(2).setPreferredWidth(85);  
        table.getColumnModel().getColumn(3).setPreferredWidth(155); 
        table.getColumnModel().getColumn(4).setPreferredWidth(65);  
        table.getColumnModel().getColumn(5).setPreferredWidth(170); 
        table.getColumnModel().getColumn(6).setPreferredWidth(125); 
        table.getColumnModel().getColumn(7).setPreferredWidth(70);  

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(App.CHAMPAGNE, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createLineBorder(App.CHAMPAGNE, 1));
        tableCard.add(scroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        statusLabel.setFont(App.font(12, Font.PLAIN));
        statusLabel.setForeground(App.MUTED);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(1, 1, 0, 1));
        footer.add(statusLabel, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);
    }

    private static JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(App.font(12, Font.BOLD));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 197, 181)),
                new EmptyBorder(9, 15, 9, 15)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public void displayContents(List<Content> contents) {
        currentContents = new java.util.ArrayList<>(contents);
        model.setRowCount(0);

        countLabel.setText(contents.size() +
                (contents.size() == 1 ? " ITEM" : " ITEMS"));

        for (Content c : contents) {
            String progress;

            if ("DRAMA".equals(c.getCategory())) {
                progress = c.getCurrentEpisode() + " of " +
                        (c.getTotalEpisodes() == null ? "?" : c.getTotalEpisodes())
                        + " episodes";
            } else {
                progress = formatTime(c.getPositionSeconds()) + " / " +
                        formatTime(c.getDurationSeconds() == null
                                ? 0 : c.getDurationSeconds());
            }

            model.addRow(new Object[]{
                    c.getId(), 
                    c.getTitle(),
                    "DRAMA".equals(c.getCategory()) ? "Drama" : "Movie",
                    c.getGenre(),
                    c.getReleaseYear(),
                    progress,
                    formatStatus(c.getStatus()),
                    c.getRating() == null ? "—" : c.getRating()
            });
        }
    }

    private String formatStatus(String status) {
        if (status == null) return "—";
        switch (status) {
            case "PLAN_TO_WATCH": return "Plan to Watch";
            case "WATCHING": return "Watching";
            case "COMPLETED": return "Completed";
            case "ON_HOLD": return "On Hold";
            case "DROPPED": return "Dropped";
            default: return status.replace('_', ' ');
        }
    }

    public int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return (int) model.getValueAt(row, 0);
    }

    private List<Content> currentContents = java.util.Collections.emptyList();

    public Content getSelectedContent(List<Content> contents) {
        int id = getSelectedId();
        for (Content c : contents) if (c.getId() == id) return c;
        return null;
    }

    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JButton getRefreshButton() { return refreshButton; }
    public void setStatus(String text) { statusLabel.setText(text); }

    public void setActionsEnabled(boolean enabled) {
        addButton.setEnabled(enabled);
        editButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    private String formatTime(int seconds) {
        return String.format("%02d:%02d:%02d", seconds / 3600,
                (seconds % 3600) / 60, seconds % 60);
    }
}
