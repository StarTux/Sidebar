# Sidebar

Provide a per-player sidebar for plugins to display messages in. Also
manages the player list header and footer, and a boss bar.

## Interface

The plugin calls `PlayerHudEvent` once per tick for every player. The
event is part of the Core plugin, so client plugins only need to
depend on Core. They should listen to the event and add their lines
every time it is called. Lines which are no longer added will
disappear.

```java
import com.cavetale.core.event.hud.PlayerHudEvent;
import com.cavetale.core.event.hud.PlayerHudPriority;
import java.util.List;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import static net.kyori.adventure.text.Component.text;

class EventListener implements Listener {
    @EventHandler
    void onPlayerHud(PlayerHudEvent event) {
        event.sidebar(PlayerHudPriority.DEFAULT, List.of(text("Hello World")));
    }
}
```

The event also accepts lines for the player list via `header()` and
`footer()`, and a boss bar via `bossbar()`.

### Priority

`PlayerHudPriority` determines how high the message will be displayed
in relation to other messages. Only the boss bar with the highest
priority is displayed.

### Display

- The client displays no more than 15 sidebar lines. Anything beyond
  that is cut off, lowest priority first.
- Entries are separated by a blank line.
- When lines are removed, the sidebar shrinks by one line per tick
  instead of collapsing all at once.
- The server time is added to the player list header, and the player's
  coordinates to the footer. The `reduced_debug_info` game rule hides
  the coordinates.

## Commands

Players with permission may disable the sidebar any time. It is
enabled again when they rejoin.

- `/sidebar off` Turn the sidebar off
- `/sidebar on` Turn the sidebar on
- `/sidebar toggle` Turn the sidebar on or off
- `/sidebaradmin view <player>` View everything displayed to a player

## Permissions

Both permissions default to op. Seeing the sidebar does not require
any permission.

- `sidebar.sidebar` Use the `/sidebar` command
- `sidebar.admin` Use the `/sidebaradmin` command
