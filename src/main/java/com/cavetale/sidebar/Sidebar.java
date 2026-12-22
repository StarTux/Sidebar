package com.cavetale.sidebar;

import com.cavetale.core.event.hud.PlayerHudEntry;
import com.cavetale.core.font.DefaultFont;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.NonNull;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import static net.kyori.adventure.text.Component.empty;

/**
 * The actual sidebar for one player.
 */
@Getter
public final class Sidebar {
    protected Scoreboard scoreboard;
    protected Objective objective;
    private final List<SidebarLine> lines = new ArrayList<>();
    private int cursor = 0;
    private boolean visible = true;

    protected void enable(Player player) {
        this.scoreboard = Bukkit.getServer().getScoreboardManager().getNewScoreboard();
        Team team = scoreboard.registerNewTeam("Sidebar");
        team.addEntry(player.getName());
        if (!player.getScoreboard().equals(scoreboard)) {
            player.setScoreboard(scoreboard);
        }
    }

    protected void disable(Player player) {
        if (player.getScoreboard().equals(scoreboard)) {
            player.setScoreboard(Bukkit.getServer().getScoreboardManager().getMainScoreboard());
        }
    }

    public void newLine(@NonNull Component display) {
        SidebarLine line;
        if (cursor == lines.size()) {
            line = new SidebarLine(this, lines.size());
            lines.add(line);
            line.enable();
        } else {
            line = lines.get(cursor);
        }
        cursor += 1;
        line.now = display;
    }

    /**
     * Clear all lines.
     */
    public void clear() {
        for (SidebarLine line : lines) {
            line.now = empty();
        }
        cursor = 0;
    }

    public void reset() {
        for (SidebarLine line : lines) {
            line.disable();
        }
        lines.clear();
        cursor = 0;
    }

    public void show() {
        visible = true;
    }

    public void hide() {
        visible = false;
        reset();
        removeObjective();
    }

    /**
     * Accept a new set of entries.
     */
    protected void update(List<PlayerHudEntry> entries) {
        if (entries.isEmpty()) {
            removeObjective();
            reset();
            return;
        }
        if (objective == null) {
            objective = scoreboard.registerNewObjective("sidebar", Criteria.DUMMY, DefaultFont.CAVETALE.asComponent(), RenderType.INTEGER);
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        Collections.sort(entries);
        final List<Component> newLines = new ArrayList<>();
        for (int i = 0; i < entries.size(); i += 1) {
            if (i > 0) newLines.add(empty());
            newLines.addAll(entries.get(i).getLines());
        }
        // Trailing blank lines would be created and removed every tick
        while (!newLines.isEmpty() && empty().equals(newLines.getLast())) {
            newLines.removeLast();
        }
        clear();
        for (Component line : newLines) {
            newLine(line);
        }
        // Remove only one line per tick. This is deliberate, so the
        // sidebar shrinks gradually instead of collapsing at once when
        // a plugin removes its lines.
        if (!lines.isEmpty() && lines.getLast().isEmpty()) {
            lines.removeLast().disable();
        }
        // Update all visible lines
        for (SidebarLine line : lines) {
            line.update();
        }
    }

    private void removeObjective() {
        if (objective == null) return;
        objective.unregister();
        objective = null;
    }
}
