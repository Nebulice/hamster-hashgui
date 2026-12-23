package nebulice.hamster.hashGui.hashgui;

import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.Nullable;

/**
 * Image affichée derrière un menu, créée dans le panel (« Textures », fonds de menu).
 *
 * <pre>{@code
 * new HashGui(titre, 6, MenuBackground.of("marchand")).open(joueur);
 * }</pre>
 *
 * <p>Le pack de textures traduit {@code nebulice.menu.<clé>} par l'image, suivie du titre. Un joueur
 * sans le pack voit le menu habituel et son titre : rien à vérifier avant de l'ouvrir.
 *
 * @param key clé du fond dans le panel ; null : menu normal
 */
public record MenuBackground(@Nullable String key) {

    /** Menu normal, sans image. */
    public static final MenuBackground NONE = new MenuBackground(null);

    private static final Pattern KEY = Pattern.compile("[a-z0-9][a-z0-9_]{0,47}");

    /**
     * Fond d'un menu.
     *
     * @param key clé du panel ; null, vide ou invalide : menu normal (jamais d'erreur)
     */
    public static MenuBackground of(@Nullable String key) {
        return key != null && KEY.matcher(key).matches() ? new MenuBackground(key) : NONE;
    }

    /** Vrai si une image est demandée. */
    public boolean isPresent() {
        return this.key != null;
    }

    /**
     * Titre à donner à l'inventaire : l'image puis le titre.
     *
     * @param title titre du menu, affiché tel quel sans le pack
     */
    public Component behind(Component title) {
        if (this.key == null) {
            return title;
        }
        // Blanc : le jeu teinte l'image avec la couleur du texte (gris foncé par défaut dans un coffre)
        return Component.translatable("nebulice.menu." + this.key, withDefaultColor(title))
            .fallback("%s")
            .color(NamedTextColor.WHITE);
    }

    /** Un titre sans couleur garde le gris du jeu au lieu d'hériter du blanc de l'image. */
    private static Component withDefaultColor(Component title) {
        return title.colorIfAbsent(TextColor.color(0x404040));
    }
}
