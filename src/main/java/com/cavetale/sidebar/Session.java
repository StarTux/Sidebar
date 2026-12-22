package com.cavetale.sidebar;

import com.cavetale.core.event.hud.PlayerHudEvent;
import com.cavetale.core.event.hud.PlayerHudPriority;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.NamedTextColor.*;

@Getter
public final class Session {
    private final SidebarPlugin plugin;
    protected final UUID uuid;
    private final Sidebar sidebar = new Sidebar();
    private final PlayerListDisplay header = new PlayerListDisplay(PlayerListDisplay.Type.HEADER);
    private final PlayerListDisplay footer = new PlayerListDisplay(PlayerListDisplay.Type.FOOTER);
    private final PlayerBossBar bossbar = new PlayerBossBar();

    protected Session(final SidebarPlugin plugin, final Player player) {
        this.plugin = plugin;
        this.uuid = player.getUniqueId();
    }

    protected void enable(Player player) {
        sidebar.enable(player);
    }

    protected void disable(Player player) {
        sidebar.disable(player);
        player.sendPlayerListHeaderAndFooter(empty(), empty());
        bossbar.disable(player);
    }

    protected void tick(Player player) {
        final PlayerHudEvent event = new PlayerHudEvent(player);
        event.callEvent();
        event.header(PlayerHudPriority.LOWEST, plugin.sessions.serverTimeComponent);
        if (!player.getWorld().getGameRuleValue(GameRules.REDUCED_DEBUG_INFO)) {
            event.footer(PlayerHudPriority.DEFAULT, List.of(formatLocation(player.getLocation())));
        }
        if (sidebar.isVisible()) {
            sidebar.update(event.getSidebar());
        }
        updatePlayerList(player, event);
        bossbar.loadEntries(player, event.getBossbar());
    }

    private void updatePlayerList(Player player, PlayerHudEvent event) {
        final boolean headerChanged = header.loadEntries(event.getHeader());
        final boolean footerChanged = footer.loadEntries(event.getFooter());
        if (headerChanged || footerChanged) {
            player.sendPlayerListHeaderAndFooter(header.getDisplay(), footer.getDisplay());
        }
    }

    private static Component formatLocation(Location location) {
        return text(location.getBlockX()
                    + " " + location.getBlockY()
                    + " " + location.getBlockZ()
                    + " " + getFacing(location.getYaw()), GRAY);
    }

    private static String getFacing(float yaw) {
        if (yaw < -157.5f) return "N";
        if (yaw < -112.5f) return "NE";
        if (yaw < -67.5f) return "E";
        if (yaw < -22.5f) return "SE";
        if (yaw < 22.5f) return "S";
        if (yaw < 67.5f) return "SW";
        if (yaw < 112.5f) return "W";
        if (yaw < 157.5f) return "NW";
        return "N";
    }
}
