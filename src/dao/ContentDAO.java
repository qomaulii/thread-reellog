
package dao;

import database.DatabaseConnection;
import model.Content;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContentDAO {

    // CREATE: Menambahkan konten baru
    public boolean insert(Content content) throws SQLException {

        String sql = "INSERT INTO contents " +
                "(title, category, genre, release_year, " +
                "total_episodes, duration_seconds, status, rating, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps =
                    conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, content.getTitle());
                ps.setString(2, content.getCategory());
                ps.setString(3, content.getGenre());

                if (content.getReleaseYear() == null)
                    ps.setNull(4, Types.SMALLINT);
                else
                    ps.setInt(4, content.getReleaseYear());

                if (content.getTotalEpisodes() == null)
                    ps.setNull(5, Types.INTEGER);
                else
                    ps.setInt(5, content.getTotalEpisodes());

                if (content.getDurationSeconds() == null)
                    ps.setNull(6, Types.INTEGER);
                else
                    ps.setInt(6, content.getDurationSeconds());

                ps.setString(7, content.getStatus());

                if (content.getRating() == null)
                    ps.setNull(8, Types.DECIMAL);
                else
                    ps.setDouble(8, content.getRating());

                ps.setString(9, content.getNotes());

                int result = ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        content.setId(rs.getInt(1));
                    }
                }

                conn.commit();
                return result > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // READ: Mengambil seluruh data konten
    public List<Content> getAll() throws SQLException {

        List<Content> contents = new ArrayList<>();

        String sql = "SELECT * FROM contents ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Content content = new Content();

                content.setId(rs.getInt("id"));
                content.setTitle(rs.getString("title"));
                content.setCategory(rs.getString("category"));
                content.setGenre(rs.getString("genre"));

                int year = rs.getInt("release_year");
                content.setReleaseYear(rs.wasNull() ? null : year);

                int episodes = rs.getInt("total_episodes");
                content.setTotalEpisodes(rs.wasNull() ? null : episodes);

                int duration = rs.getInt("duration_seconds");
                content.setDurationSeconds(rs.wasNull() ? null : duration);

                content.setStatus(rs.getString("status"));

                double rating = rs.getDouble("rating");
                content.setRating(rs.wasNull() ? null : rating);

                content.setNotes(rs.getString("notes"));

                contents.add(content);
            }
        }

        return contents;
    }

    // UPDATE: Memperbarui data konten
    public boolean update(Content content) throws SQLException {

        String sql = "UPDATE contents SET title=?, category=?, genre=?, " +
                "release_year=?, total_episodes=?, duration_seconds=?, " +
                "status=?, rating=?, notes=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, content.getTitle());
                ps.setString(2, content.getCategory());
                ps.setString(3, content.getGenre());

                if (content.getReleaseYear() == null)
                    ps.setNull(4, Types.SMALLINT);
                else
                    ps.setInt(4, content.getReleaseYear());

                if (content.getTotalEpisodes() == null)
                    ps.setNull(5, Types.INTEGER);
                else
                    ps.setInt(5, content.getTotalEpisodes());

                if (content.getDurationSeconds() == null)
                    ps.setNull(6, Types.INTEGER);
                else
                    ps.setInt(6, content.getDurationSeconds());

                ps.setString(7, content.getStatus());

                if (content.getRating() == null)
                    ps.setNull(8, Types.DECIMAL);
                else
                    ps.setDouble(8, content.getRating());

                ps.setString(9, content.getNotes());
                ps.setInt(10, content.getId());

                int result = ps.executeUpdate();

                conn.commit();
                return result > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // DELETE: Menghapus data konten
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM contents WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);

                int result = ps.executeUpdate();

                conn.commit();
                return result > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
