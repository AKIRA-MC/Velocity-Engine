package fr.akiramc.velocity.server.generation;

import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.driver.provider.CloudServiceProvider;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.impl.uhc.WorldType;
import fr.akiramc.velocity.VelocityEngine;
import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class GenerationHandler implements Runnable {

    public static final char FILE_SEPARATOR = '/';
    private static final String ROOT_FOLDER = "/home/Infrastructure/Saves";
    public static final String STORAGE_FOLDER = "/home/Infrastructure/Saves/worlds";
    public static final String GENERAL_TASK_NAME = "Generation-Default";
    private static final int MAX_WORLDS_PER_TYPE = 250;
    private static final int SERVERS_TO_CREATE = 2;
    private static final int GENERATION_START_HOUR = 4;
    private static final int GENERATION_END_HOUR = 8;

    private final VelocityEngine velocityEngine;

    public GenerationHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        velocityEngine.getExecutorService().scheduleAtFixedRate(this, 5L, 60L, TimeUnit.SECONDS);
    }

    @Override
    public void run() {
        if (ClientAPI.DEV) {
            return;
        }

        if (!isGenerationTime()) {
            return;
        }

        if (isGenerationServerAlreadyRunning()) {
            return;
        }

        createGenerationServers();
    }

    private boolean isGenerationTime() {
        int currentHour = LocalDateTime.now().getHour();
        return currentHour >= GENERATION_START_HOUR && currentHour < GENERATION_END_HOUR;
    }

    private boolean isGenerationServerAlreadyRunning() {
        CloudServiceProvider cloudServiceProvider = InjectionLayer.ext().instance(CloudServiceProvider.class);
        return cloudServiceProvider.services().stream()
                .anyMatch(serviceInfoSnapshot -> {
                    String taskName = serviceInfoSnapshot.configuration().serviceId().taskName();
                    return GENERAL_TASK_NAME.equals(taskName);
                });
    }

    private void createGenerationServers() {
        List<UHCMode> uhcModes = getUHCModes();
        Map<WorldType, UHCMode> worldTypeToModeMap = buildWorldTypeToModeMap(uhcModes);
        Map<WorldType, Integer> worldCounts = getWorldCounts();

        ClientAPI clientAPI = this.velocityEngine.getClientAPI();

        for (Map.Entry<WorldType, Integer> entry : worldCounts.entrySet()) {
            WorldType worldType = entry.getKey();
            Integer count = entry.getValue();
            UHCMode mode = worldTypeToModeMap.get(worldType);

            if (mode == null || count > MAX_WORLDS_PER_TYPE) {
                continue;
            }

            for (int i = 0; i < SERVERS_TO_CREATE; i++) {
                Map<String, String> properties = Map.of("mode-id", mode.getId());
                clientAPI.getServerHandler().createServer(
                        GENERAL_TASK_NAME,
                        properties,
                        (host, serverId, serverName) ->
                                clientAPI.getLogger().info("Generation server created with id " + serverId)
                );
            }
        }
    }

    private List<UHCMode> getUHCModes() {
        return this.velocityEngine.getClientAPI()
                .getModeHandler()
                .getModes()
                .stream()
                .filter(mode -> mode instanceof UHCMode)
                .map(mode -> (UHCMode) mode)
                .filter(uhcMode -> !uhcMode.getWorldTypes().isEmpty())
                .toList();
    }

    private Map<WorldType, UHCMode> buildWorldTypeToModeMap(List<UHCMode> uhcModes) {
        Map<WorldType, UHCMode> modeMap = new HashMap<>();
        for (UHCMode uhcMode : uhcModes) {
            if (!uhcMode.getWorldTypes().isEmpty()) {
                WorldType firstWorldType = uhcMode.getWorldTypes().iterator().next();
                modeMap.put(firstWorldType, uhcMode);
            }
        }
        return modeMap;
    }

    private Map<WorldType, Integer> getWorldCounts() {
        Map<WorldType, Integer> worldCounts = new HashMap<>();
        File worldsFile = new File(STORAGE_FOLDER);

        if (!worldsFile.exists()) {
            return worldCounts;
        }

        for (WorldType worldType : WorldType.values()) {
            File worldFolder = new File(STORAGE_FOLDER + "/" + worldType.getIdentifier());

            if (!worldFolder.exists()) {
                continue;
            }

            File[] files = worldFolder.listFiles();
            int fileCount = (files != null) ? files.length : 0;
            worldCounts.put(worldType, fileCount);
        }

        return worldCounts;
    }
}