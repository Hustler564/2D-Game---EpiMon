package com.shadowforge.model.battle;

/**
 * Une ligne du déroulement d'un combat.
 *
 * <p>On garde avec le texte les points de vie de l'EpiMon actif et de l'ennemi au moment
 * où la ligne a été écrite. L'écran peut ainsi afficher les messages un par un
 * avec les bonnes barres de vie.</p>
 *
 * @param text     texte à afficher
 * @param playerHp points de vie de l'EpiMon actif du joueur à ce moment-là
 * @param enemyHp  points de vie de l'ennemi à ce moment-là
 */
public record BattleMessage(String text, int playerHp, int enemyHp) {
}
