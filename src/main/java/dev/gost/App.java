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
import javafx.stage.Stage;

import java.math.BigInteger;

public class App extends Application {

    private GostKeyPair keyPair;

    private final TextArea messageArea = new TextArea();
    private final TextField secretField = new TextField();
    private final TextField publicField = new TextField();
    private final TextField signatureField = new TextField();

    private final TextArea verifyArea = new TextArea();
    private final TextField verifyPublicField = new TextField();
    private final TextField verifySignatureField = new TextField();
    private final Label resultLabel = new Label("Здесь появится результат");

    @Override
    public void start(Stage stage) {
        Tab signTab = new Tab("Подписание", buildSignPane());
        signTab.setClosable(false);
        Tab verifyTab = new Tab("Проверка", buildVerifyPane());
        verifyTab.setClosable(false);
        TabPane tabs = new TabPane(signTab, verifyTab);
        stage.setTitle("GOST Р 34.10-2018");
        stage.setScene(new Scene(tabs, 640, 480));
        stage.show();
    }

    private VBox buildSignPane() {
        Label messageLabel = new Label("Текст документа:");
        Button generateButton = new Button("Сгенерировать ключи");
        Button signButton = new Button("Подписать");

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
            GostSignature signature =
                    GostParams.SIGNER.signMessage(messageArea.getText(), keyPair.secretKey());
            signatureField.setText(signature.toHex());
        });

        VBox pane = new VBox(8,
                messageLabel, messageArea,
                new HBox(8, generateButton, signButton),
                new Label("Секретный ключ d:"), secretField,
                new Label("Открытый ключ Q (x и y через пробел):"), publicField,
                new Label("Подпись (r и s, 128 hex-символов):"), signatureField);
        pane.setPadding(new Insets(12));
        return pane;
    }

    private VBox buildVerifyPane() {
        Label messageLabel = new Label("Текст документа:");
        Button verifyButton = new Button("Проверить");

        verifyButton.setOnAction(e -> {
            try {
                ECPoint publicKey = ECPoint.fromHexPair(verifyPublicField.getText());
                GostSignature signature = GostSignature.fromHex(verifySignatureField.getText());
                boolean valid = GostParams.SIGNER.verifyMessage(
                        verifyArea.getText(), signature, publicKey);
                if (valid) {
                    resultLabel.setText("ПОДПИСЬ ПОДТВЕРЖДЕНА");
                    resultLabel.setTextFill(Color.GREEN);
                } else {
                    resultLabel.setText("ПОДПИСЬ НЕ ПОДТВЕРЖДЕНА");
                    resultLabel.setTextFill(Color.RED);
                }
            } catch (IllegalArgumentException ex) {
                resultLabel.setText("Ошибка формата: " + ex.getMessage());
                resultLabel.setTextFill(Color.RED);
            }
        });

        VBox pane = new VBox(8,
                messageLabel, verifyArea,
                new Label("Открытый ключ Q (x и y через пробел):"), verifyPublicField,
                new Label("Подпись (128 hex-символов):"), verifySignatureField,
                verifyButton, resultLabel);
        pane.setPadding(new Insets(12));
        return pane;
    }

    public static void main(String[] args) {
        launch(args);
    }

    private static String toPaddedHex(BigInteger n) {
        String hex = n.toString(16).toUpperCase();
        return "0".repeat(64 - hex.length()) + hex;
    }
}