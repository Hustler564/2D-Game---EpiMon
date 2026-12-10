package com.shadowforge.view.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.shadowforge.EpiMonGame;
import com.shadowforge.view.ui.Ui;

/** Écran d'introduction : raconte l'histoire du jeu avant le choix du premier EpiMon. */
public class IntroScreen extends ScreenAdapter {

    private static final String STORY =
            "Campus ShadowForge, la veille des soutenances.\n\n"
            + "Un étudiant pressé a lancé un git push --force sur le serveur de l'école. "
            + "Le serveur a planté et les bugs ont pris vie : ce sont les EpiMons. "
            + "Ils ont envahi le campus.\n\n"
            + "Le Pédago de ouf t'attend en salle serveur. Choisis un EpiMon, capture ceux "
            + "du campus pour monter ton équipe, et prouve-lui que ton code marche.";

    private static final Color TEXT_BOX = new Color(0.16f, 0.24f, 0.40f, 1f);
    private static final Color TEXT_BOX_EDGE = new Color(0.86f, 0.72f, 0.30f, 1f);

    private final EpiMonGame game;

    /**
     * @param game le jeu, non {@code null}
     * @throws IllegalArgumentException si le jeu est {@code null}
     */
    public IntroScreen(EpiMonGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }
        this.game = game;
    }

    @Override
    public void render(float delta) {
        if (MenuList.confirmPressed()) {
            game.showStarterChoice();
            return;
        }

        Ui ui = game.getUi();
        ui.clear(Ui.BACKGROUND);
        ui.begin();

        ui.centered("SURVIVAL OF THE GIT-TEST", Ui.WIDTH / 2f, 650, 2.2f, Ui.WARNING);
        ui.box(190, 220, 900, 340, TEXT_BOX_EDGE);
        ui.rect(198, 228, 884, 324, TEXT_BOX);
        ui.wrapped(STORY, 236, 520, 808, 1.3f, Color.WHITE);
        ui.centered("Entrée : continuer", Ui.WIDTH / 2f, 170, 1.2f, Ui.MUTED);

        ui.end();
    }
}
