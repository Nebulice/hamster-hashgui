package nebulice.hamster.hashGui.hashgui.listener;

import nebulice.hamster.hashGui.hashgui.SlotMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.plugin.Plugin;

/**
 * Verrouille les {@link SlotMenu} et déclenche leurs actions.
 *
 * <p>Priorité LOWEST : l'événement est annulé avant les ClickListener de HashGui (un par plugin), qui
 * l'ignorent alors au lieu de le réautoriser.
 */
public class SlotMenuListener implements Listener {

    private final Plugin plugin;

    public SlotMenuListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof SlotMenu menu)) {
            return;
        }
        boolean inMenu = event.getClickedInventory() == event.getView().getTopInventory();
        // Le joueur peut ranger ses objets, sauf s'ils sont masqués ou partiraient dans le menu
        if (inMenu || menu.isInventoryHidden() || movesBetween(event.getAction())) {
            event.setCancelled(true);
        }
        if (inMenu && event.getCurrentItem() != null && event.getWhoClicked() instanceof Player player) {
            menu.click(player, event.getClick(), event.getCurrentItem(), event.getSlot());
        }
    }

    private static boolean movesBetween(InventoryAction action) {
        return action == InventoryAction.MOVE_TO_OTHER_INVENTORY || action == InventoryAction.COLLECT_TO_CURSOR;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof SlotMenu menu
            && (menu.isInventoryHidden()
                || event.getRawSlots().stream().anyMatch(slot -> slot < menu.getTotalSize()))) {
            event.setCancelled(true);
        }
    }

    /** Menu fermé : le joueur revoit ses objets (ou le menu suivant, s'il en ouvre un autre). */
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof SlotMenu menu && menu.isInventoryHidden()
            && event.getPlayer() instanceof Player player && this.plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(this.plugin, player::updateInventory);
        }
    }
}
