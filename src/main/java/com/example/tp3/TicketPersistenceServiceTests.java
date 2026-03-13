package com.example.tp3;

import java.time.LocalDate;
import java.util.List;

public class TicketPersistenceServiceTests {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();

        TicketPersistenceService service = new TicketPersistenceService();
        service.deleteAllTickets();

        SupportTicket firstTicket = new SupportTicket(
                "Cannot login",
                "Bob Dupont",
                "High",
                LocalDate.now(),
                "User cannot login to the portal",
                true,
                "Open"
        );

        SupportTicket secondTicket = new SupportTicket(
                "Email setup",
                "Claire Martin",
                "Medium",
                LocalDate.now(),
                "Need help configuring email on mobile",
                false,
                "In Progress"
        );

        service.createTicket(firstTicket);
        service.createTicket(secondTicket);

        assertCondition(service.getTickets().size() == 2, "ObservableList should contain exactly two tickets");

        List<SupportTicket> searchResults = service.search("login");
        assertCondition(searchResults.size() == 1, "Search should return one matching ticket");
        assertCondition("Cannot login".equals(searchResults.get(0).getTitle()), "Search should find the login ticket");

        service.deleteAllTickets();
        assertCondition(service.getTickets().isEmpty(), "ObservableList should be empty after deleteAllTickets()");

        System.out.println("TicketPersistenceServiceTests passed successfully.");
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}