package ac.eva.poisonedcapes.util;

import kong.unirest.core.*;
import kong.unirest.core.json.JSONArray;
import kong.unirest.core.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Blocking;

@Slf4j
public class ZendeskUploader {
    public static final ZendeskUploader INSTANCE = new ZendeskUploader();
    private static final String ZENDESK_BASE_URL = "https://feedbackppe.minecraft.net";
    private static final String ZENDESK_HOST = "minecraftfeedback1526510002.zendesk.com";
    private static final String WEB_WIDGET_URL = "https://ekr.zdassets.com/compose/web_widget/" + ZENDESK_HOST;
    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:147.0) Gecko/20100101 Firefox/147.0";
    private static final String SMOOCH_CLIENT_ID = "null";
    private static final String SMOOCH_SDK = "web/zendesk/1.0.0+sha.10dd8b4";
    private static final String CLIENT_ID = "c78b99d1a67e4b20a2760e74cff68c15";
    private static final String DUMMY_INFO_URL = "edusupportppe.minecraft.net";
    private static final String APP_USER_ID = "69271931e52d02212210f1c6";
    private static final String SESSION_ID = "a65f7efda39049c583af9f638050ed42";
    private static final JSONObject CLIENT_INFO = new JSONObject()
        .put("vendor", "zendesk")
        .put("sdkVersion", "0.1")
        .put("URL", DUMMY_INFO_URL)
        .put("userAgent", USER_AGENT)
        .put("referrer", "")
        .put("browserLanguage", "en-GB")
        .put("currentUrl", ZENDESK_BASE_URL + "/hc/en-us")
        .put("currentTitle", "");

    private final UnirestInstance httpClient = Unirest.spawnInstance();
    private SessionContext context;
    private WebWidgetConfig config;

    @Blocking
    public String uploadAsset(byte[] bytes, String fileName) {
        String conversationBase = ZENDESK_BASE_URL + "/sc/sdk/v2/apps/" + this.config.appId() + "/conversations/" + context.conversationId;
        JSONObject author = new JSONObject()
            .put("role", "appUser")
            .put("appUserId", APP_USER_ID)
            .put("sessionId", SESSION_ID)
            .put(
                "client",
                new JSONObject()
                    .put("platform", "web")
                    .put("id", CLIENT_ID)
                    .put("integrationId", this.config.integrationId())
                    .put("info", CLIENT_INFO)
            );

        HttpResponse<JsonNode> uploadRes = httpClient.post(conversationBase + "/files")
            .basicAuth(context.userId(), context.sessionToken())
            .multiPartContent()
            .field("author", author.toString(), "application/json")
            .field("message", "{}", "application/json")
            .field("source", bytes, ContentType.create("image/png"), fileName)
            .asJson();

        HttpResponse<JsonNode> messagesRes = httpClient.get(conversationBase + "/messages")
            .basicAuth(context.userId(), context.sessionToken())
            .asJson();

        String messageId = uploadRes.getBody().getObject().getString("messageId");
        JSONArray messages = messagesRes.getBody().getObject().getJSONArray("messages");

        for (Object rawMessage : messages) {
            if (!(rawMessage instanceof JSONObject message)) continue;
            if (!message.getString("_id").equals(messageId)) continue;

            String url = message.getString("mediaUrl").replaceAll("https://" + ZENDESK_HOST, ZENDESK_BASE_URL);
            log.info("Uploaded asset to {}", url);
            return url;
        }

        throw new IllegalStateException("No message found that matched ID " + messageId);
    }

    @Blocking
    public SessionContext createLiveChatSession() {
        this.config = fetchWebWidgetConfig();
        httpClient.config()
            .addDefaultHeader("User-Agent", USER_AGENT)
            .addDefaultHeader("x-smooch-appid", this.config.appId())
            .addDefaultHeader("x-smooch-clientid", SMOOCH_CLIENT_ID)
            .addDefaultHeader("x-smooch-sdk", SMOOCH_SDK);

        JSONObject body = new JSONObject()
            .put("intent", "conversation:start")
            .put("locale", "en-us")
            .put(
                "client",
                new JSONObject()
                    .put("platform", "web")
                    .put("id", CLIENT_ID)
                    .put("integrationId", this.config.integrationId())
                    .put("info", CLIENT_INFO)
            );

        String url = ZENDESK_BASE_URL + "/sc/sdk/v2/apps/" + this.config.appId() + "/appusers";
        HttpResponse<JsonNode> res = httpClient.post(url)
            .contentType("application/json")
            .body(body)
            .asJson();

        JSONObject object = res.getBody().getObject();
        String userId = object.getJSONObject("appUser").getString("_id");
        String sessionToken = object.getString("sessionToken");
        String conversationId = object.getJSONArray("conversations").getJSONObject(0).getString("_id");

        this.context = new SessionContext(userId, sessionToken, conversationId);
        return this.context;
    }

    @Blocking
    private WebWidgetConfig fetchWebWidgetConfig() {
        HttpResponse<JsonNode> res = httpClient.get(WEB_WIDGET_URL).asJson();
        JSONObject object = res.getBody().getObject();
        for (Object rawProduct : object.getJSONArray("products")) {
            if (!(rawProduct instanceof JSONObject product)) continue;
            if (!product.getString("name").equals("web_widget")) continue;

            JSONObject messenger = product.getJSONObject("bootstrap")
                .getJSONObject("config")
                .getJSONObject("messenger");

            String integrationId = messenger.getString("integrationId");
            String appId = messenger.getString("appId");
            log.info("Fetched web widget config: integrationId={}, appId={}", integrationId, appId);
            return new WebWidgetConfig(integrationId, appId);
        }

        throw new IllegalStateException("No web_widget product found");
    }

    private record WebWidgetConfig(
        String integrationId,
        String appId
    ) {}

    public record SessionContext(
        String userId,
        String sessionToken,
        String conversationId
    ) {}
}
