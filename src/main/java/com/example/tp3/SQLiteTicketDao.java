package com.example.tp3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLiteTicketDao implements TicketDao {

    private SupportTicket mapRow(ResultSet rs) throws SQLException {
        return new SupportTicket(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("customer_name"),
                rs.getString("priority"),
                LocalDate.parse(rs.getString("created_at")),
                rs.getString("description"),
                rs.getInt("urgent") == 1,
                rs.getString("status")
        );
    }

    @Override
    public SupportTicket insert(SupportTicket ticket) {
        String sql = """
                INSERT INTO support_tickets
                (title, customer_name, priority, created_at, description, urgent, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, ticket.getTitle());
            statement.setString(2, ticket.getCustomerName());
            statement.setString(3, ticket.getPriority());
            statement.setString(4, ticket.getCreatedAt().toString());
            statement.setString(5, ticket.getDescription());
            statement.setInt(6, ticket.isUrgent() ? 1 : 0);
            statement.setString(7, ticket.getStatus());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return ticket.withId(keys.getLong(1));
                }
            }

            throw new IllegalStateException("No generated key returned for inserted ticket");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert ticket", e);
        }
    }

    @Override
    public List<SupportTicket> findAll() {
        String sql = "SELECT * FROM support_tickets ORDER BY id DESC";
        List<SupportTicket> tickets = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                tickets.add(mapRow(rs));
            }
            return tickets;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read tickets", e);
        }
    }

    @Override
    public Optional<SupportTicket> findById(long id) {
        String sql = "SELECT * FROM support_tickets WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ticket by id", e);
        }
    }

    @Override
    public List<SupportTicket> searchByTitleOrCustomer(String keyword) {
        String sql = """
                SELECT * FROM support_tickets
                WHERE title LIKE ? OR customer_name LIKE ?
                ORDER BY id DESC
                """;
        List<SupportTicket> tickets = new ArrayList<>();
        String searchValue = "%" + keyword + "%";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchValue);
            statement.setString(2, searchValue);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRow(rs));
                }
            }

            return tickets;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search tickets", e);
        }
    }

    @Override
    public void update(SupportTicket ticket) {
        String sql = """
                UPDATE support_tickets
                SET title = ?, customer_name = ?, priority = ?, created_at = ?, description = ?, urgent = ?, status = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ticket.getTitle());
            statement.setString(2, ticket.getCustomerName());
            statement.setString(3, ticket.getPriority());
            statement.setString(4, ticket.getCreatedAt().toString());
            statement.setString(5, ticket.getDescription());
            statement.setInt(6, ticket.isUrgent() ? 1 : 0);
            statement.setString(7, ticket.getStatus());
            statement.setLong(8, ticket.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update ticket", e);
        }
    }

    @Override
    public void deleteById(long id) {
        String sql = "DELETE FROM support_tickets WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete ticket", e);
        }
    }

    @Override
    public void deleteAll() {
        String sql = "DELETE FROM support_tickets";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete all tickets", e);
        }
    }
}
