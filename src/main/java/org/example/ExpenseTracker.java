package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;


public class ExpenseTracker extends Application {

    @Override
    public void start (Stage stage) {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        Label categoryLabel = new Label("Category");
        Label amountLabel = new Label("Amount");
        Label noteLabel = new Label("Note");

        TextField categoryField = new TextField();
        TextField amountField = new TextField();
        TextField noteField = new TextField();

        Label statusLabel = new Label();

        form.add(categoryLabel, 0, 0);
        form.add(categoryField, 1, 0);

        form.add(amountLabel, 0, 1);
        form.add(amountField, 1, 1);

        form.add(noteLabel, 0, 2);
        form.add(noteField, 1, 2);


        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefRowCount(10);

        Button addButton = new Button("Add Expense");
        addButton.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountText = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountText.isEmpty()) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Category and Amount are required!");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);

                BufferedWriter writer = new BufferedWriter(
                        new FileWriter("expenses.txt", true)
                );

                writer.write(category + "|" + amount + "|" + note);
                writer.newLine();
                writer.close();

                statusLabel.setTextFill(Color.GREEN);
                statusLabel.setText("Saved!");

            } catch (NumberFormatException ex) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Amount must be numeric!");
            } catch (IOException ex) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Error saving file!");
            }
        });


        Button showButton = new Button("Show Summary");
        showButton.setOnAction(e -> {
            summaryArea.clear();
            double total = 0;

            try {
                BufferedReader reader = new BufferedReader(
                        new FileReader("expenses.txt")
                );

                String line;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");

                    if (parts.length >= 3) {
                        String category = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts[2];

                        total += amount;

                        summaryArea.appendText(
                                String.format(
                                        "%s --- $%.2f (%s)\n",
                                        category, amount, note
                                )
                        );
                    }
                }

                reader.close();

                summaryArea.appendText(
                        String.format("\nTotal: $%.2f", total)
                );

            } catch (IOException ex) {
                summaryArea.setText("Could not read expenses.txt");
            }
        });


        Button clearButton = new Button("Clear Fields");
        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, showButton, clearButton);

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(form, buttonBox,statusLabel,summaryArea);

        Scene scene = new Scene(root, 460, 420);

        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}


