package com.shadowforge.model.items;

/**
 * Fabrique des objets du jeu (pattern Factory).
 *
 * <p>Les cartes Tiled ne contiennent qu'un identifiant texte (par exemple
 * {@code "cafe"}). Cette classe est le seul endroit qui sait quel objet
 * correspond à quel identifiant.</p>
 */
public final class ItemFactory {

    /** Café : petit soin. */
    public static final String CAFE = "cafe";

    /** Super café : gros soin. */
    public static final String SUPER_CAFE = "super_cafe";

    /** Clé USB : bonus d'attaque. */
    public static final String CLE_USB = "cle_usb";

    /** Câble RJ45 : bonus de défense. */
    public static final String CABLE_RJ45 = "cable_rj45";

    /** Pull Request : sert à capturer un EpiMon. */
    public static final String PULL_REQUEST = "pull_request";

    private ItemFactory() {
    }

    /**
     * Crée l'objet qui correspond à un identifiant.
     *
     * @param id identifiant de l'objet
     * @return un nouvel objet
     * @throws IllegalArgumentException si l'identifiant est inconnu ou {@code null}
     */
    public static Item create(String id) {
        if (id == null) {
            throw new IllegalArgumentException("Item id cannot be null.");
        }

        return switch (id) {
            case CAFE -> new HealingItem(CAFE, "Café", "Rend 30 PV.", 30);
            case SUPER_CAFE -> new HealingItem(SUPER_CAFE, "Super Café", "Rend 80 PV.", 80);
            case CLE_USB -> new BoostItem(CLE_USB, "Clé USB", "Attaque +3 pour toute la partie.", 3, 0);
            case CABLE_RJ45 -> new BoostItem(CABLE_RJ45, "Câble RJ45", "Défense +3 pour toute la partie.", 0, 3);
            case PULL_REQUEST -> new CaptureItem(PULL_REQUEST, "Pull Request",
                    "Capture un EpiMon affaibli (action CAPTURER en combat).");
            default -> throw new IllegalArgumentException("Unknown item id: " + id);
        };
    }
}
