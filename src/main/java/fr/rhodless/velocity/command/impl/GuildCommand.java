package fr.rhodless.velocity.command.impl;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.guild.ClientGuild;
import fr.rhodless.shared.guild.ClientGuildHandler;
import fr.rhodless.shared.guild.GuildMember;
import fr.rhodless.shared.guild.GuildRole;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.protocol.impl.GuildMenuPacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = {"guild", "g"}, helpCommand = "help", displayName = "Guildes")
public class GuildCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "create", description = "Créer une guilde")
    public void createGuild(Player sender, @Param(name = "nom") String name) {
        if (name.length() < 3) {
            sender.sendMessage(CC.error("Le nom de la guilde doit faire au moins 3 caractères."));
            return;
        }

        if (name.length() > 8) {
            sender.sendMessage(CC.error("Le nom de la guilde ne doit pas dépasser 10 caractères."));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClient().getGuildHandler();
        Profile profile = velocityEngine.getClient().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() != null) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une guilde."));
            return;
        }

        if (profile.getCoins() < 5_000) {
            sender.sendMessage(CC.error("Vous n'avez pas assez de coins pour créer une guilde."));
            return;
        }

        if (guildHandler.exists(name)) {
            sender.sendMessage(CC.error("Une guilde avec ce nom existe déjà."));
            return;
        }

        profile.setCoins(profile.getCoins() - 5_000);
        ClientGuild guild = new ClientGuild(sender.getUniqueId(), name);
        profile.setGuildId(guild.getId());

        velocityEngine.getClient().getProfileHandler().saveProfile(profile);
        guildHandler.createGuild(guild);
        guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);

        // fireworks sound
        sender.sendMessage(Component.empty());
        sender.sendMessage(CC.prefix()
                .append(Component.text("o", NamedTextColor.YELLOW, TextDecoration.OBFUSCATED))
                .append(Component.text(" Vous venez de créer votre guilde ", NamedTextColor.WHITE))
                .append(Component.text(name, NamedTextColor.GREEN))
                .append(Component.text(" ! ", NamedTextColor.WHITE))
                .append(Component.text("o", NamedTextColor.YELLOW, TextDecoration.OBFUSCATED)));
        sender.sendMessage(CC.prefix()
                .append(Component.text("Utilisez ", NamedTextColor.WHITE))
                .append(Component.text("/", NamedTextColor.GOLD))
                .append(Component.text("guild invite ", NamedTextColor.YELLOW))
                .append(Component.text("<joueur> ", NamedTextColor.GRAY))
                .append(Component.text("pour inviter un joueur.", NamedTextColor.WHITE)));
        sender.sendMessage(Component.empty());
    }

    @SubCommand(names = "invite", description = "Inviter un joueur")
    public void invitePlayer(Player sender, @Param(name = "joueur") Player target) {
        ClientGuildHandler guildHandler = velocityEngine.getClient().getGuildHandler();
        Profile profile = velocityEngine.getClient().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        ClientGuild guild = (ClientGuild) profile.getGuild();
        GuildMember member = guild.getMember(sender.getUniqueId());
        if (member.getRole() != GuildRole.LEADER) {
            sender.sendMessage(CC.error("Vous n'êtes pas le chef de votre guilde."));
            return;
        }

        if (guild.getMembers().size() >= 10) {
            sender.sendMessage(CC.error("Votre guilde est pleine."));
            return;
        }

        if (guild.getMember(target.getUniqueId()) != null) {
            sender.sendMessage(CC.error("Ce joueur est déjà dans votre guilde."));
            return;
        }

        if (guild.getInvites().contains(target.getUniqueId())) {
            sender.sendMessage(CC.error("Ce joueur a déjà été invité."));
            return;
        }

        guild.addInvite(target.getUniqueId());
        guildHandler.saveGuild(guild);

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez invité ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.GREEN))
                .append(Component.text(" à rejoindre votre guilde.", NamedTextColor.WHITE)));

        TextComponent accept = Component.text()
                .append(Component.text(" [").color(NamedTextColor.DARK_GRAY))
                .append(Component.text("✔").color(NamedTextColor.GREEN))
                .append(Component.text("]").color(NamedTextColor.DARK_GRAY))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/guild accept " + guild.getName()))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Rejoindre ", NamedTextColor.GREEN))
                        .append(Component.text("la guilde.", NamedTextColor.WHITE))
                        .build()))
                .build();

        TextComponent deny = Component.text()
                .append(Component.text(" [").color(NamedTextColor.DARK_GRAY))
                .append(Component.text("✖").color(NamedTextColor.RED))
                .append(Component.text("]").color(NamedTextColor.DARK_GRAY))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/guild deny " + guild.getName()))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Refuser ", NamedTextColor.RED))
                        .append(Component.text("l'invitation.", NamedTextColor.WHITE))
                        .build()))
                .build();

        target.sendMessage(CC.prefix()
                .append(Component.text("Vous avez été invité à rejoindre la guilde ", NamedTextColor.WHITE))
                .append(Component.text(guild.getName(), NamedTextColor.GREEN))
                .append(Component.text(" par ", NamedTextColor.WHITE))
                .append(Component.text(sender.getUsername(), NamedTextColor.GREEN))
                .append(Component.text(".", NamedTextColor.WHITE))
                .append(accept)
                .append(deny));
    }

    @SubCommand(names = "accept", description = "Accepter une invitation")
    public void acceptInvite(Player sender, @Param(name = "guilde") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClient().getGuildHandler();
        Profile profile = velocityEngine.getClient().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() != null) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une guilde."));
            return;
        }

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            sender.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            if (!guild.getInvites().contains(sender.getUniqueId())) {
                sender.sendMessage(CC.error("Vous n'avez pas été invité dans cette guilde."));
                return;
            }

            if (guild.getMembers().size() >= 10) {
                sender.sendMessage(CC.error("Cette guilde est pleine."));
                return;
            }

            guild.removeInvite(sender.getUniqueId());
            guild.addMember(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            profile.setGuildId(guild.getId());
            velocityEngine.getClient().getProfileHandler().saveProfile(profile);

            sender.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez rejoint la guilde ", NamedTextColor.WHITE))
                    .append(Component.text(guild.getName(), NamedTextColor.GREEN))
                    .append(Component.text(".", NamedTextColor.WHITE)));

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.prefix()
                            .append(Component.text(sender.getUsername(), NamedTextColor.GREEN))
                            .append(Component.text(" a rejoint la guilde.", NamedTextColor.WHITE)));
                });
            }
        });
    }

    @SubCommand(names = "deny", description = "Refuser une invitation")
    public void denyInvite(Player sender, @Param(name = "guilde") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClient().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            sender.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            if (!guild.getInvites().contains(sender.getUniqueId())) {
                sender.sendMessage(CC.error("Vous n'avez pas été invité dans cette guilde."));
                return;
            }

            guild.removeInvite(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            sender.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez refusé l'invitation de la guilde ", NamedTextColor.WHITE))
                    .append(Component.text(guild.getName(), NamedTextColor.GREEN))
                    .append(Component.text(".", NamedTextColor.WHITE)));
        });
    }

    @SubCommand(names = {"info", "list"}, description = "Information d'une guilde")
    public void seeGuildInformation(Player sender, @Param(name = "nom/joueur", shouldTabCompletePlayers = true) String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClient().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            UUID targetId = velocityEngine.getClient().getProfileHandler().getUniqueId(name);
            if (targetId == null) {
                sender.sendMessage(CC.error("Cette guilde n'existe pas."));
                return;
            }

            guildHandler.loadGuildFromPlayer(targetId, guild -> {
                if (guild == null) {
                    sender.sendMessage(CC.error("Cette guilde n'existe pas."));
                    return;
                }

                velocityEngine.getClient().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild));
            });
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            velocityEngine.getClient().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild));
        });
    }
}
