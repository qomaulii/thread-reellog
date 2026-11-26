import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    private static final int MINIMUM_PROCESS_DISPLAY_MS = 5000;

    private final ContentService service = new ContentService();
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final CollectionPanel collectionPanel = new CollectionPanel();
    private List<Content> contents = new ArrayList<>();

    public MainFrame() {
        setTitle("REELLOG | K-Drama & Movie Tracker");
        setSize(1180, 760);
        setMinimumSize(new java.awt.Dimension(980, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(App.BLUSH);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(App.EMERALD);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel brand = new JLabel("REELLOG");
        brand.setFont(App.font(27, Font.BOLD));
        brand.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Your personal space for dramas and movies");
        subtitle.setFont(App.font(13, Font.PLAIN));
        subtitle.setForeground(App.CHAMPAGNE);

        JPanel brandBlock = new JPanel(new BorderLayout(0, 4));
        brandBlock.setOpaque(false);
        brandBlock.add(brand, BorderLayout.NORTH);
        brandBlock.add(subtitle, BorderLayout.SOUTH);
        header.add(brandBlock, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(App.font(13, Font.BOLD));
        tabs.setBackground(App.BLUSH);
        tabs.setForeground(App.ESPRESSO);
        tabs.setBorder(new EmptyBorder(4, 12, 0, 12));
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("My Collection", collectionPanel);
        add(tabs, BorderLayout.CENTER);

        collectionPanel.getAddButton().addActionListener(e -> addContent());
        collectionPanel.getEditButton().addActionListener(e -> editContent());
        collectionPanel.getDeleteButton().addActionListener(e -> deleteContent());
        collectionPanel.getRefreshButton().addActionListener(e -> loadContents("All data is up to date"));

        loadContents("All data is up to date");
    }

    private void loadContents(String finalStatus) {
        setBusy(true, "Refreshing your collection...");
        service.loadAll(new ContentService.ListCallback() {
            @Override public void onSuccess(List<Content> data) {
                contents = data;
                collectionPanel.displayContents(contents);
                dashboardPanel.updateData(contents);
                setBusy(false, finalStatus);
                if (!"All data is up to date".equals(finalStatus)) {
                    showStatusThenReset(finalStatus, 4000);
                }
            }

            @Override public void onError(Exception error) {
                setBusy(false, "Unable to load data");
                showError(error);
            }
        });
    }

    private void addContent() {
        ContentForm form = new ContentForm(this, null);
        form.setVisible(true);
        Content content = form.getResult();
        if (content == null) return;

        long startedAt = System.currentTimeMillis();
        setBusy(true, "Saving your content...");
        service.save(content, actionCallback(startedAt, "Content added successfully"));
    }

    private void editContent() {
        Content selected = collectionPanel.getSelectedContent(contents);
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a content item first.");
            return;
        }

        ContentForm form = new ContentForm(this, selected);
        form.setVisible(true);
        Content updated = form.getResult();
        if (updated == null) return;

        long startedAt = System.currentTimeMillis();
        setBusy(true, "Saving your changes...");
        service.update(updated, actionCallback(startedAt, "Changes saved successfully"));
    }

    private void deleteContent() {
        int id = collectionPanel.getSelectedId();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Select a content item first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete the selected content?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        long startedAt = System.currentTimeMillis();
        setBusy(true, "Deleting content...");
        service.delete(id, actionCallback(startedAt, "Content deleted successfully"));
    }

    private ContentService.ActionCallback actionCallback(long startedAt, String successMessage) {
        return new ContentService.ActionCallback() {
            @Override public void onSuccess() {
                long elapsed = System.currentTimeMillis() - startedAt;
                int remaining = (int) Math.max(0, MINIMUM_PROCESS_DISPLAY_MS - elapsed);

                // Timer mempertahankan indikator proses tanpa memblokir Swing EDT.
                Timer timer = new Timer(remaining, e -> loadContents(successMessage));
                timer.setRepeats(false);
                timer.start();
            }

            @Override public void onError(Exception error) {
                setBusy(false, "Operation failed");
                showError(error);
            }
        };
    }

    private void showStatusThenReset(String message, int delay) {
        Timer timer = new Timer(delay, e -> collectionPanel.setStatus("All data is up to date"));
        timer.setRepeats(false);
        timer.start();
    }

    private void setBusy(boolean busy, String message) {
        collectionPanel.setActionsEnabled(!busy);
        collectionPanel.setStatus(message);
    }

    private void showError(Exception error) {
        error.printStackTrace();
        JOptionPane.showMessageDialog(this,
                "Database operation failed:\n" + error.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
