package com.example.tp3;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TicketDaoTests {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();

        TicketDao dao = new SQLiteTicketDao();
        dao.deleteAll();

        SupportTicket newTicket = new SupportTicket(
                "Printer issue",
                "Alice Martin",
                "High",
                LocalDate.now(),
                "Office printer is not responding",
                true,
                "Open"
        );

        SupportTicket insertedTicket = dao.insert(newTicket);
        assertCondition(insertedTicket.getId() > 0, "Generated id should be greater than 0");

        List<SupportTicket> allTickets = dao.findAll();
        assertCondition(!allTickets.isEmpty(), "findAll() should return at least one ticket");

        SupportTicket updatedTicket = new SupportTicket(
                insertedTicket.getId(),
                "Printer issue resolved",
                "Alice Martin",
                "Medium",
                insertedTicket.getCreatedAt(),
                "Technician restarted the printer successfully",
                false,
                "Resolved"
        );
        dao.update(updatedTicket);

        Optional<SupportTicket> reloadedTicket = dao.findById(insertedTicket.getId());
        assertCondition(reloadedTicket.isPresent(), "Updated ticket should still exist");
        assertCondition("Printer issue resolved".equals(reloadedTicket.get().getTitle()), "Title should be updated");
        assertCondition("Resolved".equals(reloadedTicket.get().getStatus()), "Status should be updated");

        dao.deleteById(insertedTicket.getId());
        assertCondition(dao.findAll().isEmpty(), "Table should be empty after deletion");

        System.out.println("TicketDaoTests passed successfully.");
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
