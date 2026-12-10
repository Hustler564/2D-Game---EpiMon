package com.shadowforge.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * Curseur d'un menu vertical : retient la ligne choisie et la déplace avec
 * les flèches (ou Z / S). Tous les menus du jeu s'en servent.
 */
final class MenuList {

    private int selected;

    /** @return la ligne actuellement choisie */
    int getSelected() {
        return selected;
    }

    /** Replace le curseur sur la première ligne. */
    void reset() {
        selected = 0;
    }

    /**
     * Déplace le curseur selon les touches pressées ; il boucle d'un bout à
     * l'autre de la liste.
     *
     * @param size nombre de lignes du menu
     * @return vrai si le curseur a changé de ligne
     */
    boolean update(int size) {
        int before = selected;

        if (size <= 0) {
            selected = 0;
            return false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selected--;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selected++;
        }

        selected = ((selected % size) + size) % size;
        return selected != before;
    }

    /**
     * Variante pour une grille : gauche et droite changent de colonne,
     * haut et bas changent de ligne. Le curseur ne sort pas de la grille.
     *
     * @param size    nombre de choix
     * @param columns nombre de colonnes de la grille
     * @return {@code true} si la sélection a changé
     */
    boolean updateGrid(int size, int columns) {
        int before = selected;
        if (size <= 0) {
            selected = 0;
            return false;
        }

        int next = selected;
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            next -= columns;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            next += columns;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            next--;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            next++;
        }

        if (next >= 0 && next < size) {
            selected = next;
        } else {
            selected = Math.min(selected, size - 1);
        }
        return selected != before;
    }

    /** @return vrai si le joueur vient de valider (Entrée ou Espace) */
    static boolean confirmPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    /** @return vrai si le joueur vient d'annuler (Échap ou Retour arrière) */
    static boolean backPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE);
    }
}
