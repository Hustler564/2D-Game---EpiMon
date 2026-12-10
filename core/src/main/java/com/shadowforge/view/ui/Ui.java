package com.shadowforge.view.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Petite boîte à outils de dessin partagée par tous les écrans : texte,
 * rectangles, cadres et jauges, dans un repère fixe de 1280 x 720 qui
 * s'adapte à la taille de la fenêtre.
 *
 * <p>Un seul exemplaire est créé par le jeu : les écrans n'ont ainsi ni
 * police ni {@link SpriteBatch} à créer et à libérer eux-mêmes.</p>
 */
public class Ui {

    /** Largeur du repère d'interface. */
    public static final float WIDTH = 1280f;

    /** Hauteur du repère d'interface. */
    public static final float HEIGHT = 720f;

    /** Fond bleu nuit des menus. */
    public static final Color BACKGROUND = new Color(0.04f, 0.05f, 0.10f, 1f);

    /** Fond des panneaux. */
    public static final Color PANEL = new Color(0.07f, 0.09f, 0.16f, 0.92f);

    /** Bordure des panneaux et couleur d'accent. */
    public static final Color ACCENT = new Color(0.25f, 0.72f, 0.95f, 1f);

    /** Texte secondaire. */
    public static final Color MUTED = new Color(0.62f, 0.68f, 0.78f, 1f);

    /** Jauge de vie pleine. */
    public static final Color GOOD = new Color(0.30f, 0.80f, 0.42f, 1f);

    /** Jauge de vie moyenne et éléments mis en avant. */
    public static final Color WARNING = new Color(0.96f, 0.76f, 0.22f, 1f);

    /** Vert foncé, lisible sur fond clair. */
    public static final Color GOOD_DARK = new Color(0.12f, 0.55f, 0.25f, 1f);

    private static final Color[] TYPE_COLORS = {
        new Color(0.88f, 0.47f, 0.18f, 1f),
        new Color(0.88f, 0.36f, 0.60f, 1f),
        new Color(0.20f, 0.62f, 0.38f, 1f),
        new Color(0.52f, 0.38f, 0.84f, 1f)
    };

    private static final String[] TYPE_NAMES = {"BACKEND", "FRONTEND", "GIT / RÉSEAU", "VIBE CODE"};

    private static final Color SHADOW = new Color(0f, 0f, 0f, 0.25f);

    /** Jauge de vie basse et messages d'échec. */
    public static final Color DANGER = new Color(0.90f, 0.30f, 0.30f, 1f);

    /** Encre sombre : texte et bordures des boîtes claires. */
    public static final Color INK = new Color(0.13f, 0.15f, 0.22f, 1f);

    /** Fond des boîtes claires (combat, choix de l'EpiMon). */
    public static final Color PAPER = new Color(0.97f, 0.97f, 0.94f, 1f);

    private static final String FONT_FILE = "fonts/epimon.fnt";
    private static final String LOGO_FILE = "ui/logo.png";

