package com.shadowforge.model.battle;

/** État d'un combat. */
public enum BattleResult {

    /** Le combat continue. */
    ONGOING,

    /** L'ennemi n'a plus de points de vie : le joueur gagne le combat. */
    VICTORY,

    /** Toute l'équipe du joueur est K.O. : la partie est perdue. */
    DEFEAT,

    /** Le joueur a capturé l'ennemi avec une Pull Request : il rejoint son équipe. */
    CAPTURED,

    /** Le joueur a pris la fuite. */
    FLED
}
