package com.example.sudoku2;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;

public class HelloController {

    // --- Propojení s FXML (UI prvky) ---
    @FXML
    private GridPane sudoku; // Mřížka v okně, do které budeme vkládat políčka

    @FXML
    private Label vysledekLabel; // Textové pole pro výpis stavu (např. "POHODA")

    // --- Vnitřní proměnné ---
    private final int SIZE = 9; // Velikost Sudoku (9x9)
    // Pomocné pole, abychom k těm políčkům mohli přistupovat v kódu (ne jen v UI)
    private final TextField[][] ctverce = new TextField[SIZE][SIZE];

    /**
     * Tato metoda se spustí automaticky hned po načtení okna.
     */
    @FXML
    public void initialize() {
        spust();
    }

    /**
     * Naplní GridPane (mřížku) textovými políčky.
     */
    private void spust() {
        for (int radek = 0; radek < SIZE; radek++) {
            for (int sloupek = 0; sloupek < SIZE; sloupek++) {
                TextField field = vytvorSudokuPole();
                ctverce[radek][sloupek] = field; // Uložíme do pole pro pozdější kontrolu
                sudoku.add(field, sloupek, radek); // Přidáme fyzicky do okna (všimni si prohození sloupec/řádek)
            }
        }
    }

    /**
     * Vytvoří jedno konkrétní políčko a nastaví mu omezení (jen čísla 1-9).
     */
    private TextField vytvorSudokuPole() {
        TextField field = new TextField();
        field.setPrefSize(50, 50); // Nastavení velikosti čtverečku

        // Magie: TextFormatter zajistí, že do políčka napíšeš jen čísla 1-9 a jen jeden znak
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("[1-9]?") ? change : null));

        return field;
    }

    // --- LOGIKA TLAČÍTEK ---

    /**
     * Zkontroluje, zda zadaná čísla neodporují pravidlům (i když pole není plné).
     */
    @FXML
    private void onKontrolaZadaniClick() {
        int[][] policko = nactiDataZPole(); // Převede texty z políček na čísla

        if (!kontrolaZadani(policko)) {
            ukazAlert("CHYBA", "Špatně zadaná čísla – opakují se!");
            vysledekLabel.setText("Výsledek: CHYBA");
        } else {
            vysledekLabel.setText("Výsledek: POHODA");
            ukazAlert("V POŘÁDKU", "Zatím to máš dobře.");
        }
    }

    /**
     * Zkontroluje, zda je Sudoku kompletně a správně vyřešené.
     */
    @FXML
    private void onKontrolaReseniClick() {
        int[][] policko = new int[SIZE][SIZE];
        boolean full = true;

        // Načtení dat a kontrola, jestli není něco prázdné
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                String text = ctverce[r][s].getText();
                if (text == null || text.isEmpty()) {
                    policko[r][s] = 0;
                    full = false; // Našli jsme prázdné místo
                } else {
                    policko[r][s] = Integer.parseInt(text);
                }
            }
        }

        if (!kontrolaZadani(policko)) {
            ukazAlert("CHYBA", "Něco máš špatně!");
        } else if (!full) {
            vysledekLabel.setText("Výsledek: NĚCO JE PRÁZDNÉ");
            ukazAlert("BACHY", "Máš to sice bez chyb, ale ještě ti něco chybí vypsat.");
        } else {
            vysledekLabel.setText("Výsledek: POHODA");
            ukazAlert("GRATULACE", "Máš to celé správně!");
        }
    }

    /**
     * Zamkne políčka, která už jsou vyplněná (udělá z nich "zadání").
     */
    @FXML
    private void onUzamknutiZadaniClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                if (!ctverce[r][s].getText().isEmpty()) {
                    ctverce[r][s].setDisable(true); // Políčko zešedne a nepůjde editovat
                }
            }
        }
        vysledekLabel.setText("Výsledek: UZAMKNUTY");
    }

    /**
     * Odemkne všechna políčka pro úpravy.
     */
    @FXML
    private void onOduzamknutiZadaniClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                ctverce[r][s].setDisable(false);
            }
        }
        vysledekLabel.setText("Výsledek: ODUZAMKNUTY");
    }

    /**
     * Vloží do pole předpřipravené Sudoku.
     */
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
                ctverce[r][s].setText(generace[r][s] == 0 ? "" : String.valueOf(generace[r][s]));
            }
        }
        vysledekLabel.setText("Výsledek: VYGENEROVANO");
    }

    /**
     * Úplně vymaže celou plochu a vše odemkne.
     */
    @FXML
    private void onVymazaniPoleClick() {
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                ctverce[r][s].setText("");
                ctverce[r][s].setDisable(false);
            }
        }
        vysledekLabel.setText("Výsledek: VYMAZANO");
    }

    /**
     * Vymaže jen ta políčka, která nejsou zamknutá (restart hry).
     */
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

    // --- POMOCNÉ A LOGICKÉ METODY ---

    /**
     * Pomocná metoda pro převedení TextFieldů na pole integerů.
     */
    private int[][] nactiDataZPole() {
        int[][] pole = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int s = 0; s < SIZE; s++) {
                String t = ctverce[r][s].getText();
                pole[r][s] = (t == null || t.isEmpty()) ? 0 : Integer.parseInt(t);
            }
        }
        return pole;
    }

    /**
     * Pomocná metoda pro zobrazení vyskakovacího okna.
     */
    private void ukazAlert(String titulek, String zprava) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informace");
        alert.setHeaderText(titulek);
        alert.setContentText(zprava);
        alert.showAndWait();
    }

    /**
     * HLAVNÍ LOGIKA: Kontroluje, zda se čísla neopakují v řádcích, sloupcích a čtvercích 3x3.
     */
    public boolean kontrolaZadani(int[][] pole) {
        for (int i = 0; i < SIZE; i++) {
            boolean[] radekCheck = new boolean[10];
            boolean[] sloupecCheck = new boolean[10];

            for (int j = 0; j < SIZE; j++) {
                int rVal = pole[i][j]; // Hodnota v řádku
                int sVal = pole[j][i]; // Hodnota ve sloupci (otočený index)

                // Kontrola řádku
                if (rVal != 0) {
                    if (radekCheck[rVal]) return false; // Číslo už tam jednou bylo!
                    radekCheck[rVal] = true;
                }
                // Kontrola sloupce
                if (sVal != 0) {
                    if (sloupecCheck[sVal]) return false; // Číslo už tam jednou bylo!
                    sloupecCheck[sVal] = true;
                }
            }
        }

        // Kontrola sub-mřížek 3x3
        for (int k = 0; k < 9; k += 3) {
            for (int l = 0; l < 9; l += 3) {
                boolean[] subgrid = new boolean[10];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int v = pole[k + i][l + j];
                        if (v != 0) {
                            if (subgrid[v]) return false;
                            subgrid[v] = true;
                        }
                    }
                }
            }
        }
        return true; // Vše v pořádku
    }
}