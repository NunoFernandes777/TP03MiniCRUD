package com.example.tp3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

public final class TicketExporter {

    private TicketExporter() {
    }

    public static void exportToCsv(Collection<SupportTicket> tickets, String filePath) {
        Path exportFile = Path.of(filePath);
        Path parent = exportFile.getParent();
        StringBuilder content = new StringBuilder();
        content.append("id,title,customer_name,priority,created_at,description,urgent,status")
                .append(System.lineSeparator());

        for (SupportTicket ticket : tickets) {
            content.append(ticket.getId()).append(',')
                    .append(escape(ticket.getTitle())).append(',')
                    .append(escape(ticket.getCustomerName())).append(',')
                    .append(escape(ticket.getPriority())).append(',')
                    .append(escape(ticket.getCreatedAt().toString())).append(',')
                    .append(escape(ticket.getDescription())).append(',')
                    .append(ticket.isUrgent()).append(',')
                    .append(escape(ticket.getStatus()))
                    .append(System.lineSeparator());
        }

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(exportFile, content.toString());
        } catch (IOException e) {
            throw new RuntimeException("Unable to export CSV", e);
        }
    }

    private static String escape(String value) {
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
