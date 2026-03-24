package ac.eva.poisonedcapes.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ac.eva.poisonedcapes.PoisonedCapesPlugin;

@UtilityClass
public class CachePoisonUtil {
    public static void sendPoisonedHead(Player player, String skinUrl, String capeUrl) {
        // filename.split(".")[0]
        Bukkit.getScheduler().runTask(PoisonedCapesPlugin.get(), () -> {
            ItemDisplay itemDisplay = player.getWorld().spawn(player.getLocation(), ItemDisplay.class);

            itemDisplay.setPersistent(false);
            itemDisplay.setVisibleByDefault(false);

            itemDisplay.setTransformation(new Transformation(
                new Vector3f(0, 0, 0),
                new Quaternionf(0, 0, 0, 0),
                new Vector3f(0.0011f, 0.0011f, 0.0011f),
                new Quaternionf(0, 0, 0, 0)
            ));

            ItemStack headStack = new ItemStack(Material.PLAYER_HEAD, 1);
            headStack.editMeta(SkullMeta.class, meta -> {
                PlayerProfile profile = player.getPlayerProfile();

                profile.getProperties().removeIf(property -> property.getName().equals("textures"));
                profile.getProperties().add(new ProfileProperty(
                    "textures",
                    TexturesUtil.getTextureBlob(skinUrl, capeUrl)
                ));

                meta.setPlayerProfile(profile);
            });

            itemDisplay.setItemStack(headStack);
            player.showEntity(PoisonedCapesPlugin.get(), itemDisplay);

            Bukkit.getScheduler().runTaskLater(PoisonedCapesPlugin.get(), itemDisplay::remove, 5L);
        });
    }
}
