package nebulice.hamster.hashGui.hashgui;

import java.lang.reflect.Constructor;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Montre au joueur un inventaire vide sous le menu ouvert.
 *
 * <p>Seul l'affichage change : ses objets restent dans son inventaire, rien ne peut être perdu ni
 * sauvegardé vide. Paper n'a pas d'API pour ça : dans le menu ouvert côté serveur, les cases du joueur
 * sont remplacées par des cases vides, donc tout renvoi au joueur reste vide. Si une version du jeu
 * change ces classes, le menu s'ouvre avec l'inventaire normal.
 */
final class HiddenInventory {

    private static boolean unavailable;

    private HiddenInventory() {
    }

    /**
     * Vide l'affichage ; à appeler juste après l'ouverture.
     *
     * @param menuSize nombre de cases du menu, avant celles du joueur
     */
    static void hide(Player player, int menuSize) {
        if (unavailable) {
            return;
        }
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            Object menu = handle.getClass().getField("containerMenu").get(handle);
            replaceSlots(menu, menuSize);
            player.updateInventory();
        } catch (ReflectiveOperationException | RuntimeException e) {
            unavailable = true;
            Bukkit.getLogger().warning("[HashGui] Inventaire du joueur non masqué dans les menus : " + e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void replaceSlots(Object menu, int menuSize) throws ReflectiveOperationException {
        ClassLoader loader = menu.getClass().getClassLoader();
        Class<?> container = Class.forName("net.minecraft.world.Container", false, loader);
        Constructor<?> newSlot = Class.forName("net.minecraft.world.inventory.Slot", false, loader)
            .getConstructor(container, int.class, int.class, int.class);
        List<Object> slots = (List<Object>) menu.getClass().getField("slots").get(menu);
        int count = slots.size() - menuSize;
        Object empty = Class.forName("net.minecraft.world.SimpleContainer", true, loader)
            .getConstructor(int.class).newInstance(count);
        for (int i = 0; i < count; i++) {
            Object slot = newSlot.newInstance(empty, i, 0, 0);
            slot.getClass().getField("index").setInt(slot, menuSize + i);
            slots.set(menuSize + i, slot);
        }
    }
}
