package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.settings.MessagesSettings;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

@RequiredArgsConstructor
public class MessageCommands {
    private final VelocityEngine velocityEngine;

    @Command(names = {"t", "tell", "mp", "msg", "m"}, description = "Envoyer un message privé")
    public void messageCommand(Player player, @Param(name = "joueur") Player target, @Param(name = "message", wildcard = true) String message) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (playerProfile == null || targetProfile == null || isMessageBlocked(player, playerProfile, targetProfile)) {
            return;
        }

        VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);
        VelocityPlayer velocityTarget = velocityEngine.getPlayerHandler().getPlayer(target);
        velocityTarget.setReply(player.getUniqueId());
        velocityPlayer.setReply(target.getUniqueId());

        sendMessage(playerProfile, player, targetProfile, target, message);
    }

    @Command(names = {"r", "reply"}, description = "Répondre à un message privé")
    public void replyCommand(Player player, @Param(name = "message", wildcard = true) String message) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }
        VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

        if (velocityPlayer.getReply() == null) {
            player.sendMessage(CC.prefix("§cTu n'as personne à qui répondre.", CC.AKIRA_PREFIX));
            return;
        }

        Player target = velocityEngine.getServer().getPlayer(velocityPlayer.getReply()).orElse(null);
        if (target == null) {
            player.sendMessage(CC.prefix("§cTu n'as personne à qui répondre.", CC.AKIRA_PREFIX));
            return;
        }

        Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null) {
            return;
        }

        if (isMessageBlocked(player, playerProfile, targetProfile)) {
            return;
        }

        VelocityPlayer velocityTarget = velocityEngine.getPlayerHandler().getPlayer(target);

        velocityTarget.setReply(player.getUniqueId());
        velocityPlayer.setReply(target.getUniqueId());

        sendMessage(playerProfile, player, targetProfile, target, message);
    }

    private boolean isMessageBlocked(Player player, Profile playerProfile, Profile targetProfile) {
        if (playerProfile.getRanks().isModerator()) {
            return false;
        }

        if (playerProfile.getBlocks().isIgnored(targetProfile.getName())) {
            player.sendMessage(CC.prefix("§cTu ne peux pas envoyer de messages à un joueur que tu ignores.", CC.AKIRA_PREFIX));
            return true;
        }

        if (targetProfile.getBlocks().isIgnored(playerProfile.getName())) {
            player.sendMessage(CC.prefix("§cTu ne peux pas envoyer de messages à ce joueur.", CC.AKIRA_PREFIX));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.prefix("§cTu ne peux pas envoyer de messages à ce joueur.", CC.AKIRA_PREFIX));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !targetProfile.getFriends().isFriend(playerProfile.getUniqueId())) {
            player.sendMessage(CC.prefix("§cTu ne peux pas envoyer de messages à ce joueur.", CC.AKIRA_PREFIX));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.prefix("§cTu as désactivé tes messages privés.", CC.AKIRA_PREFIX));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.prefix("§cTu dois être ami avec ce joueur pour lui envoyer un message.", CC.AKIRA_PREFIX));
            return true;
        }

        if (!playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

            long muteExpirationDate = velocityPlayer.getExpirationDate();
            String reason = velocityPlayer.getReason();
            if (reason != null && muteExpirationDate != -1L) {
                if (System.currentTimeMillis() >= muteExpirationDate) {
                    velocityPlayer.removeMute();
                    return false;
                }

                player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText(" §6§lAKIRA §7▎ §cTu as été réduit au silence."));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText("  §7■ §cRaison: §7" + reason + "."));
                player.sendMessage(CC.parseText("  §7■ §cDurée: §7" + TimeUtil.compactedDuration(muteExpirationDate - System.currentTimeMillis())));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText(" §f[§c?§f] §cIl s'agit d'une erreur ?"));
                player.sendMessage(CC.parseText(" §f[§4☰§f] §cFais une réclamation sur notre §4Discord§c."));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                return true;
            }
        }

        return false;
    }

    private void sendMessage(Profile playerProfile, Player player, Profile targetProfile, Player target, String message) {
        Rank playerRank = playerProfile.getDisplayRank();
        Rank targetRank = targetProfile.getDisplayRank();

        String playerPrefix = playerRank.getPrefix() + (playerRank.isSpaceAfterPrefix() ? " " : "");
        String targetPrefix = targetRank.getPrefix() + (targetRank.isSpaceAfterPrefix() ? " " : "");

        TextComponent.Builder playerComponent = Component.text()
                .append(CC.parseText(playerPrefix + playerProfile.getDisplayName()))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + playerProfile.getDisplayName() + " "))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§eClique pour répondre à ce message.")));

        TextComponent.Builder targetComponent = Component.text()
                .append(CC.parseText(targetPrefix + targetProfile.getDisplayName()))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + targetProfile.getDisplayName() + " "))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§eClique pour répondre à ce message.")));

        Component playerFinalComponent = Component.text().append(CC.parseText("§8▎ §7Envoyé à ")).append(targetComponent).append(CC.parseText(" §8» §f" + message)).build();
        Component targetFinalComponent = Component.text().append(CC.parseText("§8▎ §7Reçu de ")).append(playerComponent).append(CC.parseText(" §8» §f" + message)).build();

        player.sendMessage(playerFinalComponent);
        target.sendMessage(targetFinalComponent);
    }

    @Command(names = "msgoff", description = "Désactiver les messages privés")
    public void disableMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.NOBODY);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix("§fTu as §cdésactivé §fla réception de messages privés.", CC.AKIRA_PREFIX));
    }

    @Command(names = "msgon", description = "Activer les messages privés")
    public void enableMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.EVERYONE);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix("§fTu as §aactivé §ftes messages privés.", CC.AKIRA_PREFIX));

    }

    @Command(names = "msgfriends", description = "Activer les messages privés")
    public void friendsMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.FRIENDS);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix("§fTu as §aactivé §ftes messages privés pour tes §damis§f.", CC.AKIRA_PREFIX));
    }
}
