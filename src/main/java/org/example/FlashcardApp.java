package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int index = 0;
    private boolean showingQuestion = true;

    @Override
    public void start(Stage stage) {

        Label indexLabel = new Label();
        Label cardLabel = new Label();

        indexLabel.setFont(Font.font(14));
        cardLabel.setFont(Font.font(20));
        cardLabel.setWrapText(true);

        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setMaxWidth(400);

        Button flipBtn = new Button("Flip");
        Button nextBtn = new Button("Next");
        Button prevBtn = new Button("Previous");

        loadCards(stage, indexLabel, cardLabel);

        flipBtn.setOnAction(e -> {
            if (cards.isEmpty()) return;

            String[] card = cards.get(index);

            if (showingQuestion) {
                cardLabel.setText(card[1]);
                cardLabel.setStyle("-fx-background-color: lightgreen;");
            } else {
                cardLabel.setText(card[0]);
                cardLabel.setStyle("-fx-background-color: lightblue;");
            }

            showingQuestion = !showingQuestion;
        });

        nextBtn.setOnAction(e -> {
            if (cards.isEmpty()) return;

            index = (index + 1) % cards.size();
            showingQuestion = true;

            updateCard(indexLabel, cardLabel);
        });

        prevBtn.setOnAction(e -> {
            if (cards.isEmpty()) return;

            index = (index - 1 + cards.size()) % cards.size();
            showingQuestion = true;

            updateCard(indexLabel, cardLabel);
        });

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(indexLabel, cardLabel, flipBtn, nextBtn, prevBtn);

        Scene scene = new Scene(root, 480, 300);

        stage.setTitle("Flashcard App");
        stage.setScene(scene);
        stage.show();
    }

    private void loadCards(Stage stage, Label indexLabel, Label cardLabel) {
        try {
            BufferedReader br = new BufferedReader(new FileReader("cards.txt"));
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    cards.add(parts);
                }
            }

            br.close();

        } catch (IOException e) {
            showError(stage);
            return;
        }

        if (cards.isEmpty()) {
            showError(stage);
            return;
        }

        updateCard(indexLabel, cardLabel);
    }

    private void updateCard(Label indexLabel, Label cardLabel) {
        String[] card = cards.get(index);

        indexLabel.setText("Card " + (index + 1) + " / " + cards.size());

        cardLabel.setText(card[0]);
        cardLabel.setStyle("-fx-background-color: lightblue;");

        showingQuestion = true;
    }

    private void showError(Stage stage) {
        Label error = new Label(
                "No cards found. Add cards to cards.txt and restart."
        );

        VBox box = new VBox(error);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        Scene scene = new Scene(box, 480, 300);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
