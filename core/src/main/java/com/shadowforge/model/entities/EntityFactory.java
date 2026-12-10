package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.ai.RandomVibeAI;
import com.shadowforge.model.ai.SaboteurAI;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;
import java.util.List;

/**
 * Fabrique des EpiMons : ceux de départ, les sauvages et le boss (pattern Factory).
 *
 * <p>Les cartes Tiled ne contiennent qu'un identifiant texte (par exemple
 * {@code "segfault"}). Toutes les statistiques et les compétences sont
 * définies ici, à un seul endroit.</p>
 */
public final class EntityFactory {

    /** Identifiant du Segfault. */
    public static final String SEGFAULT = "segfault";

    /** Identifiant du Memory Leak. */
    public static final String MEMORY_LEAK = "memory_leak";

    /** Identifiant du Port 8080 Occupied. */
    public static final String PORT_8080 = "port_8080";

    /** Identifiant du CSS Cassé. */
    public static final String BROKEN_CSS = "broken_css";

    /** Identifiant du Vibe-Coder Sauvage. */
    public static final String VIBE_CODER = "vibe_coder";

    /** Identifiant de l'Erreur 404. */
    public static final String ERROR_404 = "error_404";

    /** Identifiant de l'Erreur 500. */
    public static final String ERROR_500 = "error_500";

    /** Identifiant de la Boucle Infinie. */
    public static final String INFINITE_LOOP = "infinite_loop";

    /** Identifiant de l'Attaque DDoS. */
    public static final String DDOS = "ddos";

    /** Identifiant du Heisenbug. */
    public static final String HEISENBUG = "heisenbug";

    /** Identifiant du Kernel Panic. */
    public static final String KERNEL_PANIC = "kernel_panic";

    /** Identifiant du boss final. */
    public static final String PEDAGO = "pedago";

    /** Tous les EpiMons sauvages (ceux qu'on peut capturer), boss exclu. */
    public static final List<String> WILD_IDS = List.of(SEGFAULT, MEMORY_LEAK, PORT_8080, BROKEN_CSS,
            VIBE_CODER, ERROR_404, ERROR_500, INFINITE_LOOP, DDOS, HEISENBUG, KERNEL_PANIC);

    /** Nom du joueur. */
    public static final String PLAYER_NAME = "Étudiant";

    /** Identifiant de Javabot, EpiMon de départ de type Backend. */
    public static final String JAVABOT = "javabot";

    /** Identifiant de Pixelle, EpiMon de départ de type Frontend. */
    public static final String PIXELLE = "pixelle";

    /** Identifiant de Gitou, EpiMon de départ de type Git / Réseau. */
    public static final String GITOU = "gitou";

    /** Les trois EpiMons proposés au début de la partie. */
    public static final List<String> STARTER_IDS = List.of(JAVABOT, PIXELLE, GITOU);

    private EntityFactory() {
    }

    /**
     * Crée un EpiMon de départ, de niveau 1. Chacun a deux compétences de son
     * type et une compétence neutre (Vibe Code). Javabot est résistant mais
     * lent, Pixelle est rapide mais fragile, Gitou est équilibré.
     *
     * @param id identifiant de l'EpiMon (voir {@link #STARTER_IDS})
     * @return un nouvel EpiMon
     * @throws IllegalArgumentException si l'identifiant est inconnu ou {@code null}
     */
    public static EpiMon createStarter(String id) {
        if (id == null) {
            throw new IllegalArgumentException("Starter id cannot be null.");
        }

        EpiMon starter;
        switch (id) {
            case JAVABOT -> {
                starter = new EpiMon("Javabot", 125, 20, 18, 9, TechType.BACKEND);
                starter.addSkill(new Skill("Requête SQL", 40, 100, TechType.BACKEND));
                starter.addSkill(new Skill("Exception", 60, 80, TechType.BACKEND));
                starter.addSkill(new Skill("Stack Overflow", 50, 90, TechType.VIBE_CODE));
            }
            case PIXELLE -> {
                starter = new EpiMon("Pixelle", 100, 25, 14, 18, TechType.FRONTEND);
                starter.addSkill(new Skill("Flexbox", 40, 100, TechType.FRONTEND));
                starter.addSkill(new Skill("Animation CSS", 60, 80, TechType.FRONTEND));
                starter.addSkill(new Skill("Tuto vidéo", 50, 90, TechType.VIBE_CODE));
            }
            case GITOU -> {
                starter = new EpiMon("Gitou", 110, 21, 15, 13, TechType.GIT_NETWORK);
                starter.addSkill(new Skill("git commit", 40, 100, TechType.GIT_NETWORK));
                starter.addSkill(new Skill("git rebase", 60, 80, TechType.GIT_NETWORK));
                starter.addSkill(new Skill("Script copié", 50, 90, TechType.VIBE_CODE));
            }
            default -> throw new IllegalArgumentException("Unknown starter id: " + id);
        }
        return starter;
    }

