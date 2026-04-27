package com.agency.ui;

import com.agency.data.ClientData;
import com.agency.data.TripData;
import com.agency.model.Client;
import com.agency.model.Trip;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TripScreen {

    private static final int PAGE_SIZE = 8;
    private static int currentPage = 0;

    public static VBox getView() {
        VBox root = new VBox(20);
        root.getStyleClass().add("client-root");
        showTripList(root);
        return root;
    }

    public static VBox getAddTripViewDirect() {
        VBox root = new VBox(22);
        root.getStyleClass().add("client-root");
        showTripForm(root, null);
        return root;
    }

    private static void showTripList(VBox root) {
        root.getChildren().clear();

        Label title = new Label("Trips");
        title.getStyleClass().add("client-title");

        DatePicker dateFilter = new DatePicker();
        dateFilter.setPromptText("Filter by date");
        dateFilter.getStyleClass().add("client-search");
        dateFilter.setPrefWidth(180);

        Button clearFilter = new Button("Clear");
        clearFilter.getStyleClass().add("back-btn");

        Button addBtn = new Button("+ Add New Trip");
        addBtn.getStyleClass().add("client-add-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, title, spacer, dateFilter, clearFilter, addBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Search trips...");
        search.getStyleClass().add("client-search");

        TableView<Trip> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(430);

        TableColumn<Trip, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(TripData.trips.indexOf(data.getValue()) + 1)
                )
        );
        idCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Trip, String> clientCol = col("Client", "clientName");
        TableColumn<Trip, String> destCol = col("Destination", "destination");
        TableColumn<Trip, String> dateCol = col("Date", "date");
        TableColumn<Trip, String> typeCol = col("Type", "type");
        TableColumn<Trip, String> statusCol = col("Status", "status");
        TableColumn<Trip, String> airlineCol = col("Airline", "airlineName");

        TableColumn<Trip, String> purchaseCol = new TableColumn<>("Purchase");
        purchaseCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getPurchaseValue())
                )
        );
        purchaseCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Trip, String> sellCol = new TableColumn<>("Sell");
        sellCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getSellValue())
                )
        );
        sellCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Trip, String> profitCol = new TableColumn<>("Profit");
        profitCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getProfit())
                )
        );
        profitCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Trip, Void> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellFactory(param -> new TableCell<>() {
            private final Button view = new Button("View");

            {
                view.getStyleClass().add("view-details-btn");
                view.setOnAction(e -> {
                    Trip trip = getTableView().getItems().get(getIndex());
                    showTripDetailsScreen(root, trip);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : view);
                setAlignment(Pos.CENTER);
            }
        });

        TableColumn<Trip, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button edit = new Button("✎");
            private final Button delete = new Button("🗑");
            private final HBox box = new HBox(8, edit, delete);

            {
                edit.getStyleClass().add("edit-btn");
                delete.getStyleClass().add("delete-btn");
                box.setAlignment(Pos.CENTER);

                edit.setOnAction(e -> {
                    Trip trip = getTableView().getItems().get(getIndex());
                    showTripForm(root, trip);
                });

                delete.setOnAction(e -> {
                    Trip trip = getTableView().getItems().get(getIndex());
                    TripData.trips.remove(trip);
                    showTripList(root);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
                setAlignment(Pos.CENTER);
            }
        });

        table.getColumns().addAll(
                idCol, clientCol, destCol, dateCol, typeCol, statusCol,
                airlineCol, purchaseCol, sellCol, profitCol, detailsCol, actionsCol
        );

        Button prev = new Button("‹ Prev");
        Button next = new Button("Next ›");
        Label pageInfo = new Label();

        prev.getStyleClass().add("back-btn");
        next.getStyleClass().add("back-btn");

        HBox pagination = new HBox(12, prev, pageInfo, next);
        pagination.setAlignment(Pos.CENTER_RIGHT);

        Runnable refresh = () -> {
            List<Trip> filtered = getFilteredTrips(search.getText(), dateFilter.getValue());

            int pageCount = Math.max(1, (int) Math.ceil((double) filtered.size() / PAGE_SIZE));

            if (currentPage >= pageCount) currentPage = pageCount - 1;
            if (currentPage < 0) currentPage = 0;

            int from = currentPage * PAGE_SIZE;
            int to = Math.min(from + PAGE_SIZE, filtered.size());

            table.setItems(FXCollections.observableArrayList(filtered.subList(from, to)));

            pageInfo.setText("Page " + (currentPage + 1) + " of " + pageCount);
            prev.setDisable(currentPage == 0);
            next.setDisable(currentPage >= pageCount - 1);
        };

        search.textProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = 0;
            refresh.run();
        });

        dateFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = 0;
            refresh.run();
        });

        clearFilter.setOnAction(e -> {
            dateFilter.setValue(null);
            currentPage = 0;
            refresh.run();
        });

        prev.setOnAction(e -> {
            currentPage--;
            refresh.run();
        });

        next.setOnAction(e -> {
            currentPage++;
            refresh.run();
        });

        refresh.run();

        VBox panel = new VBox(14, table, pagination);
        panel.getStyleClass().add("panel");

        addBtn.setOnAction(e -> showTripForm(root, null));

        root.getChildren().addAll(header, search, panel);
    }

    private static TableColumn<Trip, String> col(String title, String property) {
        TableColumn<Trip, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setStyle("-fx-alignment: CENTER;");
        return col;
    }

    private static List<Trip> getFilteredTrips(String text, LocalDate selectedDate) {
        String keyword = text == null ? "" : text.toLowerCase().trim();
        String date = selectedDate == null ? "" : selectedDate.toString();

        return TripData.trips.stream()
                .filter(t -> t.getDate() != null && !t.getDate().isEmpty())
                .filter(t -> keyword.isEmpty()
                        || t.getClientName().toLowerCase().contains(keyword)
                        || t.getDestination().toLowerCase().contains(keyword)
                        || t.getDate().toLowerCase().contains(keyword)
                        || t.getType().toLowerCase().contains(keyword)
                        || t.getStatus().toLowerCase().contains(keyword)
                        || t.getAirlineName().toLowerCase().contains(keyword))
                .filter(t -> date.isEmpty() || t.getDate().equals(date))
                .sorted(Comparator.comparing(t -> LocalDate.parse(t.getDate())))
                .collect(Collectors.toList());
    }
    public static void showTripDetailsScreen(VBox root, Trip trip) {
        root.getChildren().clear();

        Client client = getClientById(trip.getClientId());

        Button backBtn = new Button("← Back");
        backBtn.getStyleClass().add("back-btn");

        Label title = new Label("Trip Details");
        title.getStyleClass().add("client-title");

        HBox header = new HBox(14, backBtn, title);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14);
        card.getStyleClass().add("panel");

        Label section1 = new Label("Client Details");
        section1.getStyleClass().add("section-title");

        Label clientInfo = new Label(
                client == null ? "Client not found" :
                        "Name: " + client.getName() +
                        "\nPhone: " + client.getPhone() +
                        "\nEmail: " + client.getEmail() +
                        "\nCity: " + client.getCity()
        );

        Label section2 = new Label("Trip Details");
        section2.getStyleClass().add("section-title");

        Label tripInfo = new Label(
                "Destination: " + trip.getDestination() +
                        "\nDate: " + trip.getDate() +
                        "\nType: " + trip.getType() +
                        "\nStatus: " + trip.getStatus() +
                        "\nAirline: " + trip.getAirlineName()
        );

        Label section3 = new Label("Payment Details");
        section3.getStyleClass().add("section-title");

        Label paymentInfo = new Label(
                "Purchase: " + trip.getPurchaseValue() +
                        "\nSell: " + trip.getSellValue() +
                        "\nProfit: " + trip.getProfit()
        );

        Label section4 = new Label("Documents");
        section4.getStyleClass().add("section-title");

        Label docs = new Label("No documents uploaded yet");

        card.getChildren().addAll(
                section1, clientInfo,
                section2, tripInfo,
                section3, paymentInfo,
                section4, docs
        );

        backBtn.setOnAction(e -> showTripList(root));

        root.getChildren().addAll(header, card);
    }
    private static Client getClientById(int clientId) {
        int index = clientId - 1;
        if (index >= 0 && index < ClientData.clients.size()) {
            return ClientData.clients.get(index);
        }
        return null;
    }

    private static void showTripForm(VBox root, Trip editTrip) {
        root.getChildren().clear();

        boolean isEdit = editTrip != null;

        Button backBtn = new Button("← Back");
        backBtn.getStyleClass().add("back-btn");

        Label title = new Label(isEdit ? "Edit Trip" : "Add New Trip");
        title.getStyleClass().add("client-title");

        HBox header = new HBox(14, backBtn, title);
        header.setAlignment(Pos.CENTER_LEFT);

        GridPane form = new GridPane();
        form.setHgap(20);
        form.setVgap(18);
        form.getStyleClass().add("client-form-card");

        ComboBox<String> clientBox = new ComboBox<>();
        clientBox.getStyleClass().add("client-input");
        clientBox.setPromptText("Select Client ID");

        TextField clientName = input("Client name");
        TextField clientPhone = input("Client phone");
        TextField clientEmail = input("Client email");
        TextField clientCity = input("Client city");

        clientName.setEditable(false);
        clientPhone.setEditable(false);
        clientEmail.setEditable(false);
        clientCity.setEditable(false);

        for (int i = 0; i < ClientData.clients.size(); i++) {
            Client c = ClientData.clients.get(i);
            clientBox.getItems().add((i + 1) + " - " + c.getName() + " - " + c.getPhone());
        }

        clientBox.setOnAction(e -> {
            if (clientBox.getValue() == null) return;

            int clientId = Integer.parseInt(clientBox.getValue().split(" - ")[0]);
            Client c = ClientData.clients.get(clientId - 1);

            clientName.setText(c.getName());
            clientPhone.setText(c.getPhone());
            clientEmail.setText(c.getEmail());
            clientCity.setText(c.getCity());
        });

        TextField destination = input("Enter destination");

        DatePicker date = new DatePicker();
        date.getStyleClass().add("client-input");
        date.setPromptText("Select date");

        TextField type = input("Leisure / Business / Honeymoon");

        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("Confirmed", "Pending");
        status.setPromptText("Select status");
        status.getStyleClass().add("client-input");

        TextField airline = input("Enter airline name");
        TextField purchase = input("Enter purchase value");
        TextField sell = input("Enter sell value");

        if (isEdit) {
            clientBox.setValue(editTrip.getClientId() + " - " + editTrip.getClientName());
            clientName.setText(editTrip.getClientName());

            Client client = getClientById(editTrip.getClientId());
            if (client != null) {
                clientPhone.setText(client.getPhone());
                clientEmail.setText(client.getEmail());
                clientCity.setText(client.getCity());
            }

            destination.setText(editTrip.getDestination());

            if (editTrip.getDate() != null && !editTrip.getDate().isEmpty()) {
                date.setValue(LocalDate.parse(editTrip.getDate()));
            }

            type.setText(editTrip.getType());
            status.setValue(editTrip.getStatus());
            airline.setText(editTrip.getAirlineName());
            purchase.setText(String.valueOf(editTrip.getPurchaseValue()));
            sell.setText(String.valueOf(editTrip.getSellValue()));
        }

        form.add(label("Client ID"), 0, 0);
        form.add(clientBox, 0, 1);
        form.add(label("Client Name"), 1, 0);
        form.add(clientName, 1, 1);
        form.add(label("Phone"), 0, 2);
        form.add(clientPhone, 0, 3);
        form.add(label("Email"), 1, 2);
        form.add(clientEmail, 1, 3);
        form.add(label("City"), 0, 4);
        form.add(clientCity, 0, 5);
        form.add(label("Destination"), 1, 4);
        form.add(destination, 1, 5);
        form.add(label("Date"), 0, 6);
        form.add(date, 0, 7);
        form.add(label("Trip Type"), 1, 6);
        form.add(type, 1, 7);
        form.add(label("Status"), 0, 8);
        form.add(status, 0, 9);
        form.add(label("Airline Name"), 1, 8);
        form.add(airline, 1, 9);
        form.add(label("Purchase Value"), 0, 10);
        form.add(purchase, 0, 11);
        form.add(label("Sell Value"), 1, 10);
        form.add(sell, 1, 11);

        Button save = new Button(isEdit ? "Update Trip" : "Save Trip");
        save.getStyleClass().add("client-add-btn");

        save.setOnAction(e -> {
            if (clientBox.getValue() == null) {
                alert("Please select a client");
                return;
            }

            if (destination.getText().isEmpty()) {
                alert("Destination is required");
                return;
            }

            if (date.getValue() == null) {
                alert("Please select trip date");
                return;
            }

            if (status.getValue() == null) {
                alert("Please select status");
                return;
            }

            int clientId = Integer.parseInt(clientBox.getValue().split(" - ")[0]);

            Trip newTrip = new Trip(
                    clientId,
                    clientName.getText(),
                    destination.getText(),
                    date.getValue().toString(),
                    type.getText(),
                    status.getValue(),
                    parseAmount(purchase.getText()),
                    parseAmount(sell.getText()),
                    airline.getText()
            );

            if (isEdit) {
                int index = TripData.trips.indexOf(editTrip);
                TripData.trips.set(index, newTrip);
            } else {
                TripData.trips.add(newTrip);
            }

            showTripList(root);
        });

        backBtn.setOnAction(e -> showTripList(root));

        root.getChildren().addAll(header, form, save);
    }

    private static double parseAmount(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static void alert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(msg);
        alert.show();
    }

    private static TextField input(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("client-input");
        return field;
    }

    private static Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        return label;
    }
}