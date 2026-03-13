package com.example.tp3;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TicketPersistenceApp extends Application {

    private TicketPersistenceService service;
    private TableView<SupportTicket> table;
    private TextField titleField;
    private TextField customerField;
    private TextField searchField;
    private ComboBox<String> priorityBox;
    private ComboBox<String> statusBox;
    private DatePicker datePicker;
    private TextArea descriptionArea;
    private CheckBox urgentCheck;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        DatabaseManager.initializeDatabase();
        service = new TicketPersistenceService();

        titleField = new TextField();
        customerField = new TextField();
        searchField = new TextField();
        priorityBox = new ComboBox<>(FXCollections.observableArrayList("Low", "Medium", "High", "Critical"));
        statusBox = new ComboBox<>(FXCollections.observableArrayList("Open", "In Progress", "Resolved", "Closed"));
        datePicker = new DatePicker(LocalDate.now());
        descriptionArea = new TextArea();
        urgentCheck = new CheckBox("Urgent");
        statusLabel = new Label("Ready");

        table = createTable();
        table.setItems(service.getTickets());

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button resetButton = new Button("Reset");
        Button reloadButton = new Button("Reload");
        Button exportButton = new Button("Export CSV");

        VBox formSection = buildForm();
        HBox actions = new HBox(10, addButton, updateButton, deleteButton, resetButton, reloadButton, exportButton);
        VBox rightPanel = new VBox(12, formSection, actions, statusLabel);
        rightPanel.setPadding(new Insets(16));
        VBox.setVgrow(formSection, Priority.ALWAYS);

        VBox leftPanel = new VBox(12, new Label("Search"), searchField, table);
        leftPanel.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setLeft(leftPanel);
        root.setCenter(rightPanel);
        BorderPane.setMargin(leftPanel, new Insets(0, 8, 0, 0));

        addButton.setOnAction(event -> handleAdd());
        updateButton.setOnAction(event -> handleUpdate());
        deleteButton.setOnAction(event -> handleDelete());
        resetButton.setOnAction(event -> clearFormAndSelection());
        reloadButton.setOnAction(event -> {
            service.refresh();
            applySearch();
            statusLabel.setText("Tickets reloaded");
        });
        exportButton.setOnAction(event -> handleExport());

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldTicket, selectedTicket) -> {
            if (selectedTicket != null) {
                populateForm(selectedTicket);
                statusLabel.setText("Selected ticket #" + selectedTicket.getId());
            }
        });

        searchField.textProperty().addListener((obs, oldValue, newValue) -> applySearch());

        Scene scene = new Scene(root, 1180, 680);
        String css = getClass().getResource("/com/example/tp3/ticket-persistence.css") != null
                ? getClass().getResource("/com/example/tp3/ticket-persistence.css").toExternalForm()
                : null;
        if (css != null) {
            scene.getStylesheets().add(css);
        }

        stage.setTitle("Ticket Persistence");
        stage.setScene(scene);
        stage.show();
    }

    private TableView<SupportTicket> createTable() {
        TableView<SupportTicket> ticketTable = new TableView<>();
        ticketTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<SupportTicket, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));

        TableColumn<SupportTicket, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getTitle()));

        TableColumn<SupportTicket, String> customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCustomerName()));

        TableColumn<SupportTicket, String> priorityColumn = new TableColumn<>("Priority");
        priorityColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPriority()));

        TableColumn<SupportTicket, LocalDate> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCreatedAt()));

        TableColumn<SupportTicket, Boolean> urgentColumn = new TableColumn<>("Urgent");
        urgentColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().isUrgent()));

        TableColumn<SupportTicket, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getStatus()));

        ticketTable.getColumns().addAll(
                idColumn,
                titleColumn,
                customerColumn,
                priorityColumn,
                dateColumn,
                urgentColumn,
                statusColumn
        );
        ticketTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        return ticketTable;
    }

    private VBox buildForm() {
        descriptionArea.setPrefRowCount(6);
        priorityBox.getSelectionModel().select("Medium");
        statusBox.getSelectionModel().select("Open");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Title"), titleField);
        form.addRow(1, new Label("Customer"), customerField);
        form.addRow(2, new Label("Priority"), priorityBox);
        form.addRow(3, new Label("Status"), statusBox);
        form.addRow(4, new Label("Date"), datePicker);
        form.addRow(5, new Label("Description"), descriptionArea);
        form.addRow(6, new Label("Flag"), urgentCheck);

        GridPane.setHgrow(titleField, Priority.ALWAYS);
        GridPane.setHgrow(customerField, Priority.ALWAYS);
        GridPane.setHgrow(priorityBox, Priority.ALWAYS);
        GridPane.setHgrow(statusBox, Priority.ALWAYS);
        GridPane.setHgrow(datePicker, Priority.ALWAYS);
        GridPane.setHgrow(descriptionArea, Priority.ALWAYS);

        return new VBox(8, new Label("Ticket Form"), form);
    }

    private void handleAdd() {
        try {
            SupportTicket ticket = buildTicketFromForm(0L);
            SupportTicket created = service.createTicket(ticket);
            applySearch();
            clearFormAndSelection();
            statusLabel.setText("Created ticket #" + created.getId());
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void handleUpdate() {
        SupportTicket selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a ticket to update");
            return;
        }

        try {
            SupportTicket updated = buildTicketFromForm(selected.getId());
            service.updateTicket(updated);
            applySearch();
            table.getSelectionModel().select(findVisibleTicketById(selected.getId()));
            statusLabel.setText("Updated ticket #" + selected.getId());
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void handleDelete() {
        SupportTicket selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a ticket to delete");
            return;
        }

        service.deleteTicket(selected.getId());
        applySearch();
        clearFormAndSelection();
        statusLabel.setText("Deleted ticket #" + selected.getId());
    }

    private void handleExport() {
        try {
            TicketExporter.exportToCsv(service.getTickets(), "exports/tickets_export.csv");
            statusLabel.setText("CSV exported to exports/tickets_export.csv");
        } catch (RuntimeException e) {
            statusLabel.setText("Export failed: " + e.getMessage());
        }
    }

    private SupportTicket buildTicketFromForm(long id) {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String customer = customerField.getText() == null ? "" : customerField.getText().trim();
        String priority = priorityBox.getValue();
        String status = statusBox.getValue();
        LocalDate createdAt = datePicker.getValue();
        String description = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();

        if (title.isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (priority == null || priority.isBlank()) {
            throw new IllegalArgumentException("Priority is required");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Date is required");
        }
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }

        return new SupportTicket(id, title, customer, priority, createdAt, description, urgentCheck.isSelected(), status);
    }

    private void populateForm(SupportTicket ticket) {
        titleField.setText(ticket.getTitle());
        customerField.setText(ticket.getCustomerName());
        priorityBox.setValue(ticket.getPriority());
        statusBox.setValue(ticket.getStatus());
        datePicker.setValue(ticket.getCreatedAt());
        descriptionArea.setText(ticket.getDescription());
        urgentCheck.setSelected(ticket.isUrgent());
    }

    private void clearFormAndSelection() {
        titleField.clear();
        customerField.clear();
        priorityBox.getSelectionModel().select("Medium");
        statusBox.getSelectionModel().select("Open");
        datePicker.setValue(LocalDate.now());
        descriptionArea.clear();
        urgentCheck.setSelected(false);
        table.getSelectionModel().clearSelection();
        statusLabel.setText("Form reset");
    }

    private void applySearch() {
        String keyword = searchField.getText();
        if (keyword == null || keyword.isBlank()) {
            table.setItems(service.getTickets());
            return;
        }

        table.setItems(FXCollections.observableArrayList(service.search(keyword)));
    }

    private SupportTicket findVisibleTicketById(long id) {
        for (SupportTicket ticket : table.getItems()) {
            if (ticket.getId() == id) {
                return ticket;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
