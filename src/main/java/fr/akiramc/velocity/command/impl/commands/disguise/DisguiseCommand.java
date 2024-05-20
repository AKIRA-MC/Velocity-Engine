package fr.akiramc.velocity.command.impl.commands.disguise;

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
import fr.akiramc.shared.protocol.impl.disguise.BukkitDisguisePacket;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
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
    @Command(names = {"undisguise", "und", "ud"}, weight = RankWeight.VIP_PLUS, async = true)
    public void undisguise(Player sender) {
        Optional<ServerConnection> playerServer = sender.getCurrentServer();
        if (playerServer.isPresent() && !playerServer.get().getServerInfo().getName().startsWith("Lobby-")) {
            sender.sendMessage(CC.error("Vous devez être dans le lobby pour utiliser cette commande."));
            return;
        }

        ClientProfile profile = (ClientProfile) velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        ClientProfileDisguise profileDisguise = profile.getDisguise();
        ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();
        UUID oldUniqueId = profileDisguise.getUniqueId();

        if (!profile.getDisguise().isDisguised()) {
            sender.sendMessage(CC.error("Vous n'êtes pas disguise."));
            return;
        }

        UUID fakeUniqueId = profileDisguise.getUniqueId();
        String fakeName = profileDisguise.getName();

        profileDisguise.setDisguised(false);
        profileDisguise.setUniqueId(profile.getUniqueId());
        profileDisguise.setName(profile.getName());
        profileDisguise.setTextureValue(profile.getTextureValue());
        profileDisguise.setTextureSignature(profile.getTextureSignature());
        profileHandler.saveProfile(profile);

        GameProfile gameProfile = sender.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        protocolHandler.sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), fakeName, fakeUniqueId));
        protocolHandler.sendPacket(new BukkitDisguisePacket(sender.getUniqueId(), profileDisguise, oldUniqueId));

        sender.sendMessage(CC.error("Vous avez enlevé votre §4disguise§c."));
        sender.sendMessage(CC.fromLegacy(" §4⚠ §fVous devez §achanger §fde serveur pour actualiser votre §cskin§f de votre point de vue."));
    }

    @SneakyThrows
    @Command(names = {"nick", "disguise", "d"}, weight = RankWeight.VIP_PLUS, async = true)
    public void disguise(Player sender, @Param(name = "name", baseValue = " ") String name) {
        Optional<ServerConnection> playerServer = sender.getCurrentServer();
        if (playerServer.isPresent() && !playerServer.get().getServerInfo().getName().startsWith("Lobby-")) {
            sender.sendMessage(CC.error("Vous devez être dans le lobby pour utiliser cette commande."));
            return;
        }

        if (name.length() > 16) {
            sender.sendMessage(CC.error("Le nom ne peut pas dépasser 16 caractères."));
            return;
        }

        if (name.isBlank()) {
            name = "Siphano";
        }

        if (velocityEngine.getClientAPI().getProfileHandler().hasProfile(name)) {
            sender.sendMessage(CC.error("Un joueur avec ce pseudo s'est déjà connecté."));
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().getDisguiseFakeProfiles().containsKey(name.toLowerCase())) {
            sender.sendMessage(CC.error("Un joueur avec ce pseudo est déjà disguise."));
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
            sender.sendMessage(CC.error("Impossible de trouver un joueur avec ce pseudo."));
            return;
        }

        if (textureValue == null || textureSignature == null) {
            sender.sendMessage(CC.error("Impossible de trouver un joueur avec ce pseudo."));
            return;
        }

        if (!sender.isActive()) {
            sender.sendMessage(CC.error("Vous devez être connecté pour utiliser cette commande."));
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().getDisguiseFakeProfiles().containsKey(name.toLowerCase())) {
            sender.sendMessage(CC.error("Un joueur avec ce pseudo est déjà disguise."));
            return;
        }

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        ClientProfileDisguise profileDisguise = profile.getDisguise();
        if (profileDisguise.isDisguised()) {
            protocolHandler.sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), profileDisguise.getName(), profileDisguise.getUniqueId()));
        }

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

        protocolHandler.sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), name, uniqueId, textureValue, textureSignature,
                firstConnection, randomPlaytime));
        protocolHandler.sendPacket(new BukkitDisguisePacket(sender.getUniqueId(), profileDisguise, oldUniqueId));

        sender.sendMessage(CC.fromLegacyPrefix("Vous êtes désormais disguise en §a" + name + "§f."));
        sender.sendMessage(CC.fromLegacy(" §4⚠ §fVous devez §achanger §fde serveur pour actualiser votre §cskin§f de votre point de vue."));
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
