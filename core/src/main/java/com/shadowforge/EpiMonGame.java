package com.shadowforge;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.shadowforge.model.battle.BattleResult;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.game.GameSession;
import com.shadowforge.view.audio.MusicPlayer;
import com.shadowforge.view.characters.CharacterSprites;
import com.shadowforge.view.screens.BattleScreen;
import com.shadowforge.view.screens.EndScreen;
import com.shadowforge.view.screens.ExplorationScreen;
import com.shadowforge.view.screens.IntroScreen;
import com.shadowforge.view.screens.MainMenuScreen;
import com.shadowforge.view.screens.StarterScreen;
import com.shadowforge.view.ui.Ui;

/**
 * Point d'entrée du jeu côté LibGDX.
 *
 * <p>La classe {@link Game} de LibGDX n'affiche qu'un écran à la fois et lui
 * délègue l'affichage : c'est le pattern State. Cette classe décide quel écran
 * est actif (menu, introduction, choix de l'EpiMon, exploration, combat, fin) et garde ce qui est partagé entre
 * les écrans : les outils de dessin, les images, la musique et la partie en cours.</p>
 */
public class EpiMonGame extends Game {

    private static final int WINDOWED_WIDTH = 1280;
    private static final int WINDOWED_HEIGHT = 720;

    private Ui ui;
    private CharacterSprites sprites;
    private MusicPlayer music;
    private GameSession session;
    private ExplorationScreen exploration;

    private Enemy currentEnemy;
    private String currentEnemyKey;

    /** Appelée une fois par LibGDX au lancement : charge les ressources et ouvre le menu. */
    @Override
    public void create() {
        ui = new Ui();
        sprites = new CharacterSprites();
        music = new MusicPlayer();
        showMenu();
    }

    /** @return les outils de dessin partagés */
    public Ui getUi() {
        return ui;
    }

    /** @return les images du jeu */
    public CharacterSprites getSprites() {
        return sprites;
    }

    /** @return la partie en cours, {@code null} avant la première partie */
    public GameSession getSession() {
        return session;
    }

    /** Affiche le menu principal. */
    public void showMenu() {
        music.play(MusicPlayer.EXPLORATION);
        setScreen(new MainMenuScreen(this));
    }

    /** Commence une nouvelle partie : d'abord l'histoire, puis le choix du premier EpiMon. */
    public void newGame() {
        if (exploration != null) {
            exploration.dispose();
            exploration = null;
        }
        session = new GameSession();
        music.play(MusicPlayer.EXPLORATION);
        setScreen(new IntroScreen(this));
    }

    /** Appelée par l'écran d'introduction : ouvre le choix du premier EpiMon. */
    public void showStarterChoice() {
        setScreen(new StarterScreen(this));
    }

    /**
     * Appelée par l'écran de choix : donne l'EpiMon au joueur et ouvre la cour.
     *
     * @param starterId identifiant de l'EpiMon choisi
     */
    public void startAdventure(String starterId) {
        session.chooseStarter(starterId);
        exploration = new ExplorationScreen(this);
        setScreen(exploration);
    }

    /**
     * Lance un combat contre un ennemi rencontré sur la carte.
     *
     * @param enemy    l'ennemi touché par le joueur
     * @param enemyKey sa clé unique, pour retenir qu'il a été battu
     */
    public void startBattle(Enemy enemy, String enemyKey) {
        currentEnemy = enemy;
        currentEnemyKey = enemyKey;
        music.play(MusicPlayer.BATTLE);
        setScreen(new BattleScreen(this, enemy));
    }

    /**
     * Appelée par l'écran de combat quand le combat est fini. Choisit l'écran
     * suivant : victoire finale, défaite, ou retour sur la carte.
     *
     * @param result résultat du combat
     */
    public void endBattle(BattleResult result) {
        music.play(MusicPlayer.EXPLORATION);

        if (result == BattleResult.VICTORY || result == BattleResult.CAPTURED) {
            session.recordVictory(currentEnemyKey, currentEnemy);
        }

        if (session.isWon()) {
            setScreen(new EndScreen(this, true));
        } else if (session.isLost()) {
            setScreen(new EndScreen(this, false));
        } else {
            exploration.onBattleFinished(currentEnemy, result);
            setScreen(exploration);
        }
    }

    /** Appelée à chaque image : gère F11 (plein écran) et M (son), puis dessine l'écran actif. */
    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            toggleFullscreen();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            music.toggleMute();
        }
        super.render();
    }

    @Override
    public void resize(int width, int height) {
        ui.resize(width, height);
        super.resize(width, height);
    }

    private void toggleFullscreen() {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(WINDOWED_WIDTH, WINDOWED_HEIGHT);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }

    /** Libère les ressources à la fermeture de la fenêtre. */
    @Override
    public void dispose() {
        if (exploration != null) {
            exploration.dispose();
        }
        sprites.dispose();
        music.dispose();
        ui.dispose();
    }
}
