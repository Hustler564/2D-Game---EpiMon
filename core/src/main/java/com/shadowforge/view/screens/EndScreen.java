package com.shadowforge.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.shadowforge.EpiMonGame;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.entities.Player;
import com.shadowforge.view.ui.Ui;

/** Écran de fin de partie : victoire contre le boss ou défaite du joueur. */
public class EndScreen extends ScreenAdapter {

    private static final String[] OPTIONS = {"REJOUER", "MENU PRINCIPAL", "QUITTER"};

    private final EpiMonGame game;
    private final boolean victory;
    private final MenuList menu = new MenuList();

    /**
     * @param game    le jeu, non {@code null}
     * @param victory {@code true} pour l'écran de victoire, {@code false} pour la défaite
     * @throws IllegalArgumentException si le jeu est {@code null}
     */
    public EndScreen(EpiMonGame game, boolean victory) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }
        this.game = game;
        this.victory = victory;
    }

    @Override
    public void render(float delta) {
        menu.update(OPTIONS.length);

        if (MenuList.confirmPressed()) {
            if (menu.getSelected() == 0) {
                game.newGame();
            } else if (menu.getSelected() == 1) {
                game.showMenu();
            } else {
                Gdx.app.exit();
            }
            return;
        }

        draw();
    }

    private void draw() {
        Ui ui = game.getUi();
        Player player = game.getSession().getPlayer();
        float center = Ui.WIDTH / 2f;

        ui.clear(Ui.BACKGROUND);
        ui.begin();

        if (victory) {
            ui.centered("SOUTENANCE VALIDÉE !", center, 560, 3.4f, Ui.GOOD);
            ui.centered("Le Pédago de ouf est battu : le campus est sauvé.", center, 460, 1.4f, Color.WHITE);
        } else {
            ui.centered("GAME OVER", center, 560, 3.4f, Ui.DANGER);
            ui.centered("Toute ton équipe est K.O. Pense au barista de la cafétéria et réessaie.",
                    center, 460, 1.4f, Color.WHITE);
        }
        ui.centered(teamLine(player), center, 410, 1.1f, Ui.MUTED);

        for (int i = 0; i < OPTIONS.length; i++) {
            boolean selected = i == menu.getSelected();
            ui.centered(selected ? "> " + OPTIONS[i] + " <" : OPTIONS[i],
                    center, 310 - i * 50, 1.5f, selected ? Ui.WARNING : Color.WHITE);
        }

        ui.end();
    }

    /** @return la liste des EpiMons de l'équipe avec leur niveau */
    private String teamLine(Player player) {
        StringBuilder line = new StringBuilder("Ton équipe : ");
        for (int i = 0; i < player.getTeam().size(); i++) {
            Fighter fighter = player.getTeam().get(i);
            line.append(i == 0 ? "" : ", ").append(fighter.getName()).append(" Nv ").append(fighter.getLevel());
        }
        return line.toString();
    }
}
