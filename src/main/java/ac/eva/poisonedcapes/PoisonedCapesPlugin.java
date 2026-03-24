package ac.eva.poisonedcapes;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.paper.util.sender.PaperSimpleSenderMapper;
import org.incendo.cloud.paper.util.sender.Source;
import ac.eva.poisonedcapes.command.ApplyCapeCommand;
import ac.eva.poisonedcapes.listener.PlayerPoisonListener;
import ac.eva.poisonedcapes.util.ZendeskUploader;

@Slf4j
public class PoisonedCapesPlugin extends JavaPlugin {
    public static final Gson GSON = new Gson();

    private static PoisonedCapesPlugin INSTANCE;

    @Override
    public void onEnable() {
        INSTANCE = this;
        PaperCommandManager<Source> commandManager = PaperCommandManager.builder(PaperSimpleSenderMapper.simpleSenderMapper())
            .executionCoordinator(ExecutionCoordinator.asyncCoordinator())
            .buildOnEnable(this);

        AnnotationParser<Source> annotationParser = new AnnotationParser<>(commandManager, Source.class);
        annotationParser.parse(new ApplyCapeCommand());

        Bukkit.getPluginManager().registerEvents(new PlayerPoisonListener(), this);

        log.info("Obtaining zendesk session...");
        ZendeskUploader.SessionContext session = ZendeskUploader.INSTANCE.createLiveChatSession();
        log.info("Obtained zendesk session (uid={})", session.userId());
    }

    public static PoisonedCapesPlugin get() {
        return INSTANCE;
    }
}
