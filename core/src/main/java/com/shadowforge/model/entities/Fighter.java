package com.shadowforge.model.entities;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Personnage capable de se battre : il a un nom, des statistiques,
 * un type technologique et jusqu'à quatre compétences.
 *
 * <p>Classe mère de tous les combattants du jeu (ennemis, boss).
 * Elle ne dépend d'aucune bibliothèque graphique.</p>
 */
public abstract class Fighter extends LivingEntity {

    /** Nombre maximum de compétences qu'un combattant peut connaître. */
    public static final int MAX_SKILLS = 4;

    /** Expérience à gagner pour monter d'un niveau. */
    public static final int XP_PER_LEVEL = 60;

    /** Points de vie maximum gagnés à chaque niveau. */
    public static final int HP_PER_LEVEL = 8;

    /** Attaque gagnée à chaque niveau. */
    public static final int ATTACK_PER_LEVEL = 2;

    /** Défense gagnée à chaque niveau. */
    public static final int DEFENSE_PER_LEVEL = 2;

    /** Nom affiché du combattant. */
    private final String name;
    /** Attaque : augmente les dégâts infligés. */
    private int attack;
    /** Défense : réduit les dégâts reçus. */
    private int defense;
    /** Vitesse : le plus rapide joue en premier. */
    private int speed;
    /** Type du combattant (Backend, Frontend, Git / Réseau ou Vibe Code). */
    private final TechType type;
    /** Compétences que le combattant peut utiliser. */
    private final List<Skill> skills = new ArrayList<>();
    /** Niveau actuel, à partir de 1. */
    private int level = 1;
    /** Expérience accumulée depuis le dernier niveau. */
    private int xp;

    /**
     * Crée un combattant avec tous ses points de vie.
     *
     * @param name    nom affiché en combat, non vide
     * @param x       position horizontale sur la carte
     * @param y       position verticale sur la carte
     * @param width   largeur de la hitbox, strictement positive
     * @param height  hauteur de la hitbox, strictement positive
     * @param maxHp   points de vie maximum, strictement positifs
     * @param attack  attaque, positive ou nulle
     * @param defense défense, positive ou nulle
     * @param speed   vitesse, positive ou nulle
     * @param type    type technologique, non nul
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    protected Fighter(String name, float x, float y, int width, int height,
                      int maxHp, int attack, int defense, int speed, TechType type) {
        super(x, y, width, height, maxHp);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Fighter name cannot be null or blank.");
        }
        if (attack < 0 || defense < 0 || speed < 0) {
            throw new IllegalArgumentException("Fighter stats cannot be negative.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Fighter type cannot be null.");
        }

        this.name = name.strip();
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.type = type;
    }

    /** @return le nom du combattant */
    public String getName() {
        return name;
    }

    /** @return la valeur d'attaque actuelle */
    public int getAttack() {
        return attack;
    }

    /** @return la valeur de défense actuelle */
    public int getDefense() {
        return defense;
    }

    /** @return la vitesse, qui décide de l'ordre des tours */
    public int getSpeed() {
        return speed;
    }

    /** @return le type technologique du combattant */
    public TechType getType() {
        return type;
    }

    /**
     * @return la liste des compétences connues, en lecture seule
     */
    public List<Skill> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    /**
     * Retourne la compétence à l'emplacement demandé.
     *
     * @param index emplacement, entre 0 et le nombre de compétences moins un
     * @return la compétence à cet emplacement
     * @throws IndexOutOfBoundsException si l'emplacement n'existe pas
     */
    public Skill getSkill(int index) {
        return skills.get(index);
    }

    /**
     * Apprend une nouvelle compétence.
     *
     * @param skill compétence à apprendre, non nulle
     * @throws IllegalArgumentException si la compétence est nulle
     * @throws IllegalStateException    si le combattant connaît déjà
     *                                  {@value #MAX_SKILLS} compétences
     */
    public void addSkill(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill cannot be null.");
        }
        if (skills.size() >= MAX_SKILLS) {
            throw new IllegalStateException("A fighter cannot know more than " + MAX_SKILLS + " skills.");
        }

        skills.add(skill);
    }

    /**
     * Modifie l'attaque (bonus ou malus). L'attaque ne descend jamais sous zéro.
     *
     * @param amount valeur ajoutée, négative pour un malus
     */
    public void changeAttack(int amount) {
        attack = Math.max(0, attack + amount);
    }

    /**
     * Modifie la défense (bonus ou malus). La défense ne descend jamais sous zéro.
     *
     * @param amount valeur ajoutée, négative pour un malus
     */
    public void changeDefense(int amount) {
        defense = Math.max(0, defense + amount);
    }

    /**
     * Indique si ce combattant joue avant l'autre.
     *
     * @param other l'autre combattant, non nul
     * @return {@code true} si sa vitesse est strictement supérieure
     * @throws IllegalArgumentException si l'autre combattant est nul
     */
    public boolean isFasterThan(Fighter other) {
        if (other == null) {
            throw new IllegalArgumentException("Other fighter cannot be null.");
        }

        return speed > other.speed;
    }

    /** @return le niveau actuel, 1 au départ */
    public int getLevel() {
        return level;
    }

    /** @return l'expérience accumulée dans le niveau en cours */
    public int getXp() {
        return xp;
    }

    /**
     * Ajoute de l'expérience et fait monter le combattant de niveau si besoin.
     *
     * @param amount expérience gagnée, positive ou nulle
     * @return le nombre de niveaux gagnés (souvent 0 ou 1)
     * @throws IllegalArgumentException si la valeur est négative
     */
    public int gainXp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("XP cannot be negative.");
        }

        xp += amount;
        int levelsGained = 0;

        while (xp >= XP_PER_LEVEL) {
            xp -= XP_PER_LEVEL;
            levelUp();
            levelsGained++;
        }

        return levelsGained;
    }

    /** Monte d'un niveau : plus de points de vie, d'attaque et de défense. */
    public void levelUp() {
        level++;
        increaseMaxHp(HP_PER_LEVEL);
        heal(HP_PER_LEVEL);
        changeAttack(ATTACK_PER_LEVEL);
        changeDefense(DEFENSE_PER_LEVEL);
    }
}
