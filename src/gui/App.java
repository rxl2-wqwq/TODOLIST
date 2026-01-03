package gui;

import controller.taskManager;
import utils.taskFormatter;
import model.task;
import storage.taskStorage;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.LocalDate;

public class App extends Application {
    private taskManager manager = new taskManager();
    private ListView<task> listView = new ListView<>();

    private TextField inputNama = new TextField();
    private DatePicker inputDeadline = new DatePicker();
    private Label jamLabel = new Label();

    private ComboBox<Integer> inputJam = new ComboBox<>();
    private ComboBox<Integer> inputMenit = new ComboBox<>();

    @Override
    public void start(Stage stage) {
        stage.setTitle("To Do List - JavaFX");

        listView.setCellFactory(lv -> new ListCell<>(){
            @Override
            protected void updateItem(task t, boolean empty) {
                super.updateItem(t, empty);

                if(empty || t == null) {
                    setText(null);
                    setStyle("");
                    return;
                }

                setText(taskFormatter.format(t));
                setStyle("");

                if(t.isSelesai()) {
                    setStyle("-fx-text-fill: gray; -fx-strikethrough: true;");
                    return;
                }

                if(t.getDeadline() != null) {  
                    LocalDateTime now = LocalDateTime.now();
                    // < 24hours
                    if(java.time.Duration.between(now, t.getDeadline()).toHours() < 24) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if(t.getDeadline().toLocalDate().equals(LocalDate.now())) {   //today
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    }


                }
            }
        });

        // INPUT PANEL
        VBox inputBox = new VBox(10);
        inputBox.setPadding(new Insets(10));

        inputNama.setPromptText("Nama Tugas");
        inputDeadline.setPromptText("Deadline");

        Button btnTambah = new Button("Tambah");

        HBox waktuBox = new HBox(10, inputJam, inputMenit);
        waktuBox.setAlignment(Pos.CENTER_LEFT);

        inputBox.getChildren().addAll(
                new Label("Nama Tugas:"), inputNama,
                new Label("Deadline:"), inputDeadline,
                waktuBox,
                btnTambah);

        jamLabel.setStyle("""
                    -fx-font-size: 20px;
                    -fx-font-weight: bold;
                    -fx-text-fill: #2c3e50;
                """);

        listView.setStyle("""
                -fx-font-size: 14px;
                """);

        jamLabel.setPadding(new Insets(5));
        jamRealtime();

        VBox header = new VBox(5);
        header.setPadding(new Insets(10));
        header.getChildren().addAll(jamLabel, inputBox);

        HBox aksiBox = new HBox(10);
        aksiBox.setPadding(new Insets(10));
        aksiBox.setAlignment(Pos.CENTER);

        Button btnSelesai = new Button("Tandai Selesai");
        Button btnHapus = new Button("Hapus");

        aksiBox.getChildren().addAll(btnSelesai, btnHapus);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(listView);
        root.setBottom(aksiBox);

        btnTambah.setOnAction(e -> tambah());
        btnHapus.setOnAction(e -> hapus());
        btnSelesai.setOnAction(e -> tandaiSelesai());

        stage.setScene(new Scene(root, 400, 500));
        stage.show();

        for (int i = 0; i < 24; i++) {
            inputJam.getItems().add(i);
        }

        for (int i = 0; i < 60; i++) {
            inputMenit.getItems().add(i);
        }

        inputJam.setPromptText("Hours");
        inputMenit.setPromptText("Minutes");
        inputJam.setPrefWidth(80);
        inputMenit.setPrefWidth(80);

        inputJam.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? "Hours" : String.format("%02d", item));
            }
        });
        inputMenit.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? "Minutes" : String.format("%02d", item));
            }
        });

        inputJam.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%02d", item));
            }
        });
        inputMenit.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%02d", item));
            }
        });

        inputJam.setDisable(true);
        inputMenit.setDisable(true);

        inputDeadline.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean disable = (newVal == null);
            inputJam.setDisable(disable);
            inputMenit.setDisable(disable);

            if (disable) {
                inputJam.setValue(null);
                inputMenit.setValue(null);
            }
        });

        manager.setDaftarTugas(new ArrayList<>(taskStorage.load("tugas.txt")));
        updateList();

        stage.setOnCloseRequest(e -> {
            taskStorage.save(manager.getSemuaTugas(), "tugas.txt");
        });
    }

    private void tambah() {
        String nama = inputNama.getText();

        if (nama.isEmpty()) {
            return;
        }
        LocalDateTime deadline = null;

        if (inputDeadline.getValue() != null) {
            int jam = (inputJam.getValue() != null) ? inputJam.getValue() : 0;
            int menit = (inputMenit.getValue() != null) ? inputMenit.getValue() : 0;

            deadline = LocalDateTime.of(
                    inputDeadline.getValue(),
                    LocalTime.of(jam, menit));

            if (deadline.isBefore(LocalDateTime.now())) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Deadline tidak valid");
                alert.setHeaderText(null);
                alert.setContentText("Deadline tidak boleh sebelum waktu saat ini");
                alert.showAndWait();
                return;
            }
        }

        manager.tambahTugas(nama, deadline);
        updateList();

        inputNama.clear();
        inputDeadline.setValue(null);
        inputJam.setValue(null);
        inputMenit.setValue(null);

    }

    private void hapus() {
        int index = listView.getSelectionModel().getSelectedIndex();
        manager.hapusTugas(index);
        updateList();
    }

    private void tandaiSelesai() {
        int index = listView.getSelectionModel().getSelectedIndex();
        manager.tandaiSelesai(index);
        updateList();
    }

    private void updateList() {
        listView.getItems().clear();
        for (task t : manager.getSemuaTugas()) {
            listView.getItems().add(t);
        }
    }

    public void jamRealtime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> {
                    jamLabel.setText(LocalTime.now().format(formatter));
                }),
                new KeyFrame(Duration.seconds(1)));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}