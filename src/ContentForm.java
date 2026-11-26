import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ContentForm extends JDialog {
    private final JTextField titleField = new JTextField();
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Drama", "Movie"});
    private final JTextField genreField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField episodesField = new JTextField();
    private final JTextField durationField = new JTextField();
    private final JTextField episodeProgressField = new JTextField("0");
    private final JTextField positionField = new JTextField("00:00:00");
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Plan to Watch", "Watching", "Completed", "On Hold", "Dropped"});
    private final JTextField ratingField = new JTextField();
    private final JTextArea notesArea = new JTextArea(4, 20);
    private Content result;
    private final Content existing;

    public ContentForm(JFrame owner, Content content) {
        super(owner, content == null ? "Add Content" : "Edit Content", true);
        this.existing = content;
        buildForm();
        if (content != null) fillForm(content);
        getContentPane().setBackground(App.BLUSH);
        setSize(500, 620);
        setLocationRelativeTo(owner);
    }

    private void buildForm() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBackground(App.BLUSH);
        form.setBorder(new EmptyBorder(18, 20, 18, 20));
        addRow(form, "Title *", titleField);
        addRow(form, "Category", categoryBox);
        addRow(form, "Genre", genreField);
        addRow(form, "Release year", yearField);
        addRow(form, "Total episodes (Drama)", episodesField);
        addRow(form, "Duration (minutes, Movie)", durationField);
        addRow(form, "Current episode", episodeProgressField);
        addRow(form, "Position (HH:MM:SS, Movie)", positionField);
        addRow(form, "Status", statusBox);
        addRow(form, "Rating (0-10)", ratingField);
        form.add(new JLabel("Notes"));
        form.add(new JScrollPane(notesArea));

        categoryBox.addActionListener(e -> updateCategoryFields());
        // Terapkan tipografi dan warna konsisten pada seluruh input formulir.
        for (java.awt.Component component : form.getComponents()) {
            component.setFont(App.font(12, Font.PLAIN));
            if (component instanceof JLabel) component.setForeground(App.ESPRESSO);
            if (component instanceof JTextField) {
                component.setBackground(Color.WHITE);
                component.setForeground(App.ESPRESSO);
            }
        }
        notesArea.setFont(App.font(12, Font.PLAIN));
        notesArea.setForeground(App.ESPRESSO);
        notesArea.setBackground(Color.WHITE);
        add(form, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(e -> saveContent());
        cancelButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.setBackground(App.BLUSH);
        saveButton.setBackground(App.EMERALD);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(App.font(12, Font.BOLD));
        saveButton.setFocusPainted(false);
        cancelButton.setFont(App.font(12, Font.BOLD));
        buttons.add(saveButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);
        updateCategoryFields();
    }

    private void addRow(JPanel panel, String label, java.awt.Component component) {
        panel.add(new JLabel(label));
        panel.add(component);
    }

    private void updateCategoryFields() {
        boolean drama = "Drama".equals(categoryBox.getSelectedItem());
        episodesField.setEnabled(drama);
        episodeProgressField.setEnabled(drama);
        durationField.setEnabled(!drama);
        positionField.setEnabled(!drama);
    }

    private void fillForm(Content c) {
        titleField.setText(c.getTitle());
        categoryBox.setSelectedItem("DRAMA".equals(c.getCategory()) ? "Drama" : "Movie");
        genreField.setText(c.getGenre() == null ? "" : c.getGenre());
        yearField.setText(c.getReleaseYear() == null ? "" : c.getReleaseYear().toString());
        episodesField.setText(c.getTotalEpisodes() == null ? "" : c.getTotalEpisodes().toString());
        durationField.setText(c.getDurationSeconds() == null ? "" : String.valueOf(c.getDurationSeconds() / 60));
        episodeProgressField.setText(String.valueOf(c.getCurrentEpisode()));
        positionField.setText(formatTime(c.getPositionSeconds()));
        statusBox.setSelectedItem(formatStatus(c.getStatus()));
        ratingField.setText(c.getRating() == null ? "" : c.getRating().toString());
        notesArea.setText(c.getNotes() == null ? "" : c.getNotes());
    }

    private void saveContent() {
        try {
            String title = titleField.getText().trim();
            if (title.isEmpty()) throw new IllegalArgumentException("Judul wajib diisi.");

            String category = "Drama".equals(categoryBox.getSelectedItem()) ? "DRAMA" : "MOVIE";
            Integer year = parseOptionalInt(yearField.getText(), "Tahun");
            Integer episodes = null;
            Integer duration = null;
            int currentEpisode = 0;
            int positionSeconds = 0;

            if ("DRAMA".equals(category)) {
                episodes = parseRequiredInt(episodesField.getText(), "Total episode");
                currentEpisode = parseRequiredInt(episodeProgressField.getText(), "Episode saat ini");
                if (episodes < 1 || currentEpisode < 0 || currentEpisode > episodes)
                    throw new IllegalArgumentException("Progress episode harus berada antara 0 dan total episode.");
            } else {
                int minutes = parseRequiredInt(durationField.getText(), "Durasi film");
                if (minutes < 1) throw new IllegalArgumentException("Durasi film harus lebih dari 0.");
                duration = minutes * 60;
                positionSeconds = parseTime(positionField.getText());
                if (positionSeconds > duration)
                    throw new IllegalArgumentException("Posisi menonton tidak boleh melebihi durasi film.");
            }

            Double rating = null;
            if (!ratingField.getText().trim().isEmpty()) {
                rating = Double.parseDouble(ratingField.getText().trim());
                if (rating < 0 || rating > 10) throw new IllegalArgumentException("Rating harus 0 sampai 10.");
            }

            result = new Content();
            if (existing != null) result.setId(existing.getId()); // Mempertahankan ID saat edit.
            result.setTitle(title);
            result.setCategory(category);
            result.setGenre(genreField.getText().trim());
            result.setReleaseYear(year);
            result.setTotalEpisodes(episodes);
            result.setDurationSeconds(duration);
            result.setCurrentEpisode(currentEpisode);
            result.setPositionSeconds(positionSeconds);
            result.setStatus(toStatusCode((String) statusBox.getSelectedItem()));
            result.setRating(rating);
            result.setNotes(notesArea.getText().trim());
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Periksa format angka pada formulir.",
                    "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String toStatusCode(String label) {
        switch (label) {
            case "Plan to Watch": return "PLAN_TO_WATCH";
            case "Watching": return "WATCHING";
            case "Completed": return "COMPLETED";
            case "On Hold": return "ON_HOLD";
            case "Dropped": return "DROPPED";
            default: return "PLAN_TO_WATCH";
        }
    }

    private String formatStatus(String code) {
        switch (code) {
            case "PLAN_TO_WATCH": return "Plan to Watch";
            case "WATCHING": return "Watching";
            case "COMPLETED": return "Completed";
            case "ON_HOLD": return "On Hold";
            case "DROPPED": return "Dropped";
            default: return code;
        }
    }

    public Content getResult() { return result; }

    private int parseRequiredInt(String value, String field) {
        if (value.trim().isEmpty()) throw new IllegalArgumentException(field + " wajib diisi.");
        return Integer.parseInt(value.trim());
    }

    private Integer parseOptionalInt(String value, String field) {
        if (value.trim().isEmpty()) return null;
        int parsed = Integer.parseInt(value.trim());
        if (parsed < 0) throw new IllegalArgumentException(field + " tidak boleh negatif.");
        return parsed;
    }

    private int parseTime(String value) {
        String[] parts = value.trim().split(":");
        if (parts.length != 3) throw new IllegalArgumentException("Format posisi harus HH:MM:SS.");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int s = Integer.parseInt(parts[2]);
        if (h < 0 || m < 0 || m > 59 || s < 0 || s > 59)
            throw new IllegalArgumentException("Format waktu tidak valid.");
        return h * 3600 + m * 60 + s;
    }

    private String formatTime(int seconds) {
        return String.format("%02d:%02d:%02d", seconds / 3600,
                (seconds % 3600) / 60, seconds % 60);
    }
}
