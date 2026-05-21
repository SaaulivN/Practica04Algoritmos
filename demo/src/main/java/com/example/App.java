package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private GameModel game;
    private Stage primaryStage;
    
    private GridPane boardGrid;
    private Label lblMatchesFound;
    private Label lblPendingMatches;
    
    private Node firstSelectedNode = null;
    private Button firstSelectedButton = null;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Práctica #4 - Number Match");
        showSetupScreen();
    }


    private void showSetupScreen() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);

        Label title = new Label("Configuración de Number Match");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox rowBox = new HBox(10);
        rowBox.setAlignment(Pos.CENTER);
        Label lblRows = new Label("Renglones (Mín. 4):");
        Spinner<Integer> spinnerRows = new Spinner<>(4, 20, 4);

        HBox colBox = new HBox(10);
        colBox.setAlignment(Pos.CENTER);
        Label lblCols = new Label("Columnas (Mín. 10):");
        Spinner<Integer> spinnerCols = new Spinner<>(10, 25, 10);

        rowBox.getChildren().addAll(lblRows, spinnerRows);
        colBox.getChildren().addAll(lblCols, spinnerCols);

        Button btnStart = new Button("Iniciar Juego");
        
        btnStart.setOnAction(e -> {
            int rows = spinnerRows.getValue();
            int cols = spinnerCols.getValue();
            game = new GameModel(rows, cols);
            showGameScreen();
        });

        layout.getChildren().addAll(title, rowBox, colBox, btnStart);

        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }


    private void showGameScreen() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        HBox topBar = new HBox(30);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER);

        lblMatchesFound = new Label("Concordancias encontradas: 0");
        lblPendingMatches = new Label("Concordancias pendientes: 0");

        topBar.getChildren().addAll(lblMatchesFound, lblPendingMatches);
        root.setTop(topBar);

        boardGrid = new GridPane();
        boardGrid.setHgap(5);
        boardGrid.setVgap(5);
        boardGrid.setAlignment(Pos.CENTER);

        ScrollPane scrollPane = new ScrollPane(boardGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-padding: 10;");
        root.setCenter(scrollPane);

        HBox bottomBar = new HBox(15);
        bottomBar.setPadding(new Insets(15, 0, 5, 0));
        bottomBar.setAlignment(Pos.CENTER);

        Button btnBack = new Button("Menu");
        Button btnHint = new Button("Pista");
        Button btnUndo = new Button("Deshacer");
        Button btnAddNumbers = new Button("Añadir");

        bottomBar.getChildren().addAll(btnBack, btnHint, btnUndo, btnAddNumbers);
        root.setBottom(bottomBar);

        btnBack.setOnAction(e -> showSetupScreen());
        
        btnUndo.setOnAction(e -> {
            if (game.undoLastMove()) {
                clearSelection();
                updateUI();
            }
        });

        btnHint.setOnAction(e -> {
            clearSelection();
            Node[] hint = game.getHint();
            if (hint != null) {
                highlightHint(hint[0], hint[1]);
            } else {
                showAlert("Sin pistas", "No quedan movimientos validos. Usa el boton Añadir");
            }
        });

        btnAddNumbers.setOnAction(e -> {
            clearSelection();
            game.addMoreNumbers();
            updateUI();
        });

        updateUI();

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
    }


    private void updateUI() {
        boardGrid.getChildren().clear();

        int cols = game.getColumns();
        ListaSimple allNodes = game.getAllNodes();
        int totalNodes = allNodes.deTamano();

        for (int i = 0; i < totalNodes; i++) {
            Node node = allNodes.obtener(i);
            int r = i / cols;
            int c = i % cols;

            Button btnCell = new Button();
            btnCell.setPrefSize(40, 40);
            btnCell.setMaxSize(40, 40);

            if (node.isActive()) {
                btnCell.setText(String.valueOf(node.getNumber()));
                btnCell.setStyle("-fx-font-weight: bold;");
                btnCell.setOnAction(e -> handleCellClick(node, btnCell));
            } else {
                btnCell.setText("");
                btnCell.setDisable(true);
            }

            boardGrid.add(btnCell, c, r);
        }

        lblMatchesFound.setText("Concordancias encontradas: " + game.getMatchesFound());
        lblPendingMatches.setText("Concordancias pendientes: " + game.getPendingMatchesCount());

        if (game.isGameOver()) {
            showAlert("Fin del Juego", "Ya no hay mas movimientos posibles o has vaciado el tablero.");
        }
    }


    private void handleCellClick(Node clickedNode, Button clickedButton) {
        if (firstSelectedNode == null) {
            firstSelectedNode = clickedNode;
            firstSelectedButton = clickedButton;
            clickedButton.setStyle("-fx-background-color: #3399ff; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            if (firstSelectedNode == clickedNode) {
                clearSelection();
                updateUI();
            } else {
                boolean success = game.tryMatch(firstSelectedNode, clickedNode);
                clearSelection();
                updateUI();
            }
        }
    }

    private void clearSelection() {
        firstSelectedNode = null;
        firstSelectedButton = null;
    }

    private void highlightHint(Node n1, Node n2) {
        updateUI(); 
        int cols = game.getColumns();
        int idx1 = game.getAllNodes().obtenerIndice(n1);
        int idx2 = game.getAllNodes().obtenerIndice(n2);

        javafx.scene.Node btn1 = getNodeFromGridPane(boardGrid, idx1 % cols, idx1 / cols);
        javafx.scene.Node btn2 = getNodeFromGridPane(boardGrid, idx2 % cols, idx2 / cols);

        if (btn1 instanceof Button) btn1.setStyle("-fx-background-color: #ffff99; -fx-font-weight: bold;");
        if (btn2 instanceof Button) btn2.setStyle("-fx-background-color: #ffff99; -fx-font-weight: bold;");
    }

    private javafx.scene.Node getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return node;
            }
        }
        return null;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}