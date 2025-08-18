package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.settings.MessagesSettings;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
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

    @Command(names = {"tell", "mp", "msg", "m"}, description = "Envoyer un message privé")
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
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_one_to_reply"));
            return;
        }

        Player target = velocityEngine.getServer().getPlayer(velocityPlayer.getReply()).orElse(null);
        if (target == null) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_one_to_reply"));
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
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "cannot_message_ignored_player"));
            return true;
        }

        if (targetProfile.getBlocks().isIgnored(playerProfile.getName())) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "cannot_message_this_player"));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "cannot_message_this_player"));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !targetProfile.getFriends().isFriend(playerProfile.getUniqueId())) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "cannot_message_this_player"));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "your_messages_disabled"));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "must_be_friends_to_message"));
            return true;
        }

        if (!playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);
            Punishment punishment = velocityPlayer.getPunishment(BukkitServerType.ALL, PunishmentType.MUTE);

            if (punishment != null) {
                player.sendMessage(velocityEngine.getStaffHandler().getMuteComponent(player.getUniqueId(), punishment));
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
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translate(player, "click_to_reply")));

        TextComponent.Builder targetComponent = Component.text()
                .append(CC.parseText(targetPrefix + targetProfile.getDisplayName()))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + targetProfile.getDisplayName() + " "))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translate(target, "click_to_reply")));

        Component playerFinalComponent = Component.text().append(CC.translate(player, "message_sent_to")).append(targetComponent).append(CC.parseText(" §8» §f" + message)).build();
        Component targetFinalComponent = Component.text().append(CC.translate(target, "message_received_from")).append(playerComponent).append(CC.parseText(" §8» §f" + message)).build();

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
        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "messages_disabled"));
    }

    @Command(names = "msgon", description = "Activer les messages privés")
    public void enableMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.EVERYONE);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "messages_enabled"));

    }

    @Command(names = "msgfriends", description = "Activer les messages privés")
    public void friendsMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.FRIENDS);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "messages_enabled_friends_only"));
    }
}