    // La police du jeu est dessinée en 40 px ; ce facteur la ramène à la
    // taille de la police par défaut de LibGDX, pour laquelle « 1 » a été réglé.
    private static final float CUSTOM_FONT_FACTOR = 0.44f;

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font;
    private final float fontFactor;
    private final Texture circle;
    private final Texture logo;
    private final GlyphLayout layout = new GlyphLayout();
    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT);
    private final Texture pixel;

    /** Crée la police, le lot de dessin et la texture d'un pixel blanc. */
    public Ui() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        circle = createCircle(128);

        // Police du jeu si elle est présente, police de LibGDX sinon : une
        // police absente ou abîmée ne doit jamais empêcher le jeu de démarrer.
        BitmapFont loaded = null;

        try {
            if (Gdx.files.internal(FONT_FILE).exists()) {
                loaded = new BitmapFont(Gdx.files.internal(FONT_FILE));
            }
        } catch (RuntimeException exception) {
            Gdx.app.error("Ui", "Cannot load " + FONT_FILE + ", using the default font.", exception);
        }

        font = loaded == null ? new BitmapFont() : loaded;
        fontFactor = loaded == null ? 1f : CUSTOM_FONT_FACTOR;
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);

        Texture loadedLogo = null;

        try {
            if (Gdx.files.internal(LOGO_FILE).exists()) {
                loadedLogo = new Texture(Gdx.files.internal(LOGO_FILE));
                loadedLogo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
        } catch (RuntimeException exception) {
            Gdx.app.error("Ui", "Cannot load " + LOGO_FILE + ".", exception);
        }

        logo = loadedLogo;
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    private static Texture createCircle(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 0f);
        pixmap.fill();
        pixmap.setColor(Color.WHITE);
        pixmap.fillCircle(size / 2, size / 2, size / 2 - 1);

        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();

        return texture;
    }

    /** @return le logo du jeu, ou {@code null} si son image est absente */
    public Texture getLogo() {
        return logo;
    }

    /** @return le lot de dessin partagé */
    public SpriteBatch getBatch() {
        return batch;
    }

    /** @return la police partagée */
    public BitmapFont getFont() {
        return font;
    }

    /**
     * À appeler quand la fenêtre change de taille.
     *
     * @param width  nouvelle largeur de la fenêtre
     * @param height nouvelle hauteur de la fenêtre
     */
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * Efface toute la fenêtre.
     *
     * @param color couleur de fond
     */
    public void clear(Color color) {
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glClearColor(color.r, color.g, color.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    /** Commence à dessiner dans le repère d'interface. */
    public void begin() {
        viewport.apply(true);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.enableBlending();
        batch.begin();
    }

    /** Termine le dessin commencé par {@link #begin()}. */
    public void end() {
        batch.setColor(Color.WHITE);
        batch.end();
    }

    /**
     * Dessine un rectangle plein.
     *
     * @param x      bord gauche
     * @param y      bord bas
     * @param width  largeur
     * @param height hauteur
     * @param color  couleur de remplissage
     */
    public void rect(float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    /**
     * Dessine un panneau : un fond sombre entouré d'une fine bordure.
     *
     * @param x      bord gauche
     * @param y      bord bas
     * @param width  largeur
     * @param height hauteur
     * @param border couleur de la bordure
     */
    public void panel(float x, float y, float width, float height, Color border) {
        rect(x - 2, y - 2, width + 4, height + 4, border);
        rect(x, y, width, height, PANEL);
    }

    /**
     * Dessine une boîte claire à bordure sombre, avec une ombre portée :
     * le style des boîtes de combat.
     *
     * @param x      bord gauche
     * @param y      bord bas
     * @param width  largeur
     * @param height hauteur
     * @param fill   couleur de fond
     */
    public void box(float x, float y, float width, float height, Color fill) {
        rect(x + 5, y - 5, width, height, SHADOW);
        rect(x - 4, y - 4, width + 8, height + 8, INK);
        rect(x, y, width, height, fill);
    }

    /**
     * Dessine une ellipse pleine.
     *
     * @param x      bord gauche
     * @param y      bord bas
     * @param width  largeur
     * @param height hauteur
     * @param color  couleur de remplissage
     */
    public void ellipse(float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(circle, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    /**
     * Dessine une image, éventuellement retournée horizontalement ou teintée.
     *
     * @param texture image à dessiner
     * @param x       bord gauche
     * @param y       bord bas
     * @param width   largeur à l'écran
     * @param height  hauteur à l'écran
     * @param flipX   vrai pour retourner l'image (personnage vu dans l'autre sens)
     * @param tint    teinte ; blanc pour l'image telle quelle
     */
    public void image(Texture texture, float x, float y, float width, float height, boolean flipX, Color tint) {
        batch.setColor(tint);
        batch.draw(texture, x, y, width, height, 0, 0, texture.getWidth(), texture.getHeight(), flipX, false);
        batch.setColor(Color.WHITE);
    }

    /**
     * Dessine une jauge horizontale.
     *
     * @param x      bord gauche
     * @param y      bord bas
     * @param width  largeur totale
     * @param height hauteur
     * @param ratio  remplissage, entre 0 et 1
     * @param color  couleur de la partie remplie
     */
    public void bar(float x, float y, float width, float height, float ratio, Color color) {
        float clamped = Math.max(0f, Math.min(1f, ratio));

        rect(x - 1, y - 1, width + 2, height + 2, Color.BLACK);
        rect(x, y, width, height, Color.DARK_GRAY);
        rect(x, y, width * clamped, height, color);
    }

    /**
     * Couleur associée à un type technique : orange (Backend), rose
     * (Frontend), vert (Git/Réseau), violet (Vibe Code).
     *
     * @param typeIndex position du type dans son énumération
     * @return la couleur du type
     */
    public static Color typeColor(int typeIndex) {
        return TYPE_COLORS[Math.floorMod(typeIndex, TYPE_COLORS.length)];
    }

    /**
     * @param typeIndex position du type dans son énumération
     * @return le nom du type tel qu'il est affiché
     */
    public static String typeName(int typeIndex) {
        return TYPE_NAMES[Math.floorMod(typeIndex, TYPE_NAMES.length)];
    }

    /**
     * @param ratio part de vie restante, entre 0 et 1
     * @return vert, jaune ou rouge selon la vie restante
     */
    public static Color healthColor(float ratio) {
        if (ratio > 0.5f) {
            return GOOD;
        }

        return ratio > 0.2f ? WARNING : DANGER;
    }

    /**
     * Écrit un texte ; {@code y} est le haut de la ligne.
     *
     * @param text  texte à écrire
     * @param x     bord gauche
     * @param y     haut du texte
     * @param scale taille (1 = taille normale)
     * @param color couleur
     */
    public void text(String text, float x, float y, float scale, Color color) {
        font.getData().setScale(scale * fontFactor);
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    /**
     * Écrit un texte centré horizontalement autour de {@code centerX}.
     *
     * @param text    texte à écrire
     * @param centerX milieu du texte
     * @param y       haut du texte
     * @param scale   taille (1 = taille normale)
     * @param color   couleur
     */
    public void centered(String text, float centerX, float y, float scale, Color color) {
        font.getData().setScale(scale * fontFactor);
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, layout, centerX - layout.width / 2f, y);
    }

    /**
     * Écrit un texte qui revient à la ligne quand il dépasse la largeur.
     *
     * @param text  texte à écrire
     * @param x     bord gauche
     * @param y     haut du texte
     * @param width largeur disponible
     * @param scale taille (1 = taille normale)
     * @param color couleur
     * @return la hauteur occupée par le texte
     */
    public float wrapped(String text, float x, float y, float width, float scale, Color color) {
        font.getData().setScale(scale * fontFactor);
        font.setColor(color);
        layout.setText(font, text, color, width, Align.left, true);
        font.draw(batch, layout, x, y);

        return layout.height;
    }

    /**
     * Écrit un texte aligné à droite sur {@code rightX}.
     *
     * @param text   texte à écrire
     * @param rightX bord droit du texte
     * @param y      haut du texte
     * @param scale  taille (1 = taille normale)
     * @param color  couleur
     */
    public void right(String text, float rightX, float y, float scale, Color color) {
        font.getData().setScale(scale * fontFactor);
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, layout, rightX - layout.width, y);
    }

    /** Libère la police, le lot de dessin et les textures. */
    public void dispose() {
        batch.dispose();
        font.dispose();
        pixel.dispose();
        circle.dispose();

        if (logo != null) {
            logo.dispose();
        }
    }
}
