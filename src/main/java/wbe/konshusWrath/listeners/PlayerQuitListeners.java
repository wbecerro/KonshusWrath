package wbe.konshusWrath.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import wbe.konshusWrath.KonshusWrath;

public class PlayerQuitListeners implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void removeBoostsOnQuit(PlayerQuitEvent event) {
        if(KonshusWrath.bloodMoonActive != null) {
            KonshusWrath.utilities.deactivateChanceBoosts(event.getPlayer(), KonshusWrath.bloodMoonActive);
        }
    }
}
