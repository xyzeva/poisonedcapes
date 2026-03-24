package ac.eva.poisonedcapes.command;

import kong.unirest.core.Unirest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import ac.eva.poisonedcapes.PoisonedCapesPlugin;
import ac.eva.poisonedcapes.poison.PoisonManager;

public class ApplyCapeCommand {
    @Command("poisonedcapes apply <player> <cape>")
    @Permission("poisonedcapes.apply")
    public void applyCape(PlayerSource source, @Argument("player") Player player, @Greedy @Argument("cape") String cape) {
        Bukkit.getScheduler().runTaskAsynchronously(PoisonedCapesPlugin.get(), () -> {
            if (PoisonManager.INSTANCE.isPoisoning(player)) {
                source.source().sendMessage("player " + player.getName() + " is already being poisoned");
                return;
            }

            source.source().sendMessage("poisoning " + player.getName());
            byte[] skinBytes = Unirest.get(player.getPlayerProfile().getTextures().getSkin().toString())
                .asBytes()
                .getBody();

            byte[] capeBytes = Unirest.get(cape)
                .asBytes()
                .getBody();

            PoisonManager.INSTANCE.startPoisoning(player, capeBytes, skinBytes);
            source.source().sendMessage("poisoned " + player.getName());
        });
    }
}
