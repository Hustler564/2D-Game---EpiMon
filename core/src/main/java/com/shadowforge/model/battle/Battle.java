package com.shadowforge.model.battle;

import com.shadowforge.model.ai.AIStrategy;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.entities.Player;
import com.shadowforge.model.items.ItemFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Un combat au tour par tour entre l'EpiMon actif du joueur et un ennemi.
 *
 * <p>À chaque tour le joueur choisit une action : attaquer avec une compétence,
 * utiliser un objet, tenter une capture, changer d'EpiMon ou fuir. L'ennemi
 * répond avec la compétence choisie par sa stratégie. Le combattant le plus
 * rapide joue en premier.</p>
 *
 * <p>Cette classe ne dessine rien : elle renvoie la liste des messages du tour,
 * que l'écran de combat affiche.</p>
 */
public class Battle {

    /** Diviseur appliqué à la défense dans le calcul des dégâts. */
    public static final int DEFENSE_FACTOR = 4;

    /** Chance de capture, en pourcentage, quand l'ennemi a tous ses points de vie. */
    public static final int CAPTURE_MIN_CHANCE = 30;

    /** Chance de capture, en pourcentage, quand l'ennemi n'a presque plus de points de vie. */
    public static final int CAPTURE_MAX_CHANCE = 90;

    private final Player player;
    private final Enemy enemy;
    private final Random random;
    private final List<BattleMessage> messages = new ArrayList<>();
    private BattleResult result = BattleResult.ONGOING;

    /**
     * Prépare un combat.
     *
     * @param player le joueur, dont l'EpiMon actif doit être debout
     * @param enemy  l'ennemi affronté
     * @param random source de hasard, utilisée pour la précision et la capture
     * @throws IllegalArgumentException si un paramètre est {@code null} ou si l'EpiMon actif est K.O.
     */
    public Battle(Player player, Enemy enemy, Random random) {
        if (player == null || enemy == null || random == null) {
            throw new IllegalArgumentException("Player, enemy and random cannot be null.");
        }
        if (!player.getActiveFighter().isAlive()) {
            throw new IllegalArgumentException("The active fighter must be able to battle.");
        }

        this.player = player;
        this.enemy = enemy;
        this.random = random;
    }

    /** @return l'état du combat */
    public BattleResult getResult() {
        return result;
    }

    /** @return {@code true} si le combat est terminé (victoire, capture, défaite ou fuite) */
    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    /**
     * @return {@code true} si l'EpiMon actif est K.O. : le joueur doit en
     *         choisir un autre avant de continuer
     */
    public boolean mustSwitch() {
        return !isOver() && !player.getActiveFighter().isAlive();
    }

    /**
     * Joue un tour où l'EpiMon actif attaque. Le plus rapide des deux
     * combattants commence, et un combattant mis K.O. ne joue pas.
     *
     * @param skill compétence choisie par le joueur
     * @return les messages du tour, dans l'ordre
     * @throws IllegalArgumentException si la compétence est {@code null}
     * @throws IllegalStateException    si le combat est terminé ou si l'EpiMon actif est K.O.
     */
    public List<BattleMessage> attack(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill cannot be null.");
        }
        Fighter active = startAction();

        if (enemy.isFasterThan(active)) {
            enemyAttacks();
            if (active.isAlive()) {
                strike(active, enemy, skill);
            }
        } else {
            strike(active, enemy, skill);
            if (enemy.isAlive()) {
                enemyAttacks();
            }
        }

