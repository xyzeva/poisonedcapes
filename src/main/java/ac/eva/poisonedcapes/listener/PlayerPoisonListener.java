package ac.eva.poisonedcapes.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ac.eva.poisonedcapes.poison.PoisonManager;

public class PlayerPoisonListener implements Listener {
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        PoisonManager.INSTANCE.sendAllPoisonPayloadsToPlayer(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        PoisonManager.INSTANCE.stopPoisoning(event.getPlayer());
    }
}