    /**
     * Crée un ennemi d'un niveau donné : il monte de niveau autant de fois qu'il faut.
     *
     * @param type  identifiant de l'ennemi (une des constantes de cette classe)
     * @param level niveau voulu, au moins 1
     * @param x     position horizontale sur la carte
     * @param y     position verticale sur la carte
     * @return un nouvel ennemi avec ses compétences
     * @throws IllegalArgumentException si l'identifiant est inconnu ou si le niveau est inférieur à 1
     */
    public static Enemy createEnemy(String type, int level, float x, float y) {
        if (level < 1) {
            throw new IllegalArgumentException("Level must be at least 1.");
        }

        Enemy enemy = createEnemy(type, x, y);
        for (int i = 1; i < level; i++) {
            enemy.levelUp();
        }
        return enemy;
    }

    /**
     * Crée un ennemi de niveau 1 à partir de son identifiant.
     *
     * @param type identifiant de l'ennemi (une des constantes de cette classe)
     * @param x    position horizontale sur la carte
     * @param y    position verticale sur la carte
     * @return un nouvel ennemi avec ses compétences
     * @throws IllegalArgumentException si l'identifiant est inconnu ou {@code null}
     */
    public static Enemy createEnemy(String type, float x, float y) {
        if (type == null) {
            throw new IllegalArgumentException("Enemy type cannot be null.");
        }

        return switch (type) {
            case SEGFAULT -> segfault(x, y);
            case MEMORY_LEAK -> memoryLeak(x, y);
            case PORT_8080 -> port8080(x, y);
            case BROKEN_CSS -> brokenCss(x, y);
            case VIBE_CODER -> vibeCoder(x, y);
            case ERROR_404 -> error404(x, y);
            case ERROR_500 -> error500(x, y);
            case INFINITE_LOOP -> infiniteLoop(x, y);
            case DDOS -> ddos(x, y);
            case HEISENBUG -> heisenbug(x, y);
            case KERNEL_PANIC -> kernelPanic(x, y);
            case PEDAGO -> pedago(x, y);
            default -> throw new IllegalArgumentException("Unknown enemy type: " + type);
        };
    }

    private static Enemy segfault(float x, float y) {
        Enemy enemy = new WildBug("Segfault", x, y, 50, 13, 8, 12,
                TechType.BACKEND, 20, new AggressiveAI());
        enemy.addSkill(new Skill("NullPointerException", 40, 95, TechType.BACKEND));
        enemy.addSkill(new Skill("Core Dump", 50, 80, TechType.BACKEND));
        return enemy;
    }

    private static Enemy memoryLeak(float x, float y) {
        Enemy enemy = new WildBug("Memory Leak", x, y, 80, 11, 14, 5,
                TechType.BACKEND, 25, new AggressiveAI());
        enemy.addSkill(new Skill("malloc sans free", 35, 100, TechType.BACKEND));
        enemy.addSkill(new Skill("Out Of Memory", 55, 70, TechType.BACKEND));
        return enemy;
    }

