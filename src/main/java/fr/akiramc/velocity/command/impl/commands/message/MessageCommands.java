package fr.akiramc.velocity.command.impl.commands.message;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.settings.MessagesSettings;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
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
import net.kyori.adventure.text.format.NamedTextColor;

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
            player.sendMessage(CC.error("Vous n'avez personne à qui répondre."));
            return;
        }

        Player target = velocityEngine.getServer().getPlayer(velocityPlayer.getReply()).orElse(null);
        if (target == null) {
            player.sendMessage(CC.error("Vous n'avez personne à qui répondre."));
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
            player.sendMessage(CC.error("Vous ignorez ce joueur."));
            return true;
        }

        if (targetProfile.getBlocks().isIgnored(playerProfile.getName())) {
            player.sendMessage(CC.error("Vous ne pouvez pas envoyer de messages à ce joueur."));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.error("Vous ne pouvez pas envoyer de messages à ce joueur."));
            return true;
        }

        if (targetProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !targetProfile.getFriends().isFriend(playerProfile.getUniqueId())) {
            player.sendMessage(CC.error("Vous ne pouvez pas envoyer de messages à ce joueur."));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.NOBODY) {
            player.sendMessage(CC.error("Vous avez désactivé vos messages privés."));
            return true;
        }

        if (playerProfile.getSettings().getMessagesSettings() == MessagesSettings.FRIENDS
                && !playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.error("Vous avez désactivé vos messages privés."));
            return true;
        }

        if (!playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

            long muteExpirationDate = velocityPlayer.getExpirationDate();
            String reason = velocityPlayer.getReason();
            if (reason != null && muteExpirationDate != -1L) {
                if (System.currentTimeMillis() >= muteExpirationDate) {
                    velocityPlayer.setReason(null);
                    velocityPlayer.setExpirationDate(-1L);
                    return false;
                }

                player.sendMessage(CC.prefix()
                        .append(Component.text("Vous êtes actuellement mute pour ", NamedTextColor.WHITE))
                        .append(Component.text(reason, NamedTextColor.RED))
                        .append(Component.text(" pendant ", NamedTextColor.WHITE))
                        .append(Component.text(TimeUtil.compactedDuration(muteExpirationDate - System.currentTimeMillis()), NamedTextColor.RED))
                        .append(Component.text(".", NamedTextColor.WHITE))
                        .build());
                return true;
            }
        }

        return false;
    }

    private void sendMessage(Profile playerProfile, Player player, Profile targetProfile, Player target, String message) {
        Rank playerRank = playerProfile.getRanks().getActiveGrant().getRank();
        Rank targetRank = targetProfile.getRanks().getActiveGrant().getRank();

        String playerPrefix = playerRank.getPrefix() + (playerRank.isSpaceAfterPrefix() ? " " : "");
        String targetPrefix = targetRank.getPrefix() + (targetRank.isSpaceAfterPrefix() ? " " : "");

        TextComponent.Builder playerComponent = Component.text()
                .append(CC.fromLegacy(playerPrefix + playerProfile.getName()))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + playerProfile.getName() + " "))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Cliquez pour répondre à ce message.", NamedTextColor.GRAY))
                        .build()));

        TextComponent.Builder targetComponent = Component.text()
                .append(CC.fromLegacy(targetPrefix + targetProfile.getName()))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + targetProfile.getName() + " "))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Cliquez pour répondre à ce message.", NamedTextColor.GRAY))
                        .build()));

        player.sendMessage(CC.prefix()
                .append(Component.text("Envoyé à ", NamedTextColor.GRAY))
                .append(targetComponent.build())
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(Component.text(message, NamedTextColor.WHITE)));

        target.sendMessage(CC.prefix()
                .append(Component.text("Reçu de ", NamedTextColor.GRAY))
                .append(playerComponent.build())
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(Component.text(message, NamedTextColor.WHITE)));

        velocityEngine.getStaffHandler().sendSocialSpyMessage(playerRank, playerPrefix, playerProfile, targetRank, targetPrefix, targetProfile, message);
    }

    @Command(names = "msgoff", description = "Désactiver les messages privés")
    public void disableMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.NOBODY);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez ", NamedTextColor.WHITE))
                .append(Component.text("désactivé", NamedTextColor.RED))
                .append(Component.text(" vos messages privés.", NamedTextColor.WHITE)));
    }

    @Command(names = "msgon", description = "Activer les messages privés")
    public void enableMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.EVERYONE);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez ", NamedTextColor.WHITE))
                .append(Component.text("activé", NamedTextColor.GREEN))
                .append(Component.text(" vos messages privés.", NamedTextColor.WHITE)));

    }

    @Command(names = "msgfriends", description = "Activer les messages privés")
    public void friendsMessagesCommand(Player player) {
        Profile playerProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        playerProfile.getSettings().setMessagesSettings(MessagesSettings.FRIENDS);
        API.getProfileHandler().saveProfile(playerProfile);
        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez ", NamedTextColor.WHITE))
                .append(Component.text("activé", NamedTextColor.GREEN))
                .append(Component.text(" vos messages privés pour vos ", NamedTextColor.WHITE))
                .append(Component.text("amis", NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(".", NamedTextColor.WHITE)));

    }
}
