package com.cavetale.sidebar;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public final class PlayerListFooter extends PlayerListDisplay {
    public PlayerListFooter() {
        super(Type.FOOTER);
    }

    @Override
    protected void send(Player player, Component message) {
        player.sendPlayerListFooter(message);
    }
}
