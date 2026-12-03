package dev.gost;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class App extends Application {

    private Stage stage;
    private GostKeyPair keyPair;

    private File messageFile;
    private File verifyFile;

    private final Label fileLabel = new Label("Файл: не выбран");
    private final TextArea messageArea = new TextArea();
    private final TextField secretField = new TextField();
    private final TextField publicField = new TextField();
    private final TextField signatureField = new TextField();
    private final Label signStatusLabel = new Label();

    private final Label verifyFileLabel = new Label("Файл: не выбран");
    private final TextArea verifyArea = new TextArea();
    private final TextField verifyPublicField = new TextField();
    private final TextField verifySignatureField = new TextField();
    private final Label resultLabel = new Label("Здесь появится результат");

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        Tab signTab = new Tab("Подписание", buildSignPane());
        signTab.setClosable(false);
        Tab verifyTab = new Tab("Проверка", buildVerifyPane());
        verifyTab.setClosable(false);
        TabPane tabs = new TabPane(signTab, verifyTab);
        stage.setTitle("GOST Р 34.10-2018");
        stage.setScene(new Scene(tabs, 640, 520));
        stage.show();
    }

    private VBox buildSignPane() {
        Label messageLabel = new Label("Текст документа:");
        Button chooseButton = new Button("Выбрать файл…");
        Button generateButton = new Button("Сгенерировать ключи");
        Button signButton = new Button("Подписать");
        Button saveSignatureButton = new Button("Сохранить подпись…");
        Button saveKeyButton = new Button("Сохранить ключ…");

        chooseButton.setOnAction(e -> {
            File chosen = chooseOpenFile("Выберите документ", null, null);
            if (chosen != null) {
                messageFile = chosen;
                fileLabel.setText("Файл: " + chosen.getPath());
            }
        });

        generateButton.setOnAction(e -> {
            keyPair = GostParams.SIGNER.generateKeyPair();
            secretField.setText(toPaddedHex(keyPair.secretKey()));
            publicField.setText(keyPair.publicKey().toHexPair());
        });

        signButton.setOnAction(e -> {
            if (keyPair == null) {
                signatureField.setText("Сначала сгенерируй ключи!");
                return;
            }
            try {
                GostSignature signature;
                if (messageFile != null) {
                    signature = GostParams.SIGNER.sign(
                            Files.readAllBytes(messageFile.toPath()), keyPair.secretKey());
                } else {
                    signature = GostParams.SIGNER.signMessage(
                            messageArea.getText(), keyPair.secretKey());
                }
                signatureField.setText(signature.toHex());
            } catch (IOException ex) {
                signatureField.setText("Не удалось прочитать файл: " + ex.getMessage());
            }
        });

        saveSignatureButton.setOnAction(e -> {
            String status = saveToFile("Сохранить подпись", "Подпись (*.sig)", "*.sig",
                    signatureField.getText());
            signStatusLabel.setText(status == null ? "" : status);
        });

        saveKeyButton.setOnAction(e -> {
            String status = saveToFile("Сохранить открытый ключ", "Ключ (*.pub)", "*.pub",
                    publicField.getText());
            signStatusLabel.setText(status == null ? "" : status);
        });

        VBox pane = new VBox(8,
                fileLabel, chooseButton,
                messageLabel, messageArea,
                new HBox(8, generateButton, signButton),
                new HBox(8, saveSignatureButton, saveKeyButton),
                new Label("Секретный ключ d:"), secretField,
                new Label("Открытый ключ Q (x и y через пробел):"), publicField,
                new Label("Подпись (r и s, 128 hex-символов):"), signatureField,
                signStatusLabel);
        pane.setPadding(new Insets(12));
        return pane;
    }

    private VBox buildVerifyPane() {
        Label messageLabel = new Label("Текст документа:");
        Button chooseVerifyButton = new Button("Выбрать файл…");
        Button loadSignatureButton = new Button("Загрузить подпись…");
        Button loadKeyButton = new Button("Загрузить ключ…");
        Button verifyButton = new Button("Проверить");

        chooseVerifyButton.setOnAction(e -> {
            File chosen = chooseOpenFile("Выберите документ", null, null);
            if (chosen != null) {
                verifyFile = chosen;
                verifyFileLabel.setText("Файл: " + chosen.getPath());
            }
        });

        loadSignatureButton.setOnAction(e -> {
            File file = chooseOpenFile("Загрузить подпись", "Подпись (*.sig)", "*.sig");
            if (file != null) {
                try {
                    verifySignatureField.setText(
                            Files.readString(file.toPath(), StandardCharsets.UTF_8).trim());
                } catch (IOException ex) {
                    resultLabel.setText("Не удалось прочитать файл: " + ex.getMessage());
                    resultLabel.setTextFill(Color.RED);
                }
            }
        });

        loadKeyButton.setOnAction(e -> {
            File file = chooseOpenFile("Загрузить ключ", "Ключ (*.pub)", "*.pub");
            if (file != null) {
                try {
                    verifyPublicField.setText(
                            Files.readString(file.toPath(), StandardCharsets.UTF_8).trim());
                } catch (IOException ex) {
                    resultLabel.setText("Не удалось прочитать файл: " + ex.getMessage());
                    resultLabel.setTextFill(Color.RED);
                }
            }
        });

        verifyButton.setOnAction(e -> {
            try {
                ECPoint publicKey = ECPoint.fromHexPair(verifyPublicField.getText());
                GostSignature signature = GostSignature.fromHex(verifySignatureField.getText());
                boolean valid;
                if (verifyFile != null) {
                    valid = GostParams.SIGNER.verify(
                            Files.readAllBytes(verifyFile.toPath()), signature, publicKey);
                } else {
                    valid = GostParams.SIGNER.verifyMessage(
                            verifyArea.getText(), signature, publicKey);
                }
                if (valid) {
                    resultLabel.setText("ПОДПИСЬ ПОДТВЕРЖДЕНА");
                    resultLabel.setTextFill(Color.GREEN);
                } else {
                    resultLabel.setText("ПОДПИСЬ НЕ ПОДТВЕРЖДЕНА");
                    resultLabel.setTextFill(Color.RED);
                }
            } catch (IOException ex) {
                resultLabel.setText("Не удалось прочитать файл: " + ex.getMessage());
                resultLabel.setTextFill(Color.RED);
            } catch (IllegalArgumentException ex) {
                resultLabel.setText("Ошибка формата: " + ex.getMessage());
                resultLabel.setTextFill(Color.RED);
            }
        });

        VBox pane = new VBox(8,
                verifyFileLabel, chooseVerifyButton,
                messageLabel, verifyArea,
                new HBox(8, loadSignatureButton, loadKeyButton),
                new Label("Открытый ключ Q (x и y через пробел):"), verifyPublicField,
                new Label("Подпись (128 hex-символов):"), verifySignatureField,
                verifyButton, resultLabel);
        pane.setPadding(new Insets(12));
        return pane;
    }

    public static void main(String[] args) {
        launch(args);
    }

    private File chooseOpenFile(String title, String filterName, String pattern) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        if (filterName != null) {
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(filterName, pattern));
        }
        return chooser.showOpenDialog(stage);
    }

    private String saveToFile(String title, String filterName, String pattern, String content) {
        if (content == null || content.isBlank()) {
            return "Нечего сохранять";
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, pattern));
        File target = chooser.showSaveDialog(stage);
        if (target == null) {
            return null;
        }
        try {
            Files.writeString(target.toPath(), content, StandardCharsets.UTF_8);
            return "Сохранено: " + target.getName();
        } catch (IOException ex) {
            return "Не удалось сохранить: " + ex.getMessage();
        }
    }

    private static String toPaddedHex(BigInteger n) {
        String hex = n.toString(16).toUpperCase();
        return "0".repeat(64 - hex.length()) + hex;
    }
}