package com.shadowforge.model.items;

import com.shadowforge.model.entities.Fighter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le sac du joueur : pour chaque sorte d'objet, combien il en possède.
 *
 * <p>On stocke l'identifiant de l'objet et une quantité. L'objet lui-même est
 * créé par {@link ItemFactory} au moment où on s'en sert.</p>
 */
public class Inventory {

    private final Map<String, Integer> quantities = new LinkedHashMap<>();

    /**
     * Ajoute un exemplaire d'un objet.
     *
     * @param itemId identifiant de l'objet
     * @throws IllegalArgumentException si l'identifiant est inconnu
     */
    public void add(String itemId) {
        ItemFactory.create(itemId);
        quantities.merge(itemId, 1, Integer::sum);
    }

    /**
     * @param itemId identifiant de l'objet
     * @return le nombre d'exemplaires possédés, 0 si aucun
     */
    public int getQuantity(String itemId) {
        return quantities.getOrDefault(itemId, 0);
    }

    /** @return les identifiants des objets possédés, dans l'ordre où ils ont été trouvés */
    public List<String> getItemIds() {
        return new ArrayList<>(quantities.keySet());
    }

    /** @return le nombre total d'objets dans le sac */
    public int getTotalCount() {
        int total = 0;
        for (int quantity : quantities.values()) {
            total += quantity;
        }
        return total;
    }

    /** @return {@code true} si le sac est vide */
    public boolean isEmpty() {
        return quantities.isEmpty();
    }

    /**
     * Indique si un objet peut être utilisé maintenant.
     *
     * @param itemId identifiant de l'objet
     * @param target combattant qui recevrait l'effet
     * @return {@code true} si le joueur possède l'objet et qu'il servirait à quelque chose
     */
    public boolean canUse(String itemId, Fighter target) {
        return getQuantity(itemId) > 0 && ItemFactory.create(itemId).canUse(target);
    }

    /**
     * Utilise un objet : applique son effet et retire un exemplaire du sac.
     *
     * @param itemId identifiant de l'objet
     * @param target combattant qui reçoit l'effet
     * @return la phrase qui décrit l'effet
     * @throws IllegalStateException si l'objet n'est pas dans le sac ou ne servirait à rien
     */
    public String use(String itemId, Fighter target) {
        if (!canUse(itemId, target)) {
            throw new IllegalStateException("This item cannot be used now: " + itemId);
        }

        String text = ItemFactory.create(itemId).use(target);
        remove(itemId);
        return text;
    }

    /**
     * Retire un exemplaire d'un objet du sac, sans appliquer son effet.
     *
     * @param itemId identifiant de l'objet
     * @throws IllegalStateException si l'objet n'est pas dans le sac
     */
    public void remove(String itemId) {
        int quantity = getQuantity(itemId);
        if (quantity == 0) {
            throw new IllegalStateException("This item is not in the bag: " + itemId);
        }

        if (quantity == 1) {
            quantities.remove(itemId);
        } else {
            quantities.put(itemId, quantity - 1);
        }
    }
}
