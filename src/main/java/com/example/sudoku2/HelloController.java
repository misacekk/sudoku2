package com.example.sudoku2;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;

public class HelloController {

    @FXML
    private GridPane sudoku;

    private final int SIZE = 9;

    @FXML
    private Label vysledekLabel;

    private final TextField[][] ctverce = new TextField[SIZE][SIZE];

    @FXML
    public void initialize() {
        spust();
    }

    private void spust() {
        for (int radek = 0; radek < SIZE; radek++) {
            for (int sloupek = 0; sloupek < SIZE; sloupek++) {
                TextField field = vytvorSudokuPole();
                ctverce[radek][sloupek] = field;
                sudoku.add(field, sloupek, radek);
            }
        }
    }

    private TextField vytvorSudokuPole() {
        TextField field = new TextField();
        field.setPrefSize(50, 50);

        field.setTextFormatter(new TextFormatter<>(change -> change.getControlNewText().matches("[1-9]?") ? change : null));

        return field;
    }

    @FXML
    private void onKontrolaZadaniClick() {
        int[][] policko = new int[SIZE][SIZE];
        boolean full = true;

        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                String text = ctverce[r][s].getText();
                policko[r][s] = (text == null || text.isEmpty()) ? 0 : Integer.parseInt(text);
            }
        }

        if (!kontrolaZadani(policko)) {
            vysledekLabel.setText("Výsledek: CHYBA");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("informace");
            alert.setHeaderText("DULEZITE UPOZORNENI");
            alert.setContentText("CHYBA, špatné zadání čísel.");
            alert.showAndWait();
        } else {
            vysledekLabel.setText("Výsledek: POHODA");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("informace");
            alert.setHeaderText("DULEZITE UPOZORNENI");
            alert.setContentText("POHODA");
            alert.showAndWait();
        }
    }

    @FXML
    private void onKontrolaReseniClick() {
        int[][] policko = new int[SIZE][SIZE];
        boolean full = true;

        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                String text = ctverce[r][s].getText();
                policko[r][s] = (text == null || text.isEmpty()) ? 0 : Integer.parseInt(text);
                if (policko[r][s] == 0) full = false;
            }
        }

        if (!kontrolaZadani(policko)) {
            vysledekLabel.setText("Výsledek: CHYBA");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("informace");
            alert.setHeaderText("DULEZITE UPOZORNENI");
            alert.setContentText("CHYBA, špatné zadání čísel.");
            alert.showAndWait();
        } else if (!full) {
            vysledekLabel.setText("Výsledek: NĚCO JE PRÁZDNÉ");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("informace");
            alert.setHeaderText("DULEZITE UPOZORNENI");
            alert.setContentText("CHYBA, něco je prázdné.");
            alert.showAndWait();
        } else {
            vysledekLabel.setText("Výsledek: POHODA");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("informace");
            alert.setHeaderText("DULEZITE UPOZORNENI");
            alert.setContentText("POHODA");
            alert.showAndWait();
        }
    }

    @FXML
    private void onUzamknutiZadaniClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                if (!ctverce[r][s].getText().isEmpty()) ctverce[r][s].setDisable(true);
            }
        }
        vysledekLabel.setText("Výsledek: UZAMKNUTY");

    }

    @FXML
    private void onOduzamknutiZadaniClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                ctverce[r][s].setDisable(false);
            }
        }
        vysledekLabel.setText("Výsledek: ODUZAMKNUTY");

    }

    @FXML
    private void onGenerujZadaniClick() {
        int[][] generace = {
                {0, 2, 3, 4, 5, 6, 7, 8, 9},
                {4, 5, 6, 7, 8, 9, 1, 2, 3},
                {7, 8, 9, 1, 2, 3, 4, 5, 6},
                {2, 3, 1, 5, 6, 4, 8, 9, 7},
                {5, 6, 4, 8, 9, 7, 2, 3, 1},
                {8, 9, 7, 2, 3, 1, 5, 6, 4},
                {3, 1, 2, 6, 4, 5, 9, 7, 8},
                {6, 4, 5, 9, 7, 8, 3, 1, 2},
                {9, 7, 8, 3, 1, 2, 6, 4, 5}};

        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                if (generace[r][s] == 0) {
                    ctverce[r][s].setText("");
                } else {
                    ctverce[r][s].setText(String.valueOf(generace[r][s]));
                }
            }
        }
        vysledekLabel.setText("Výsledek: VYGENEROVANO");
    }

    @FXML
    private void onVymazaniPoleClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                ctverce[r][s].setText("");
            }
        }
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                ctverce[r][s].setDisable(false);
            }
        }
        vysledekLabel.setText("Výsledek: VYMAZANO");
    }

    @FXML
    private void onRestartClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                if (!ctverce[r][s].isDisable()) {
                    ctverce[r][s].setText("");
                }
            }
        }
        vysledekLabel.setText("Výsledek: ZRESETOVANO");
    }

    public boolean kontrolaZadani(int[][] pole) {

        for (int i = 0; i < SIZE; i++) {
            boolean[] radek = new boolean[10];
            boolean[] sloupec = new boolean[10];

            for (int j = 0; j < SIZE; j++) {

                int r = pole[i][j];
                int s = pole[j][i];

                if (r != 0 && radek[r]) return false;
                if (s != 0 && sloupec[s]) return false;

                radek[r] = true;
                sloupec[s] = true;
                if (!radek[r]) {
                    System.out.println("Chyba na: " + r);
                } else if (!sloupec[s]) {
                    System.out.println("Chyba na: " + s);
                }
            }
        }


        for (int k = 0; k < 9; k += 3) {
            for (int l = 0; l < 9; l += 3) {
                boolean[] subgrid = new boolean[10];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int v = pole[k + i][l + j];
                        if (v != 0 && subgrid[v]) return false;
                        subgrid[v] = true;
                    }
                }
            }
        }

        return true;
    }
}