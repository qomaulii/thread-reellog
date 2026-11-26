import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContentDAO {

    // CREATE: menyimpan konten, progress awal, dan catatan aktivitas dalam satu transaksi.
    public void insert(Content content) throws SQLException {
        String sql = "INSERT INTO contents "
                + "(title, category, genre, release_year, total_episodes, duration_seconds, status, rating, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    bindContent(ps, content);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID konten gagal diperoleh.");
                        newId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO watch_progress (content_id, current_episode, position_seconds) VALUES (?, 0, 0)")) {
                    ps.setInt(1, newId);
                    ps.executeUpdate();
                }

                insertHistory(conn, newId, "STARTED", null, 0);
                conn.commit();
                content.setId(newId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // READ: mengambil konten beserta progress terakhir menggunakan JOIN.
    public List<Content> getAll() throws SQLException {
        List<Content> result = new ArrayList<>();
        String sql = "SELECT c.*, COALESCE(w.current_episode, 0) AS current_episode, "
                + "COALESCE(w.position_seconds, 0) AS position_seconds "
                + "FROM contents c LEFT JOIN watch_progress w ON c.id = w.content_id "
                + "ORDER BY c.id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Content(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getString("genre"),
                        getNullableInt(rs, "release_year"),
                        getNullableInt(rs, "total_episodes"),
                        getNullableInt(rs, "duration_seconds"),
                        rs.getString("status"),
                        getNullableDouble(rs, "rating"),
                        rs.getString("notes"),
                        rs.getInt("current_episode"),
                        rs.getInt("position_seconds")
                ));
            }
        }
        return result;
    }

    // UPDATE: memperbarui data utama dan progress dalam satu transaksi.
    public void update(Content content) throws SQLException {
        String sql = "UPDATE contents SET title=?, category=?, genre=?, release_year=?, "
                + "total_episodes=?, duration_seconds=?, status=?, rating=?, notes=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String oldStatus = null;
                try (PreparedStatement check = conn.prepareStatement("SELECT status FROM contents WHERE id=?")) {
                    check.setInt(1, content.getId());
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) oldStatus = rs.getString("status");
                        else throw new SQLException("Data konten tidak ditemukan.");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bindContent(ps, content);
                    ps.setInt(10, content.getId());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE watch_progress SET current_episode=?, position_seconds=? WHERE content_id=?")) {
                    ps.setInt(1, content.getCurrentEpisode());
                    ps.setInt(2, content.getPositionSeconds());
                    ps.setInt(3, content.getId());
                    int changed = ps.executeUpdate();
                    if (changed == 0) {
                        try (PreparedStatement insert = conn.prepareStatement(
                                "INSERT INTO watch_progress (content_id, current_episode, position_seconds) VALUES (?, ?, ?)")) {
                            insert.setInt(1, content.getId());
                            insert.setInt(2, content.getCurrentEpisode());
                            insert.setInt(3, content.getPositionSeconds());
                            insert.executeUpdate();
                        }
                    }
                }

                if (oldStatus != null && !oldStatus.equals(content.getStatus())) {
                    insertHistory(conn, content.getId(), "STATUS_CHANGED",
                            content.getCurrentEpisode() > 0 ? content.getCurrentEpisode() : null,
                            content.getPositionSeconds());
                } else {
                    insertHistory(conn, content.getId(), "PROGRESS_UPDATED",
                            content.getCurrentEpisode() > 0 ? content.getCurrentEpisode() : null,
                            content.getPositionSeconds());
                }
                if ("COMPLETED".equals(content.getStatus())) {
                    insertHistory(conn, content.getId(), "COMPLETED",
                            content.getCurrentEpisode() > 0 ? content.getCurrentEpisode() : null,
                            content.getPositionSeconds());
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // DELETE: menghapus tabel anak terlebih dahulu agar aman terhadap foreign key.
    public void delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM watch_history WHERE content_id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM watch_progress WHERE content_id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM contents WHERE id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void bindContent(PreparedStatement ps, Content c) throws SQLException {
        ps.setString(1, c.getTitle());
        ps.setString(2, c.getCategory());
        ps.setString(3, c.getGenre());
        setNullableInt(ps, 4, c.getReleaseYear());
        setNullableInt(ps, 5, c.getTotalEpisodes());
        setNullableInt(ps, 6, c.getDurationSeconds());
        ps.setString(7, c.getStatus());
        if (c.getRating() == null) ps.setNull(8, Types.DOUBLE);
        else ps.setDouble(8, c.getRating());
        ps.setString(9, c.getNotes());
    }

    private void insertHistory(Connection conn, int contentId, String type,
                               Integer episode, int position) throws SQLException {
        String sql = "INSERT INTO watch_history (content_id, activity_type, episode_number, position_seconds) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contentId);
            ps.setString(2, type);
            if (episode == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, episode);
            ps.setInt(4, position);
            ps.executeUpdate();
        }
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private Double getNullableDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
