package ac.eva.poisonedcapes.texture;


import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TextureRepository {
    public static final TextureRepository INSTANCE = new TextureRepository();
    private final Gson gson = new Gson();
    private final List<ProfileProperty> textures;
    private int index = 0;

    private TextureRepository() {
        this.textures = loadTextures();
    }

    public ProfileProperty getNext() {
        return textures.get(index++);
    }

    @SneakyThrows
    private List<ProfileProperty> loadTextures() {
        List<ProfileProperty> loaded = new ArrayList<>();
        String json = getResourceString("accounts.json");
        JsonArray list = gson.fromJson(json, JsonArray.class);
        for (JsonElement account : list) {
            ProfileProperty profile = parseTexture(account.getAsJsonObject());
            loaded.add(profile);
        }

        return Collections.unmodifiableList(loaded);
    }

    private ProfileProperty parseTexture(JsonObject account) {
        JsonObject textures = account.get("properties").getAsJsonArray().get(0).getAsJsonObject();

        return new ProfileProperty(
            "textures",
            textures.get("value").getAsString(),
            textures.get("signature").getAsString()
        );
    }

    @NotNull
    @SneakyThrows
    private static String getResourceString(@NotNull String name) {
        try (InputStream stream = TextureRepository.class.getClassLoader().getResourceAsStream(name)) {
            if (stream == null) {
                throw new IOException("Could not find resource " + name);
            }

            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
