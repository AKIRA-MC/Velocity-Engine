package fr.akiramc.velocity.server.staff;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltAddPacket;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltRemovePacket;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.protocol.*;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.protocol.staff.StaffBroadcastListener;
import fr.akiramc.velocity.server.commands.IpsCommand;
import fr.akiramc.velocity.server.staff.commands.moderation.ModerationCommands;
import fr.akiramc.velocity.server.staff.commands.punishment.VelocityPunishmentListener;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.StringUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.List;
import java.util.UUID;

public class StaffHandler {
    private final VelocityEngine velocityEngine;

    public StaffHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        CommandHandler commandHandler = velocityEngine.getCommandHandler();
        commandHandler.registerCommands(new IpsCommand(velocityEngine));
        commandHandler.registerCommands(new ModerationCommands(velocityEngine));

        ProtocolHandler protocolHandler = velocityEngine.getClientAPI().getProtocolHandler();
        protocolHandler.registerAdapter(StaffBroadcastPacket.class, new StaffBroadcastListener(velocityEngine));

        VelocityPunishmentListener punishmentListener = new VelocityPunishmentListener(velocityEngine, this);
        protocolHandler.registerAdapter(PunishmentAddPacket.class, punishmentListener);
        protocolHandler.registerAdapter(PunishmentUpdatePacket.class, punishmentListener);
        protocolHandler.registerAdapter(PunishmentRemovePacket.class, punishmentListener);

        protocolHandler.registerAdapter(ProfileAltRemovePacket.class, punishmentListener);
        protocolHandler.registerAdapter(ProfileAltAddPacket.class, punishmentListener);
    }

    public void chat(Player player, String message) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        Rank rank = profile.getRanks().getActiveGrant().getRank();

        if (player.getCurrentServer().isEmpty()) {
            return;
        }

        ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "@");
        HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT,
                Component.text("Envoyer un nouveau message dans la modération.", NamedTextColor.YELLOW));
        HoverEvent<Component> userHoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.text("Grade : ", NamedTextColor.GRAY)
                .append(CC.parseText(rank.getPrefix()))
                .append(Component.newline())
                .append(Component.text("Serveur : ", NamedTextColor.GRAY))
                .append(Component.text(player.getCurrentServer().get().getServerInfo().getName(), NamedTextColor.YELLOW)));
        Component preMessage = Component.text("┃ ", NamedTextColor.GOLD, TextDecoration.BOLD).hoverEvent(hoverEvent).clickEvent(clickEvent)
                .append(Component.text("Mod", NamedTextColor.YELLOW, TextDecoration.BOLD).hoverEvent(hoverEvent).clickEvent(clickEvent))
                .append(Component.text(" » ", NamedTextColor.GRAY).hoverEvent(hoverEvent).clickEvent(clickEvent));

        Component userInfo = CC.parseText(rank.getPrefix().substring(0, 2) +
                player.getUsername()).hoverEvent(userHoverEvent).clickEvent(clickEvent);

        TextComponent.Builder endMessage1 = Component.text().append(Component.text(" » ",
                NamedTextColor.DARK_GRAY).hoverEvent(hoverEvent).clickEvent(clickEvent));
        TextComponent.Builder endMessage2 = Component.text().append(Component.text(message.trim(),
                NamedTextColor.AQUA).hoverEvent(hoverEvent).clickEvent(clickEvent));
        Component component = Component.empty()
                .append(preMessage)
                .append(userInfo)
                .append(endMessage1)
                .append(endMessage2);

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile target = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (target == null) {
                continue;
            }

            if (target.getRanks().isModerator() && target.getStaff().isStaffChat()) {
                allPlayer.sendMessage(component);
            }
        }
    }

    public Component getBanComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridBan = !punishment.getPlayer().equals(playerId);

        List<String> banMessage;
        if (gridBan) {
            banMessage = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    "§c§lAKIRA Network",
                    "§fTu ne peux pas te connecter car tu as partagé ton compte",
                    "§fou utilisé le compte d'un autre joueur qui a été banni.",
                    "§f",
                    "§e§l» §fRaison: §bBan Evasion §7(§3" + reason + "§7) §e§l«",
                    " ",
                    "§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:",
                    "§fdiscord.gg/akiramc",
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        } else {
            banMessage = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    "§c§lAKIRA Network",
                    "§fTu as été banni " + (punishment.getDuration() == -1L ? "définitivement" :
                            "temporairement") + "...",
                    "§f",
                    "§e§l» §fRaison: §b" + reason + " §e§l«",
                    punishment.getDuration() == -1 ? "§e§l» §fDurée: §bDéfinitive §e§l«" :
                            "§e§l» §fExpiration: §b" + TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()) + " §e§l«",
                    "§f",
                    "§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:",
                    "§fdiscord.gg/akiramc",
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        }
        return CC.parseText(String.join("\n", banMessage));
    }

    public Component getKickComponent(Punishment punishment) {
        List<String> kickMessage = List.of(
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                "§f",
                "§c§lAKIRA Network",
                "§fTu as été expulsé par un membre du staff...",
                "§f",
                "§e§l» §fRaison: §b" + punishment.getReason() + " §e§l«",
                "§f",
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
        );
        return CC.parseText(String.join("\n", kickMessage));
    }

    public Component getMuteComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridMute = !punishment.getPlayer().equals(playerId);

        List<String> muteMessages;
        if (gridMute) {
            muteMessages = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu ne peux pas communiquer car tu as partagé ton compte"),
                    StringUtil.defaultCenter("§fou utilisé le compte d'un autre joueur qui a été mute."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §bMute Evasion §7(§3" + reason + "§7) §e§l«"),
                    " ",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        } else {
            muteMessages = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu as été mute " + (punishment.getDuration() == -1L ? "définitivement" :
                            "temporairement") + "..."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §b" + reason + " §e§l«"),
                    StringUtil.defaultCenter(punishment.getDuration() == -1 ? "§e§l» §fDurée: §bDéfinitive §e§l«" :
                            "§e§l» §fExpiration: §b" + TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()) + " §e§l«"),
                    "§f",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        }
        return CC.parseText(String.join("\n", muteMessages));
    }

    public void sendStaffMessage(Component message, int power) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());

            if (profile.getRanks().hasPermission(power) && profile.getStaff().isStaff()) {
                allPlayer.sendMessage(message);
            }
        }
    }
}