        return endTurn();
    }

    /**
     * Joue un tour où le joueur utilise un objet sur son EpiMon actif.
     * L'ennemi attaque ensuite.
     *
     * @param itemId identifiant de l'objet
     * @return les messages du tour, dans l'ordre
     * @throws IllegalStateException si le combat est terminé ou si l'objet ne peut pas servir
     */
    public List<BattleMessage> useItem(String itemId) {
        Fighter active = startAction();
        say(player.getInventory().use(itemId, active));
        enemyAttacks();
        return endTurn();
    }

    /**
     * Le joueur tente de capturer l'ennemi avec une Pull Request. Elle est
     * dépensée, que la capture réussisse ou non. Si la capture réussit, l'ennemi
     * est soigné et rejoint l'équipe. Si elle rate, il attaque. Un boss ne peut
     * pas être capturé, et rien n'est dépensé si l'équipe est complète.
     *
     * @return les messages du tour, dans l'ordre
     * @throws IllegalStateException si le combat est terminé ou s'il n'y a pas de Pull Request dans le sac
     */
    public List<BattleMessage> capture() {
        Fighter active = startAction();

        if (enemy.isBoss()) {
            say("On ne capture pas un pédago !");
            return List.copyOf(messages);
        }
        if (player.isTeamFull()) {
            say("Ton équipe est déjà complète.");
            return List.copyOf(messages);
        }

        player.getInventory().remove(ItemFactory.PULL_REQUEST);
        say("Tu ouvres une Pull Request sur " + enemy.getName() + "...");

        if (random.nextInt(100) < captureChance(enemy)) {
            result = BattleResult.CAPTURED;
            say(enemy.getName() + " est capturé ! Il rejoint ton équipe.");
            giveXp(active);
            enemy.heal(enemy.getMaxHp());
            player.addToTeam(enemy);
        } else {
            say("Raté ! " + enemy.getName() + " refuse la Pull Request.");
            enemyAttacks();
        }

        return endTurn();
    }

    /**
     * Calcule la chance de capturer un ennemi : plus il a perdu de points de
     * vie, plus c'est facile.
     *
     * @param enemy l'ennemi visé
     * @return un pourcentage entre {@value #CAPTURE_MIN_CHANCE} et {@value #CAPTURE_MAX_CHANCE}
     */
    public static int captureChance(Enemy enemy) {
        int missingHp = enemy.getMaxHp() - enemy.getHp();
        int bonus = (CAPTURE_MAX_CHANCE - CAPTURE_MIN_CHANCE) * missingHp / enemy.getMaxHp();

        return CAPTURE_MIN_CHANCE + bonus;
    }

    /**
     * Change l'EpiMon actif. Si le joueur change de lui-même, cela prend son
     * tour et l'ennemi attaque. Si l'EpiMon actif était K.O., le changement est
     * gratuit.
     *
     * @param index position du nouvel EpiMon dans l'équipe
     * @return les messages du tour, dans l'ordre
     * @throws IllegalArgumentException si la position n'existe pas ou désigne l'EpiMon déjà actif
     * @throws IllegalStateException    si le combat est terminé ou si l'EpiMon choisi est K.O.
     */
    public List<BattleMessage> switchTo(int index) {
        startTurn();

        if (index == player.getActiveIndex()) {
            throw new IllegalArgumentException("This fighter is already active.");
        }

        boolean forced = !player.getActiveFighter().isAlive();
        player.setActiveFighter(index);
        say("À toi, " + player.getActiveFighter().getName() + " !");

        if (!forced) {
            enemyAttacks();
        }

        return endTurn();
    }

    /**
     * Le joueur tente de fuir. La fuite réussit toujours, sauf contre un boss.
     *
     * @return les messages du tour
     * @throws IllegalStateException si le combat est déjà terminé
     */
    public List<BattleMessage> flee() {
        startTurn();

        if (enemy.isBoss()) {
            say("Impossible de fuir une soutenance !");
        } else {
            result = BattleResult.FLED;
            say("Tu prends la fuite.");
            player.ensureActiveIsStanding();
        }

        return List.copyOf(messages);
    }

    /**
     * Calcule les dégâts d'une attaque qui touche.
     *
     * <p>Formule : puissance × attaque ÷ (défense × {@value #DEFENSE_FACTOR}),
     * multipliée par l'efficacité du type de la compétence contre le type de la
     * cible. Une attaque fait toujours au moins 1 dégât.</p>
     *
     * @param attacker combattant qui attaque
     * @param defender combattant qui subit
     * @param skill    compétence utilisée
     * @return les dégâts, au moins 1
     */
    public static int computeDamage(Fighter attacker, Fighter defender, Skill skill) {
        double multiplier = skill.getType().getMultiplierAgainst(defender.getType());
        int defense = Math.max(1, defender.getDefense());
        double raw = (double) skill.getPower() * attacker.getAttack() / (defense * DEFENSE_FACTOR);

        return Math.max(1, (int) Math.round(raw * multiplier));
    }

    /** Vérifie que le combat continue et efface les messages du tour précédent. */
    private void startTurn() {
        if (isOver()) {
            throw new IllegalStateException("The battle is already over.");
        }
        messages.clear();
    }

    /**
     * Commence une action de l'EpiMon actif (attaque, objet, capture).
     *
     * @return l'EpiMon actif
     * @throws IllegalStateException si le combat est terminé ou si l'EpiMon actif est K.O.
     */
    private Fighter startAction() {
        startTurn();

        Fighter active = player.getActiveFighter();
        if (!active.isAlive()) {
            throw new IllegalStateException("The active fighter is knocked out: switch first.");
        }
        return active;
    }

    /** L'ennemi attaque l'EpiMon actif avec la compétence choisie par sa stratégie. */
    private void enemyAttacks() {
        Fighter target = player.getActiveFighter();
        strike(enemy, target, enemy.chooseMove(target));
    }

    /**
     * Un combattant en attaque un autre : test de précision, puis dégâts.
     *
     * @param attacker combattant qui attaque
     * @param defender combattant visé
     * @param skill    compétence utilisée
     */
    private void strike(Fighter attacker, Fighter defender, Skill skill) {
        say(attacker.getName() + " utilise " + skill.getName() + endOfSentence(skill.getName()));

        if (random.nextInt(100) >= skill.getAccuracy()) {
            say("L'attaque échoue.");
            return;
        }

        AIStrategy strategyBefore = enemy.getAIStrategy();
        int damage = computeDamage(attacker, defender, skill);
        defender.takeDamage(damage);
        say(defender.getName() + " perd " + damage + " PV." + effectiveness(skill, defender));

        if (enemy.isAlive() && enemy.getAIStrategy() != strategyBefore) {
            say(enemy.getName() + " change de stratégie !");
        }
    }

    /**
     * @param skill    compétence utilisée
     * @param defender combattant visé
     * @return la phrase sur l'efficacité du type, vide si l'attaque est neutre
     */
    private String effectiveness(Skill skill, Fighter defender) {
        if (skill.getType().isStrongAgainst(defender.getType())) {
            return " C'est super efficace !";
        }
        if (skill.getType().isWeakAgainst(defender.getType())) {
            return " Ce n'est pas très efficace.";
        }
        return "";
    }

    /**
     * Termine le tour : regarde qui est K.O. En cas de victoire, l'EpiMon actif
     * gagne l'expérience. Si toute l'équipe est K.O., le combat est perdu.
     *
     * @return une copie des messages du tour
     */
    private List<BattleMessage> endTurn() {
        Fighter active = player.getActiveFighter();

        if (!enemy.isAlive()) {
            result = BattleResult.VICTORY;
            say(enemy.getName() + " est corrigé !");
            giveXp(active);
        } else if (!player.hasFighterAlive()) {
            result = BattleResult.DEFEAT;
            say("Toute ton équipe est K.O.");
        } else if (!isOver() && !active.isAlive()) {
            say(active.getName() + " est K.O. Choisis un autre EpiMon.");
        }

        return List.copyOf(messages);
    }

    /** Donne l'expérience de l'ennemi à un EpiMon et annonce une éventuelle montée de niveau. */
    private void giveXp(Fighter fighter) {
        int levelsGained = fighter.gainXp(enemy.getXpReward());
        say(fighter.getName() + " gagne " + enemy.getXpReward() + " XP.");

        if (levelsGained > 0) {
            say(fighter.getName() + " passe au niveau " + fighter.getLevel() + " !");
        }
    }

    /**
     * @param skillName nom d'une compétence
     * @return {@code " !"}, ou rien si le nom finit déjà par une ponctuation
     */
    private String endOfSentence(String skillName) {
        char last = skillName.charAt(skillName.length() - 1);
        return last == '?' || last == '!' || last == '.' ? "" : " !";
    }

    /** Ajoute un message avec les points de vie actuels de l'EpiMon actif et de l'ennemi. */
    private void say(String text) {
        messages.add(new BattleMessage(text, player.getActiveFighter().getHp(), enemy.getHp()));
    }
}
