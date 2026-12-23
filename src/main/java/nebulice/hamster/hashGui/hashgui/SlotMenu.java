package nebulice.hamster.hashGui.hashgui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nebulice.hamster.hashGui.hashgui.handler.click.ClickHandler;
import nebulice.hamster.hashGui.hashitem.HashItem;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/**
 * Menu dont chaque action est attachée à sa case, pour ce menu et ce joueur seulement.
 *
 * <pre>{@code
 * SlotMenu menu = new SlotMenu(titre, 3, MenuBackground.of("maison"), true);
 * menu.setItem(13, new HashItem(Material.EMERALD).addClickHandler(…));
 * menu.open(joueur);
 * }</pre>
 *
 * <p>À préférer à {@link HashGui} : celui-ci retrouve les actions par le nom de l'objet, donc deux
 * boutons renommés pareil se mélangent. Ne pas appeler {@code HashItem.build(guiManager)} ici.
 * L'écouteur est posé par {@code HashGuiManager.setup()} ; sans lui, enregistrer
 * {@link nebulice.hamster.hashGui.hashgui.listener.SlotMenuListener} une seule fois.
 */
public class SlotMenu extends HashGui {

    private final Map<Integer, List<ClickHandler>> handlers = new HashMap<>();
    private final boolean inventoryHidden;
    private int page;

    /**
     * Menu à cases.
     *
     * @param rows lignes, de 1 à 6
     * @param inventoryHidden vrai : le joueur voit son inventaire vide tant que le menu est ouvert
     */
    public SlotMenu(Component title, int rows, MenuBackground background, boolean inventoryHidden) {
        super(title, rows, background);
        this.inventoryHidden = inventoryHidden;
    }

    @Override
    public void open(Player player) {
        super.open(player);
        if (this.inventoryHidden && player.getOpenInventory().getTopInventory().getHolder() == this) {
            HiddenInventory.hide(player, this.getTotalSize());
        }
    }

    @Override
    public HashGui setItem(int index, HashItem item) {
        List<ClickHandler> clicks = item.getClickHandlers();
        this.handlers.put(index, clicks == null ? List.of() : List.copyOf(clicks));
        return super.setItem(index, item);
    }

    /** Pose un objet déjà prêt, affiché tel quel, avec ses actions. */
    protected void setReady(int index, ItemStack item, List<ClickHandler> clicks) {
        this.handlers.put(index, List.copyOf(clicks));
        super.setItem(index, item);
    }

    @Override
    public HashGui removeItem(int index) {
        this.handlers.remove(index);
        return super.removeItem(index);
    }

    /** Vide le menu, actions comprises, avant de le remplir de nouveau. */
    public void clear() {
        this.handlers.clear();
        this.getInventory().clear();
    }

    /** Page affichée par la liste du menu (à partir de 0). */
    public int page() {
        return this.page;
    }

    /** Change de page ; au menu de se remplir de nouveau ensuite. */
    public void page(int number) {
        this.page = Math.max(0, number);
    }

    /** Vrai si le joueur voit son inventaire vide. */
    public boolean isInventoryHidden() {
        return this.inventoryHidden;
    }

    /** Exécute les actions de la case ; sans effet si elle est décorative. */
    public void click(Player player, ClickType type, ItemStack item, int slot) {
        for (ClickHandler handler : this.handlers.getOrDefault(slot, List.of())) {
            if (handler.getClickTypes().contains(type)) {
                handler.getClickAction().execute(player, this, item, slot);
            }
        }
    }
}
