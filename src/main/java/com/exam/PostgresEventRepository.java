package com.exam;

import java.sql.*;
import java.util.*;

public class PostgresEventRepository implements EventRepository {
    private final Connection conn;

    public PostgresEventRepository(Connection conn) {
        this.conn = conn;
    }

    @Override
    public Event save(Event e) {
        String sql = "INSERT INTO event(title, description, event_date, location, creator_id) " +
                "VALUES (?,?,?,?,?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(e.getEventDate()));
            ps.setString(4, e.getLocation());
            ps.setInt(5, e.getCreatorId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) e.setId(rs.getInt(1));
            return e;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Optional<Event> findById(int id) {
        String sql = "SELECT * FROM event WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
            return Optional.empty();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Event> findAll() {
        List<Event> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM event ORDER BY id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }

    @Override
    public Event update(Event e) {
        String sql = "UPDATE event SET title=?, description=?, event_date=?, location=?, creator_id=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(e.getEventDate()));
            ps.setString(4, e.getLocation());
            ps.setInt(5, e.getCreatorId());
            ps.setInt(6, e.getId());
            ps.executeUpdate();
            return e;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void deleteById(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM event WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Event map(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setEventDate(rs.getTimestamp("event_date").toLocalDateTime());
        e.setLocation(rs.getString("location"));
        e.setCreatorId(rs.getInt("creator_id"));
        return e;
    }
}