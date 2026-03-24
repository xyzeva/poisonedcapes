package ac.eva.poisonedcapes.poison;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Blocking;
import ac.eva.poisonedcapes.PoisonedCapesPlugin;
import ac.eva.poisonedcapes.texture.TextureRepository;
import ac.eva.poisonedcapes.util.CachePoisonUtil;
import ac.eva.poisonedcapes.util.TexturesUtil;
import ac.eva.poisonedcapes.util.ZendeskUploader;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class PoisonManager {
    public static final PoisonManager INSTANCE = new PoisonManager();
    private final Map<UUID, PoisonedPlayer> poisonedPlayers = new ConcurrentHashMap<>();

    @Blocking
    public void startPoisoning(Player player, byte[] capeBytes, byte[] skinBytes) {
        if (this.isPoisoning(player)) {
            log.warn("tried to poison player that is already being poisoned, this will not work (player={})", player.getName());
            return;
        }

        ProfileProperty poisonedPlayer = TextureRepository.INSTANCE.getNext();
        log.info("Using textures {} for player {}.", poisonedPlayer.getValue(), player.getName());

        String originalSkinUrl = TexturesUtil.getSkinUrlFromBlob(poisonedPlayer.getValue());
        String originalCapeUrl = TexturesUtil.getCapeUrlFromBlob(poisonedPlayer.getValue());

        String uploadedSkinUrl = ZendeskUploader.INSTANCE.uploadAsset(
            skinBytes,
            getBaseName(originalSkinUrl) + ".png"
        );

        String uploadedCapeUrl = ZendeskUploader.INSTANCE.uploadAsset(
            capeBytes,
            getBaseName(originalCapeUrl) + ".png"
        );

        poisonedPlayers.put(player.getUniqueId(), new PoisonedPlayer(uploadedSkinUrl, uploadedCapeUrl));

        for (Player toPoison : Bukkit.getOnlinePlayers()) {
            CachePoisonUtil.sendPoisonedHead(toPoison, uploadedSkinUrl, uploadedCapeUrl);
        }

        PlayerProfile playerProfile = player.getPlayerProfile();
        playerProfile.setProperty(poisonedPlayer);

        Bukkit.getScheduler().runTaskLater(PoisonedCapesPlugin.get(), () -> player.setPlayerProfile(playerProfile), 10L);
    }

    public boolean isPoisoning(Player player) {
        return poisonedPlayers.containsKey(player.getUniqueId());
    }

    public void stopPoisoning(Player player) {
        if (!this.isPoisoning(player)) return;
        // TODO Consider restoring the original PlayerProfile, if the player is still online
        poisonedPlayers.remove(player.getUniqueId());
    }

    public void sendAllPoisonPayloadsToPlayer(Player player) {
        poisonedPlayers.forEach((uuid, texturePair) ->
            CachePoisonUtil.sendPoisonedHead(player, texturePair.skinUrl(), texturePair.capeUrl())
        );
    }

    private String getBaseName(String url) {
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private record PoisonedPlayer(
        String skinUrl,
        String capeUrl
    ) {}
}
