package fr.akiramc.velocity.server.generation;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.driver.provider.CloudServiceProvider;
import eu.cloudnetservice.driver.service.ServiceInfoSnapshot;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.impl.uhc.WorldType;
import fr.akiramc.velocity.VelocityEngine;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class GenerationHandler implements Runnable {
    public static final char FILE_SEPARATOR = '/';

    private static final String ROOT_FOLDER = "/home/Infrastructure/Saves";
    public static final String STORAGE_FOLDER = ROOT_FOLDER + FILE_SEPARATOR + "worlds";

    public static final String GENERAL_TASK_NAME = "Generation-Default";

    private final VelocityEngine velocityEngine;

    public GenerationHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        velocityEngine.getExecutorService().scheduleAtFixedRate(this, 5, 60, TimeUnit.SECONDS);
    }

    public void run() {
        if (ClientAPI.DEV) {
            return;
        }

        Date date = new Date();
        int hours = date.getHours();
        boolean isGeneration = hours >= 4 && hours < 8;
        CloudServiceProvider cloudServiceProvider = InjectionLayer.ext().instance(CloudServiceProvider.class);

        if (isGeneration) {
            boolean created = cloudServiceProvider.services().stream().anyMatch(serviceInfoSnapshot -> {
                String name = serviceInfoSnapshot.configuration().serviceId().taskName();
                return name.equals(GENERAL_TASK_NAME);
            });

            if (created) {
                return;
            }

            List<UHCMode> modes = velocityEngine.getClientAPI().getModeHandler().getModes()
                    .stream().filter(mode -> mode instanceof UHCMode)
                    .map(mode -> (UHCMode) mode)
                    .filter(uhcMode -> !uhcMode.getWorldTypes().isEmpty())
                    .toList();

            File worldsFile = new File(STORAGE_FOLDER);

            Map<WorldType, UHCMode> modeMap = new HashMap<>();
            modes.forEach(uhcMode -> {
                    modeMap.put(new ArrayList<>(uhcMode.getWorldTypes()).getFirst(), uhcMode);
            });

            Map<WorldType, Integer> worldMap = new HashMap<>();

            if (worldsFile.exists()) {
                for (WorldType worldType : WorldType.values()) {
                    if (worldMap.containsKey(worldType)) {
                        continue;
                    }

                    File worldFolder = new File(STORAGE_FOLDER + FILE_SEPARATOR + worldType.getIdentifier());
                    if (worldFolder.exists()) {
                        File[] files = worldFolder.listFiles();
                        worldMap.put(worldType, files != null ? files.length : 0);
                    }
                }
            }

            ClientAPI clientAPI = velocityEngine.getClientAPI();

            for (Map.Entry<WorldType, Integer> entry : worldMap.entrySet()) {
                WorldType worldType = entry.getKey();
                Integer count = entry.getValue();

                UHCMode mode = modeMap.get(worldType);
                if (mode == null) {
                    continue;
                }

                if (count <= 250) {
                    for (int i = 0; i < 2; i++) {
                        clientAPI.getServerHandler().createServer(GENERAL_TASK_NAME, Map.of(
                                "mode-id", mode.getId()
                        ), (host, integer, s) ->
                                clientAPI.getLogger().info("Generation server created with id " + integer));
                    }
                }
            }
        }
    }
}
