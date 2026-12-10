package com.shadowforge.view.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.shadowforge.EpiMonGame;
import com.shadowforge.model.battle.TechType;
import com.shadowforge.model.entities.EntityFactory;
import com.shadowforge.model.entities.EpiMon;
import com.shadowforge.view.ui.Ui;
import java.util.ArrayList;
import java.util.List;

/**
 * Écran du début de partie : le joueur choisit son premier EpiMon parmi trois.
 *
 * <p>Leurs types forment un triangle, comme feu / eau / plante : chacun est
 * fort contre un des deux autres et faible contre le dernier.</p>
 */
public class StarterScreen extends ScreenAdapter {

    private static final String[] ROLES = {"Résistant mais lent", "Rapide mais fragile", "Équilibré"};

    private static final Color SELECTED = new Color(0.80f, 0.90f, 1f, 1f);
    private static final Color SUBTLE = new Color(0.42f, 0.46f, 0.55f, 1f);

    private final EpiMonGame game;
    private final MenuList menu = new MenuList();
    private final List<EpiMon> starters = new ArrayList<>();

    /**
     * @param game le jeu, non {@code null}
     * @throws IllegalArgumentException si le jeu est {@code null}
     */
    public StarterScreen(EpiMonGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }
        this.game = game;

        // Ces trois EpiMons ne servent qu'à l'affichage : le vrai est créé par la partie.
        for (String id : EntityFactory.STARTER_IDS) {
            starters.add(EntityFactory.createStarter(id));
        }
    }

    @Override
    public void render(float delta) {
        menu.updateGrid(starters.size(), starters.size());

        if (MenuList.confirmPressed()) {
            game.startAdventure(EntityFactory.STARTER_IDS.get(menu.getSelected()));
            return;
        }

        draw();
    }

    private void draw() {
        Ui ui = game.getUi();
        ui.clear(Ui.BACKGROUND);
        ui.begin();

        ui.centered("Choisis ton premier EpiMon", Ui.WIDTH / 2f, 676, 2.4f, Ui.WARNING);

        for (int i = 0; i < starters.size(); i++) {
            EpiMon starter = starters.get(i);
            float x = 110 + i * 370;
            float center = x + 160;
            int type = starter.getType().ordinal();

            ui.box(x, 130, 320, 470, i == menu.getSelected() ? SELECTED : Ui.PAPER);

            Texture texture = game.getSprites().forFighter(starter);
            if (texture != null) {
                float scale = 150f / texture.getHeight();
                float width = texture.getWidth() * scale;
                ui.image(texture, center - width / 2f, 432, width, 150, false, Color.WHITE);
            }

            ui.centered(starter.getName(), center, 412, 1.8f, Ui.INK);
            ui.centered(Ui.typeName(type), center, 368, 1.2f, Ui.typeColor(type));
            ui.centered(ROLES[i], center, 332, 1.05f, SUBTLE);
            ui.centered("PV " + starter.getMaxHp() + "   Att " + starter.getAttack()
                    + "   Déf " + starter.getDefense(), center, 292, 1.05f, Ui.INK);
            ui.centered("Vitesse " + starter.getSpeed(), center, 264, 1.05f, Ui.INK);
            ui.centered("Fort contre " + typeLabel(starter.getType(), true), center, 216, 1.05f, Ui.GOOD_DARK);
            ui.centered("Faible contre " + typeLabel(starter.getType(), false), center, 186, 1.05f, Ui.DANGER);
        }

        ui.centered("Backend bat Frontend, Frontend bat Git / Réseau, Git / Réseau bat Backend.",
                Ui.WIDTH / 2f, 92, 1.1f, Color.WHITE);
        ui.centered("Gauche / Droite : choisir     Entrée : valider", Ui.WIDTH / 2f, 56, 1f, Ui.MUTED);
        ui.end();
    }

    /**
     * Cherche dans le modèle le type que celui-ci bat (ou qui le bat).
     *
     * @param type   type de l'EpiMon
     * @param strong {@code true} pour le type qu'il bat, {@code false} pour celui qui le bat
     * @return le nom affiché de ce type
     */
    private String typeLabel(TechType type, boolean strong) {
        for (TechType other : TechType.values()) {
            if (strong ? type.isStrongAgainst(other) : type.isWeakAgainst(other)) {
                return Ui.typeName(other.ordinal());
            }
        }
        return "-";
    }
}
