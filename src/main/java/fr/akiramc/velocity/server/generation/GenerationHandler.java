package fr.akiramc.velocity.server.generation;

import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.driver.provider.CloudServiceProvider;
import eu.cloudnetservice.driver.service.ServiceInfoSnapshot;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.velocity.VelocityEngine;

import java.io.File;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class GenerationHandler implements Runnable {
    public static final char FILE_SEPARATOR = '/';
    public static final String NORMAL_MAP_IDENTIFIER = "normal";
    public static final String ALTERNATIVE_MAP_IDENTIFIER = "alternative";

    private static final String ROOT_FOLDER = "/home/Infrastructure/Supervisor/Saves";
    public static final String STORAGE_FOLDER = ROOT_FOLDER + FILE_SEPARATOR + "worlds";

    public static final String GENERAL_TASK_NAME = "Generation-Default";
    public static final String ALTERNATIVE_TASK_NAME = "Generation-Alternative";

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
                return name.equals(GENERAL_TASK_NAME) || name.equals(ALTERNATIVE_TASK_NAME);
            });

            if (created) {
                return;
            }

            int normalFilesSize = 0;
            int alternativeFilesSize = 0;
            File worldsFile = new File(STORAGE_FOLDER);
            if (worldsFile.exists()) {
                File normalFolder = new File(STORAGE_FOLDER + FILE_SEPARATOR + NORMAL_MAP_IDENTIFIER);
                File alternativeFolder = new File(STORAGE_FOLDER + FILE_SEPARATOR + ALTERNATIVE_MAP_IDENTIFIER);
                if (normalFolder.exists()) {
                    File[] files = normalFolder.listFiles();
                    if (files != null) {
                        normalFilesSize = files.length;
                    }
                }

                if (alternativeFolder.exists()) {
                    File[] files = alternativeFolder.listFiles();
                    if (files != null) {
                        alternativeFilesSize = files.length;
                    }
                }
            }

            ClientAPI clientAPI = velocityEngine.getClientAPI();
            if (normalFilesSize <= 250) {
                for (int i = 0; i < 1; i++) {
                    clientAPI.getServerHandler()
                            .createServer(GENERAL_TASK_NAME, (host, integer, s) ->
                            clientAPI.getLogger().info("General server created with id " + integer));
                }
            }

            if (alternativeFilesSize <= 250) {
                for (int i = 0; i < 1; i++) {
                    clientAPI.getServerHandler().createServer(ALTERNATIVE_TASK_NAME, (host, integer, s) ->
                            clientAPI.getLogger().info("Alternative server created with id " + integer));
                }
            }
        }
    }
}
