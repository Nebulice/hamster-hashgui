package nebulice.hamster.hashGui.hashgui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class MenuBackgroundTest {

    private static final Component TITLE = Component.text("Marchand");

    @Test
    void imageThenTitleWithTheTitleAsFallback() {
        TranslatableComponent title =
            assertInstanceOf(TranslatableComponent.class, MenuBackground.of("marchand").behind(TITLE));
        assertEquals("nebulice.menu.marchand", title.key());
        assertEquals("%s", title.fallback());
        assertEquals(NamedTextColor.WHITE, title.color());
    }

    @Test
    void titleKeepsItsColorOrTheGameGrey() {
        MenuBackground background = MenuBackground.of("marchand");
        TranslatableComponent plain = (TranslatableComponent) background.behind(TITLE);
        assertEquals(0x404040, plain.arguments().getFirst().asComponent().color().value());
        TranslatableComponent red =
            (TranslatableComponent) background.behind(TITLE.color(NamedTextColor.RED));
        assertEquals(NamedTextColor.RED, red.arguments().getFirst().asComponent().color());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "Marchand", "a b", "../x", "_a"})
    void noKeyMeansANormalMenu(String key) {
        MenuBackground background = MenuBackground.of(key);
        assertFalse(background.isPresent());
        assertSame(TITLE, background.behind(TITLE));
    }

    @Test
    void validKeyIsPresent() {
        assertTrue(MenuBackground.of("marchand_2").isPresent());
    }
}
