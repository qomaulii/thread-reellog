import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DashboardPanel extends JPanel {
    private final JLabel totalLabel = new JLabel("0");
    private final JLabel dramaLabel = new JLabel("0");
    private final JLabel movieLabel = new JLabel("0");
    private final JLabel watchingLabel = new JLabel("0");

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(App.BLUSH);
        setBorder(new EmptyBorder(26, 28, 26, 28));

        JLabel heading = new JLabel("Your overview");
        heading.setFont(App.font(23, Font.BOLD));
        heading.setForeground(App.ESPRESSO);
        JLabel description = new JLabel("A quick look at what is in your watchlist.");
        description.setFont(App.font(13, Font.PLAIN));
        description.setForeground(App.MUTED);

        JPanel intro = new JPanel(new GridLayout(2, 1, 0, 4));
        intro.setOpaque(false);
        intro.add(heading);
        intro.add(description);
        add(intro, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 16, 16));
        cards.setOpaque(false);
        cards.add(createCard("TOTAL COLLECTION", totalLabel, App.EMERALD));
        cards.add(createCard("DRAMA SERIES", dramaLabel, App.COGNAC));
        cards.add(createCard("MOVIES", movieLabel, App.AMBER));
        cards.add(createCard("CURRENTLY WATCHING", watchingLabel, App.ESPRESSO));
        add(cards, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(App.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(App.CHAMPAGNE),
                new EmptyBorder(22, 24, 22, 24)));

        JLabel heading = new JLabel(title);
        heading.setFont(App.font(11, Font.BOLD));
        heading.setForeground(App.MUTED);
        value.setFont(App.font(36, Font.BOLD));
        value.setForeground(accent);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(5, 1));

        JPanel text = new JPanel(new BorderLayout(0, 12));
        text.setOpaque(false);
        text.add(heading, BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);
        card.add(accentBar, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    public void updateData(List<Content> contents) {
        int dramas = 0, movies = 0, watching = 0;
        for (Content c : contents) {
            if ("DRAMA".equals(c.getCategory())) dramas++;
            if ("MOVIE".equals(c.getCategory())) movies++;
            if ("WATCHING".equals(c.getStatus())) watching++;
        }
        totalLabel.setText(String.valueOf(contents.size()));
        dramaLabel.setText(String.valueOf(dramas));
        movieLabel.setText(String.valueOf(movies));
        watchingLabel.setText(String.valueOf(watching));
    }
}
