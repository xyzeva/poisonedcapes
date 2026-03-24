package ac.eva.poisonedcapes.util;

import com.google.gson.JsonObject;
import lombok.experimental.UtilityClass;
import ac.eva.poisonedcapes.PoisonedCapesPlugin;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@UtilityClass
public class TexturesUtil {
    public String getTextureBlob(String skinUrl, String capeUrl) {
        JsonObject textures = new JsonObject();

        JsonObject skin = new JsonObject();
        skin.addProperty("url", skinUrl);

        JsonObject cape = new JsonObject();
        cape.addProperty("url", capeUrl);
        textures.add("SKIN", skin);
        textures.add("CAPE", cape);

        JsonObject root = new JsonObject();
        root.add("textures", textures);

        byte[] serialized = PoisonedCapesPlugin.GSON.toJson(root).getBytes(StandardCharsets.UTF_8);
        return new String(Base64.getEncoder().encode(serialized), StandardCharsets.UTF_8);
    }

    public String getSkinUrlFromBlob(String blob) {
        return decodeBlob(blob).get("textures").getAsJsonObject().get("SKIN").getAsJsonObject().get("url").getAsString();
    }

    public String getCapeUrlFromBlob(String blob) {
        return decodeBlob(blob).get("textures").getAsJsonObject().get("CAPE").getAsJsonObject().get("url").getAsString();
    }

    private JsonObject decodeBlob(String blob) {
        String json = new String(Base64.getDecoder().decode(blob), StandardCharsets.UTF_8);
        return PoisonedCapesPlugin.GSON.fromJson(json, JsonObject.class);
    }
}
