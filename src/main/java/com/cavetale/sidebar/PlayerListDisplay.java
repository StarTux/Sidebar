package com.cavetale.sidebar;

import com.cavetale.core.event.hud.PlayerHudEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.newline;
import static net.kyori.adventure.text.JoinConfiguration.separator;

/**
 * Text displayed above or below the player list, visible when a
 * player hits TAB.
 */
@Getter
@RequiredArgsConstructor
final class PlayerListDisplay {
    private final Type type;
    private List<Component> lines = new ArrayList<>();
    private Component display = empty();

    /**
     * Accept a new set of entries.
     *
     * @return true if the display changed and must be sent to the
     *   player, false otherwise.
     */
    protected boolean loadEntries(List<PlayerHudEntry> entries) {
        Collections.sort(entries);
        List<Component> newLines = new ArrayList<>();
        for (PlayerHudEntry entry : entries) {
            if (type == Type.FOOTER) newLines.add(empty());
            newLines.addAll(entry.getLines());
            if (type == Type.HEADER) newLines.add(empty());
        }
        lines = newLines;
        Component newDisplay = join(separator(newline()), lines);
        if (display.equals(newDisplay)) return false;
        display = newDisplay;
        return true;
    }

    enum Type {
        FOOTER,
        HEADER;
    }
}
