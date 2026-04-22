package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;

    @Override
    public void start(Stage stage) {

        TextField minutesField = new TextField();
        minutesField.setPromptText("Enter minutes");

        Label errorLabel = new Label();

        Label timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        Button startButton = new Button("Start");
        Button pauseButton = new Button("Pause / Resume");
        Button resetButton = new Button("Reset");

        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.setAutoReverse(true);


        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {

                    if (remainingSeconds > 0) {
                        remainingSeconds--;
                        updateTimeLabel(timeLabel);
                    }

                    if (remainingSeconds == 0) {
                        timeline.stop();

                        timeLabel.setTextFill(Color.RED);
                        fade.play();
                    }
                })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);

        startButton.setOnAction(e -> {
            try {
                int minutes = Integer.parseInt(minutesField.getText().trim());

                if (minutes <= 0) {
                    errorLabel.setText("Enter a number greater than 0");
                    return;
                }

                fade.stop();
                timeLabel.setOpacity(1.0);
                timeLabel.setTextFill(Color.BLACK);

                remainingSeconds = minutes * 60;
                updateTimeLabel(timeLabel);

                errorLabel.setText("");

                timeline.stop();
                timeline.play();

            } catch (NumberFormatException ex) {
                errorLabel.setText("Invalid input!");
            }
        });

        pauseButton.setOnAction(e -> {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
            } else if (timeline.getStatus() == Animation.Status.PAUSED) {
                timeline.play();
            }
        });

        resetButton.setOnAction(e -> {
            timeline.stop();
            fade.stop();

            remainingSeconds = 0;

            timeLabel.setText("00:00");
            timeLabel.setOpacity(1.0);
            timeLabel.setTextFill(Color.BLACK);

            errorLabel.setText("");
            minutesField.clear();
        });

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                minutesField,
                errorLabel,
                timeLabel,
                startButton,
                pauseButton,
                resetButton
        );

        Scene scene = new Scene(root, 340, 260);

        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void updateTimeLabel(Label timeLabel) {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;

        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    public static void main(String[] args) {
        launch();
    }
}