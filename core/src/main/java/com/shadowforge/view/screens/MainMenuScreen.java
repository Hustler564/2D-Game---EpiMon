package com.shadowforge.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.shadowforge.EpiMonGame;
import com.shadowforge.view.ui.Ui;

/** Menu principal : le logo, deux choix et le rappel des commandes. */
public class MainMenuScreen extends ScreenAdapter {

    private static final String[] OPTIONS = {"NOUVELLE PARTIE", "QUITTER"};

    private static final String[] HELP = {
        "But du jeu : monter une équipe d'EpiMons, puis vaincre Le Pédago de ouf en salle serveur.",
        "Flèches ou ZQSD : se déplacer et choisir     Entrée : valider     Échap : retour",
        "E : parler     T : équipe     I : sac     M : couper le son     F11 : plein écran",
        "Marcher sur un objet le ramasse. Toucher un EpiMon lance le combat."
    };

    private final EpiMonGame game;
    private final MenuList menu = new MenuList();

    /**
     * @param game le jeu, non {@code null}
     * @throws IllegalArgumentException si le jeu est {@code null}
     */
    public MainMenuScreen(EpiMonGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }
        this.game = game;
    }

    @Override
    public void render(float delta) {
        menu.update(OPTIONS.length);

        if (MenuList.confirmPressed()) {
            if (menu.getSelected() == 0) {
                game.newGame();
            } else {
                Gdx.app.exit();
            }
            return;
        }

        draw();
    }

    private void draw() {
        Ui ui = game.getUi();
        float center = Ui.WIDTH / 2f;

        ui.clear(Ui.BACKGROUND);
        ui.begin();

        Texture logo = ui.getLogo();
        if (logo == null) {
            ui.centered("EPIMON", center, 620, 5f, Ui.ACCENT);
        } else {
            float width = 620f;
            float height = width * logo.getHeight() / logo.getWidth();
            ui.image(logo, center - width / 2f, 440, width, height, false, Color.WHITE);
        }

        for (int i = 0; i < OPTIONS.length; i++) {
            boolean selected = i == menu.getSelected();
            ui.centered(selected ? "> " + OPTIONS[i] + " <" : OPTIONS[i],
                    center, 390 - i * 50, 1.6f, selected ? Ui.WARNING : Color.WHITE);
        }

        for (int i = 0; i < HELP.length; i++) {
            ui.centered(HELP[i], center, 230 - i * 30, 1f, Ui.MUTED);
        }
        ui.centered("A SHADOWFORGE PRODUCTION", center, 60, 1f, Ui.MUTED);

        ui.end();
    }
}
