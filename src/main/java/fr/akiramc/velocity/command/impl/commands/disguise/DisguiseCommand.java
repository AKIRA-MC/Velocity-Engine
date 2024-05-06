package fr.akiramc.velocity.command.impl.commands.disguise;

import com.google.gson.JsonObject;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.util.GameProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.ReflectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class DisguiseCommand {
    private final VelocityEngine velocityEngine;

    @SneakyThrows
    @Command(names = {"undisguise", "und", "ud"}, weight = RankWeight.VIP_PLUS, async = true)
    public void undisguise(Player sender) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        ProfileDisguise profileDisguise = profile.getDisguise();
        ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();
        if (profileDisguise.isDisguiseOnUpdate() && !profileDisguise.isDisguised()) {
            profileDisguise.setDisguiseOnUpdate(false);
            profileDisguise.setDisguised(false);
            profileHandler.saveProfile(profile);

            GameProfile gameProfile = sender.getGameProfile();
            ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());
            API.getProtocolHandler().sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), profileDisguise.getName(), profileDisguise.getUniqueId(),
                    null, null, -1, -1));

            sender.sendMessage(CC.error("Vous avez enlevé votre disguise."));
            return;
        }

        if (!profile.getDisguise().isDisguised()) {
            sender.sendMessage(CC.error("Vous n'êtes pas disguise."));
            return;
        }

        profileDisguise.setDisguised(true);
        profileDisguise.setDisguiseOnUpdate(true);
        profileHandler.saveProfile(profile);

        GameProfile gameProfile = sender.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());
        API.getProtocolHandler().sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), profileDisguise.getName(), profileDisguise.getUniqueId(),
                null, null, -1, -1));

        sender.sendMessage(CC.error("Vous avez enlevé votre disguise."));
        sender.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                " §8» §fVous devez changer de serveur pour que votre disguise soit enlevé complètement."
        ));
        sender.showTitle(Title.title(
                CC.fromLegacy("§4§l⚠ §c§lDisguise §4§l⚠"),
                CC.fromLegacy("§7Changez de serveur pour §aactualiser")
        ));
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

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getDisguise().isDisguised() || profile.getDisguise().isDisguiseOnUpdate()) {
            ProfileDisguise profileDisguise = profile.getDisguise();
            String dName = profileDisguise.getName();
            UUID dUniqueId = profileDisguise.getUniqueId();

            profileDisguise.setDisguised(true);
            profileDisguise.setDisguiseOnUpdate(true);

            ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();
            profileHandler.saveProfile(profile);

            GameProfile gameProfile = sender.getGameProfile();
            ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());
            API.getProtocolHandler().sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), dName, dUniqueId,
                    null, null, -1, -1));
        }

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
            name = texture.get("name").getAsString();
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

        ProfileDisguise profileDisguise = profile.getDisguise();
        profileDisguise.setDisguised(false);
        profileDisguise.setDisguiseOnUpdate(true);
        profileDisguise.setUniqueId(uniqueId);
        profileDisguise.setName(name);
        profileDisguise.setTextureValue(textureValue);
        profileDisguise.setTextureSignature(textureSignature);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        GameProfile gameProfile = sender.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", name);

        long firstConnection = 1703959728000L + (long) (Math.random() * (System.currentTimeMillis() - 1703959728000L));
        long randomPlaytime = 4 * 60 * 60 * 1000 + (long) (Math.random() * (2 * 24 * 60 * 60 * 1000 - 4 * 60 * 60 * 1000));
        API.getProtocolHandler().sendPacket(new PlayerDisguisePacket(sender.getUniqueId(), name, uniqueId,
                textureValue, textureSignature, firstConnection, randomPlaytime));
        //API.getProtocolHandler().sendPacket(new BukkitDisguisePacket(sender.getUniqueId(), name));

        sender.sendMessage(CC.fromLegacyPrefix("Vous êtes désormais disguise en §a" + name + "§f."));
        sender.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                " §8» §fVous devez changer de serveur pour que votre disguise soit visible."
        ));
        sender.showTitle(Title.title(
                CC.fromLegacy("§4§l⚠ §c§lDisguise §4§l⚠"),
                CC.fromLegacy("§7Changez de serveur pour §aactualiser")
        ));

        velocityEngine.getServer().getScheduler().buildTask(velocityEngine, () -> {
            if (sender.isActive()) {
                sender.showTitle(Title.title(
                        CC.fromLegacy(" "),
                        CC.fromLegacy(" ")
                ));
            }
        }).delay(2, TimeUnit.SECONDS);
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
