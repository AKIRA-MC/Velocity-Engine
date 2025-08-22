package fr.akiramc.velocity.server.disguise;

import com.google.gson.JsonObject;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.util.GameProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.modules.disguise.ClientProfileDisguise;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.ReflectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class DisguiseCommand {
    private final VelocityEngine velocityEngine;

    @SneakyThrows
    @Command(names = {"undisguise", "und", "ud"}, weight = RankWeight.VIP_PLUS)
    public void removeDisguiseCommand(Player sender) {
        Optional<ServerConnection> playerServer = sender.getCurrentServer();
        if (playerServer.isPresent() && !playerServer.get().getServerInfo().getName().startsWith("Lobby-")) {
            sender.sendMessage(CC.prefix("§cTu dois être dans le lobby pour utiliser cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        ClientProfile profile = (ClientProfile) velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (!profile.getDisguise().isDisguised()) {
            sender.sendMessage(CC.prefix("§cTu n'es pas en disguise.", CC.AKIRA_PREFIX));
            return;
        }

        removeDisguise(sender, profile);
        sender.sendMessage(CC.prefix("§cVous avez enlevé votre §4disguise§c.", CC.AKIRA_PREFIX));
        sender.sendMessage(CC.parseText(" §4⚠ §fVous devez §achanger §fde serveur pour actualiser votre §cskin§f de votre point de vue."));
    }

    @SneakyThrows
    @Command(names = {"nick", "disguise", "d"}, weight = RankWeight.VIP_PLUS)
    public void setDisguiseCommand(Player sender, @Param(name = "name", baseValue = " ") String name) {
        Optional<ServerConnection> playerServer = sender.getCurrentServer();
        if (true) {
            sender.sendMessage(CC.prefix("This feature will arrive in 1 or 2 days.", CC.AKIRA_PREFIX));
            return;
        }

        if (playerServer.isPresent() && !playerServer.get().getServerInfo().getName().startsWith("Lobby-")) {
            sender.sendMessage(CC.prefix("§cTu dois être dans le lobby pour utiliser cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(sender);
        if (System.currentTimeMillis() - velocityPlayer.getLatestDisguise() <= 5_000) {
            sender.sendMessage(CC.prefix("§cVous devez attendre 5 secondes entre chaque disguise.", CC.AKIRA_PREFIX));
            return;
        }

        velocityPlayer.setLatestDisguise(System.currentTimeMillis());
        if (name.length() > 16) {
            sender.sendMessage(CC.prefix("§cLe nom ne peut pas dépasser 16 caractères.", CC.AKIRA_PREFIX));
            return;
        }

        if (name.isBlank()) {
            name = "Siphano";
        }

        if (velocityEngine.getClientAPI().getProfileHandler().hasProfile(name)) {
            sender.sendMessage(CC.prefix("§cUn joueur avec ce pseudo s'est déjà connecté.", CC.AKIRA_PREFIX));
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().getDisguiseFakeProfiles().containsKey(name.toLowerCase())) {
            sender.sendMessage(CC.prefix("§cUn joueur avec ce pseudo est déjà disguise.", CC.AKIRA_PREFIX));
            return;
        }

        ClientProfile profile = (ClientProfile) velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());

        UUID uniqueId;
        String textureValue;
        String textureSignature;

        try {
            String uuidBody = loadBodyFromURL("https://api.mojang.com/users/profiles/minecraft/" + name + "/");
            uniqueId = UUID.fromString(formatUuidString(MongoCollection.GSON.fromJson(uuidBody, JsonObject.class).get("id").getAsString()));

            String textureBody = loadBodyFromURL("https://sessionserver.mojang.com/session/minecraft/profile/" + uniqueId + "?unsigned=false");
            JsonObject texture = MongoCollection.GSON.fromJson(textureBody, JsonObject.class).getAsJsonArray("properties")
                    .get(0).getAsJsonObject();
            textureValue = texture.get("value").getAsString();
            textureSignature = texture.get("signature").getAsString();
        } catch (Exception e) {
            sender.sendMessage(CC.prefix("§cImpossible de trouver un joueur avec ce pseudo.", CC.AKIRA_PREFIX));
            return;
        }

        if (textureValue == null || textureSignature == null) {
            sender.sendMessage(CC.prefix("§cImpossible de trouver un joueur avec ce pseudo.", CC.AKIRA_PREFIX));
            return;
        }

        if (!sender.isActive()) {
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().getDisguiseFakeProfiles().containsKey(name.toLowerCase())) {
            sender.sendMessage(CC.prefix("§cUn joueur avec ce pseudo est déjà disguise.", CC.AKIRA_PREFIX));
            return;
        }

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        ClientProfileDisguise profileDisguise = profile.getDisguise();
        UUID oldUniqueId = profileDisguise.isDisguised() ? profileDisguise.getUniqueId() : sender.getUniqueId();

        profileDisguise.setDisguised(true);
        profileDisguise.setUniqueId(uniqueId);
        profileDisguise.setName(name);
        profileDisguise.setTextureValue(textureValue);
        profileDisguise.setTextureSignature(textureSignature);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        GameProfile gameProfile = sender.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", name);

        long firstConnection = 1703959728000L + (long) (Math.random() * (System.currentTimeMillis() - 1703959728000L));
        long randomPlaytime = 4 * 60 * 60 * 1000 + (long) (Math.random() * (2 * 24 * 60 * 60 * 1000 - 4 * 60 * 60 * 1000));

        protocolHandler.sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), name, oldUniqueId, uniqueId, profileDisguise,
                textureValue, textureSignature, firstConnection, randomPlaytime, false));

        sender.sendMessage(CC.prefix("Vous êtes désormais disguise en §a" + name + "§f.", CC.AKIRA_PREFIX));
        sender.sendMessage(CC.parseText(" §4⚠ §fVous devez §achanger §fde serveur pour actualiser votre §cskin§f de votre point de vue."));
    }

    private void removeDisguise(Player player, ClientProfile profile) {
        ClientProfileDisguise profileDisguise = profile.getDisguise();
        ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();
        UUID oldUniqueId = profileDisguise.getUniqueId();
        String oldName = profileDisguise.getName();

        profileDisguise.setDisguised(false);
        profileDisguise.setUniqueId(profile.getUniqueId());
        profileDisguise.setName(profile.getName());
        profileDisguise.setTextureValue(profile.getTextureValue());
        profileDisguise.setTextureSignature(profile.getTextureSignature());
        profileHandler.saveProfile(profile);

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        protocolHandler.sendPacket(new PlayerDisguisePacket(player.getUniqueId(), oldName, oldUniqueId, oldUniqueId, profileDisguise, false));
    }

    private static String formatUuidString(String uuidString) {
        return uuidString.substring(0, 8) + "-" +
                uuidString.substring(8, 12) + "-" +
                uuidString.substring(12, 16) + "-" +
                uuidString.substring(16, 20) + "-" +
                uuidString.substring(20);
    }

    private String loadBodyFromURL(String url) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.connect();

            return new String(connection.getInputStream().readAllBytes());
        } catch (Exception e) {
            return null;
        }
    }
}
