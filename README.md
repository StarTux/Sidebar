# Sidebar

Provide a per-player sidebar for plugins to display messages in.

## Interface

The plugin calls an event once per tick for every player. Client
plugins should listen to said event and add their lines to the
sidebar.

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

## Commands

Players may disable the sidebar any time.

- `/sidebar off`
- `/sidebar on`
- `/sidebar toggle`

## Permissions

- `sidebar.sidebar` Show the sidebar and gain access to the `/sidebar` command.