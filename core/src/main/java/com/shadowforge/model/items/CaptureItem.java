package com.shadowforge.model.items;

import com.shadowforge.model.entities.Fighter;

/**
 * Objet de capture (la Pull Request).
 *
 * <p>Il se range dans le sac comme les autres objets, mais il n'a pas d'effet
 * sur un combattant : il sert uniquement à l'action CAPTURER d'un combat
 * (voir {@code Battle.capture()}).</p>
 */
public class CaptureItem extends Item {

    /**
     * @param id          identifiant de l'objet
     * @param name        nom affiché
     * @param description description affichée dans le sac
     */
    public CaptureItem(String id, String name, String description) {
        super(id, name, description);
    }

    /** Un objet de capture ne s'utilise jamais directement sur un combattant. */
    @Override
    public boolean canUse(Fighter target) {
        return false;
    }

    /**
     * @throws IllegalStateException toujours : la capture passe par le combat
     */
    @Override
    public String use(Fighter target) {
        throw new IllegalStateException("A capture item is only used by the CAPTURE action of a battle.");
    }
}