    private static Enemy port8080(float x, float y) {
        Enemy enemy = new WildBug("Port 8080 Occupied", x, y, 55, 13, 10, 14,
                TechType.GIT_NETWORK, 25, new SaboteurAI());
        enemy.addSkill(new Skill("Merge Conflict", 45, 90, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("Connection Refused", 35, 100, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("NullPointerException", 40, 95, TechType.BACKEND));
        return enemy;
    }

    private static Enemy brokenCss(float x, float y) {
        Enemy enemy = new WildBug("CSS Cassé", x, y, 40, 12, 6, 22,
                TechType.FRONTEND, 20, new SaboteurAI());
        enemy.addSkill(new Skill("div { display: none; }", 30, 100, TechType.FRONTEND));
        enemy.addSkill(new Skill("z-index: 9999", 50, 85, TechType.FRONTEND));
        return enemy;
    }

    private static Enemy vibeCoder(float x, float y) {
        Enemy enemy = new WildBug("Vibe-Coder Sauvage", x, y, 50, 14, 6, 16,
                TechType.VIBE_CODE, 30, new RandomVibeAI());
        enemy.addSkill(new Skill("Prompt Hallucination", 60, 65, TechType.VIBE_CODE));
        enemy.addSkill(new Skill("Copier-Coller", 30, 100, TechType.VIBE_CODE));
        enemy.addSkill(new Skill("git push --force", 60, 70, TechType.GIT_NETWORK));
        return enemy;
    }

    private static Enemy error404(float x, float y) {
        Enemy enemy = new WildBug("Erreur 404", x, y, 45, 12, 8, 18,
                TechType.FRONTEND, 20, new RandomVibeAI());
        enemy.addSkill(new Skill("Page introuvable", 40, 95, TechType.FRONTEND));
        enemy.addSkill(new Skill("Lien mort", 50, 80, TechType.FRONTEND));
        return enemy;
    }

    private static Enemy error500(float x, float y) {
        Enemy enemy = new WildBug("Erreur 500", x, y, 70, 15, 11, 11,
                TechType.GIT_NETWORK, 35, new AggressiveAI());
        enemy.addSkill(new Skill("Internal Server Error", 50, 90, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("Stack trace", 60, 75, TechType.GIT_NETWORK));
        return enemy;
    }

    private static Enemy infiniteLoop(float x, float y) {
        Enemy enemy = new WildBug("Boucle Infinie", x, y, 65, 12, 11, 9,
                TechType.VIBE_CODE, 30, new RandomVibeAI());
        enemy.addSkill(new Skill("while (true)", 40, 90, TechType.VIBE_CODE));
        enemy.addSkill(new Skill("Récursion sans fin", 50, 80, TechType.BACKEND));
        return enemy;
    }

    private static Enemy ddos(float x, float y) {
        Enemy enemy = new WildBug("Attaque DDoS", x, y, 60, 14, 10, 15,
                TechType.GIT_NETWORK, 30, new SaboteurAI());
        enemy.addSkill(new Skill("Flood de requêtes", 40, 100, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("Botnet", 55, 80, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("Timeout", 45, 90, TechType.BACKEND));
        return enemy;
    }

    private static Enemy heisenbug(float x, float y) {
        Enemy enemy = new WildBug("Heisenbug", x, y, 50, 13, 7, 20,
                TechType.FRONTEND, 30, new RandomVibeAI());
        enemy.addSkill(new Skill("Ça marche sur ma machine", 40, 90, TechType.FRONTEND));
        enemy.addSkill(new Skill("Bug fantôme", 50, 80, TechType.VIBE_CODE));
        return enemy;
    }

    private static Enemy kernelPanic(float x, float y) {
        Enemy enemy = new WildBug("Kernel Panic", x, y, 90, 16, 13, 13,
                TechType.BACKEND, 40, new AggressiveAI());
        enemy.addSkill(new Skill("Écran bleu", 55, 90, TechType.BACKEND));
        enemy.addSkill(new Skill("sudo rm -rf /", 70, 70, TechType.BACKEND));
        return enemy;
    }

    private static Enemy pedago(float x, float y) {
        Enemy enemy = new PedagoBoss(x, y, 300, 24, 20, 10, 150);
        enemy.addSkill(new Skill("Question UML", 45, 100, TechType.BACKEND));
        enemy.addSkill(new Skill("Explique ton git log", 45, 95, TechType.GIT_NETWORK));
        enemy.addSkill(new Skill("Ta page n'est pas responsive", 45, 95, TechType.FRONTEND));
        enemy.addSkill(new Skill("De ouf", 75, 85, TechType.VIBE_CODE));
        return enemy;
    }
}
