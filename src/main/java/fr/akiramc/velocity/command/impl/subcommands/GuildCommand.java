package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.guild.*;
import fr.akiramc.shared.guild.modules.data.GuildData;
import fr.akiramc.shared.guild.modules.member.GuildMember;
import fr.akiramc.shared.guild.modules.member.GuildRole;
import fr.akiramc.shared.guild.modules.member.prestige.GuildPrestige;
import fr.akiramc.shared.guild.modules.member.prestige.PrestigeType;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.protocol.impl.GuildMenuPacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = {"guild", "g"}, helpCommand = "help", displayName = "Guildes", helpElements = {
        "create",
        "invite",
        "info",
        "join",
        "leave",
        "kick",
        "promote",
        "demote",
        "disband",
})
public class GuildCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "create", description = "Créer une guilde")
    public void createGuild(Player sender, @Param(name = "nom") String name, @Param(name = "tag") String tag) {
        if (name.length() < 3) {
            sender.sendMessage(CC.error("Le nom de la guilde doit faire au moins 3 caractères."));
            return;
        }

        if (name.length() > 10) {
            sender.sendMessage(CC.error("Le nom de la guilde ne doit pas dépasser 10 caractères."));
            return;
        }

        if (tag.length() != 3) {
            sender.sendMessage(CC.error("Le tag de la guilde doit faire 3 caractères."));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() != null) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une guilde."));
            return;
        }

        ProfileCoins coins = profile.getCoins();

        if (coins.getCoins() < 5_000) {
            sender.sendMessage(CC.error("Vous n'avez pas assez de coins pour créer une guilde."));
            return;
        }

        if (guildHandler.exists(name)) {
            sender.sendMessage(CC.error("Une guilde avec ce nom existe déjà."));
            return;
        }

        coins.setCoins(coins.getCoins() - 5_000);
        ClientGuild guild = new ClientGuild(sender.getUniqueId(), name, tag);
        profile.setGuildId(guild.getId());

        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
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
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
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
//
//        if (guild.getMembers().size() >= 10) {
//            sender.sendMessage(CC.error("Votre guilde est pleine."));
//            return;
//        }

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
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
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

//            if (guild.getMembers().size() >= 10) {
//                sender.sendMessage(CC.error("Cette guilde est pleine."));
//                return;
//            }

            guild.removeInvite(sender.getUniqueId());
            guild.addMember(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            profile.setGuildId(guild.getId());
            velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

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
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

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
    public void seeGuildInformation(Player sender,
                                    @Param(name = "nom/joueur", completePlayers = true, baseValue = "$self") String name) {
        if (name.equals("$self")) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
            if (profile.getGuild() == null) {
                sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
                return;
            }

            name = profile.getGuild().getName();
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            UUID targetId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(name);
            if (targetId == null) {
                sender.sendMessage(CC.error("Cette guilde n'existe pas."));
                return;
            }

            guildHandler.loadGuildFromPlayer(targetId, guild -> {
                if (guild == null) {
                    sender.sendMessage(CC.error("Cette guilde n'existe pas."));
                    return;
                }

                velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild));
            });
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild));
        });
    }

    @SubCommand(names = "leave", description = "Quitter une guilde")
    public void leaveGuild(Player sender) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        guildHandler.loadGuild(profile.getGuildId(), guild -> {
            if (guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
                sender.sendMessage(CC.error("Vous ne pouvez pas quitter votre propre guilde."));
                return;
            }

            guild.removeMember(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            profile.setGuildId(null);
            velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

            sender.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez quitté la guilde ", NamedTextColor.WHITE))
                    .append(Component.text(guild.getName(), NamedTextColor.RED))
                    .append(Component.text(".", NamedTextColor.WHITE)));

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.prefix()
                            .append(Component.text(sender.getUsername(), NamedTextColor.RED))
                            .append(Component.text(" a quitté la guilde.", NamedTextColor.WHITE)));
                });
            }
        });
    }

    @SubCommand(names = "kick", description = "Expulser un joueur de la guilde")
    public void kickPlayer(Player sender, @Param(name = "target", completePlayers = true) String target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        guildHandler.loadGuild(profile.getGuildId(), guild -> {
            if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
                sender.sendMessage(CC.error("Vous n'êtes pas le leader de la guilde."));
                return;
            }

            UUID targetId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(target);
            if (targetId == null) {
                sender.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }

            if (!guild.getMembers().stream().map(GuildMember::getUniqueId).toList().contains(targetId)) {
                sender.sendMessage(CC.error("Ce joueur n'est pas dans votre guilde."));
                return;
            }

            guild.removeMember(targetId);
            guildHandler.saveGuild(guild);

            velocityEngine.getClientAPI().getProfileHandler().loadProfile(targetId, targetProfile -> {
                targetProfile.setGuildId(null);
                velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);
            });

            sender.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez expulsé ", NamedTextColor.WHITE))
                    .append(Component.text(target, NamedTextColor.RED))
                    .append(Component.text(" de la guilde.", NamedTextColor.WHITE)));

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.prefix()
                            .append(Component.text(target, NamedTextColor.RED))
                            .append(Component.text(" a été expulsé de la guilde.", NamedTextColor.WHITE)));
                });
            }
        });
    }

    @SubCommand(names = "promote", description = "Promouvoir un joueur")
    public void promoteMember(Player sender, @Param(name = "membre", completePlayers = true) String member) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la guilde."));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans votre guilde."));
            return;
        }

        int officerCount = (int) guild.getMembers().stream().filter(member1 -> member1.getRole() == GuildRole.OFFICER).count();
        if (officerCount >= 3) {
            sender.sendMessage(CC.error("Vous avez atteint le nombre maximum d'officiers."));
            return;
        }

        if (guildMember.getRole() != GuildRole.MEMBER) {
            sender.sendMessage(CC.error("Ce joueur est déjà promu."));
            return;
        }

        guildMember.setRole(GuildRole.OFFICER);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez promu ", NamedTextColor.WHITE))
                .append(Component.text(member, NamedTextColor.RED))
                .append(Component.text(" au rang d'officier.", NamedTextColor.WHITE)));

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix()
                        .append(Component.text(member, NamedTextColor.RED))
                        .append(Component.text(" a été promu au rang d'officier.", NamedTextColor.WHITE)));
            });
        }
    }

    @SubCommand(names = "demote", description = "Rétrograder un joueur")
    public void demoteMember(Player sender, @Param(name = "membre", completePlayers = true) String member) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la guilde."));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans votre guilde."));
            return;
        }

        if (guildMember.getRole() != GuildRole.OFFICER) {
            sender.sendMessage(CC.error("Ce joueur n'est pas promu."));
            return;
        }

        guildMember.setRole(GuildRole.MEMBER);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez rétrogradé ", NamedTextColor.WHITE))
                .append(Component.text(member, NamedTextColor.RED))
                .append(Component.text(" au rang de membre.", NamedTextColor.WHITE)));

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix()
                        .append(Component.text(member, NamedTextColor.RED))
                        .append(Component.text(" a été rétrogradé au rang de membre.", NamedTextColor.WHITE)));
            });
        }
    }

    @SubCommand(names = "settag", description = "Changer le tag d'un membre")
    public void setTag(Player sender, @Param(name = "membre", completePlayers = true) String member,
                       @Param(name = "tag", wildcard = true) String tag) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la guilde."));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans votre guilde."));
            return;
        }

        guildMember.setTag(tag);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez changé le tag de ", NamedTextColor.WHITE))
                .append(Component.text(member, NamedTextColor.DARK_AQUA))
                .append(Component.text(" en ", NamedTextColor.WHITE))
                .append(Component.text(tag, NamedTextColor.DARK_AQUA))
                .append(Component.text(".", NamedTextColor.WHITE)));

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix()
                        .append(Component.text(member, NamedTextColor.DARK_AQUA))
                        .append(Component.text(" a désormais le tag ", NamedTextColor.WHITE))
                        .append(Component.text(tag, NamedTextColor.DARK_AQUA))
                        .append(Component.text(".", NamedTextColor.WHITE)));
            });
        }
    }

    @SubCommand(names = "disband", description = "Dissoudre la guilde")
    public void disband(Player sender) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une guilde."));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la guilde."));
            return;
        }

        velocityEngine.getClientAPI().getGuildHandler().deleteGuild(guild);

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez dissous votre guilde.", NamedTextColor.RED)));

        for (GuildMember member : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
                targetProfile.setGuildId(null);
                velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);

                player.sendMessage(CC.prefix()
                        .append(Component.text("Votre guilde a été dissoute.", NamedTextColor.RED)));
            });
        }
    }

    @SubCommand(names = {"delete"}, weight = RankWeight.RESP)
    public void delete(CommandSource source, @Param(name = "nom") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        source.sendMessage(CC.prefix()
                .append(Component.text("Vous avez dissous votre guilde.", NamedTextColor.RED)));

        guildHandler.loadGuild(guildId, guild -> {
            guildHandler.deleteGuild(guild);
            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
                    targetProfile.setGuildId(null);
                    velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);

                    player.sendMessage(CC.prefix()
                            .append(Component.text("Votre guilde a été dissoute.", NamedTextColor.RED)));
                });
            }
        });
    }

    @SubCommand(names = {"addexperience"}, weight = RankWeight.RESP)
    public void addExperience(CommandSource source, @Param(name = "nom") String name, @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            GuildData data = guild.getData();
            data.addExperience(exp);

            if (data.getExperience() >= data.getExperienceNeeded()) {
                data.setLevel(data.getLevel() + 1);
                data.setExperience(0);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez ajouté ", NamedTextColor.GREEN))
                    .append(Component.text(exp, NamedTextColor.WHITE))
                    .append(Component.text(" d'expérience à la guilde ", NamedTextColor.GREEN))
                    .append(Component.text(guild.getName(), NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.GREEN)));
        });
    }

    @SubCommand(names = {"removeexperience"}, weight = RankWeight.RESP)
    public void removeExperience(CommandSource source, @Param(name = "nom") String name, @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            GuildData data = guild.getData();
            data.removeExperience(exp);

            if (data.getExperience() < 0) {
                data.setExperience(0);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez retiré ", NamedTextColor.RED))
                    .append(Component.text(exp, NamedTextColor.WHITE))
                    .append(Component.text(" d'expérience à la guilde ", NamedTextColor.RED))
                    .append(Component.text(guild.getName(), NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.RED)));
        });
    }

    @SubCommand(names = {"addlevel"}, weight = RankWeight.RESP)
    public void addLevel(CommandSource source, @Param(name = "nom") String name, @Param(name = "level") int level) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            GuildData data = guild.getData();
            data.addLevel(level);
            data.setExperience(0);
            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez ajouté ", NamedTextColor.GREEN))
                    .append(Component.text(level, NamedTextColor.WHITE))
                    .append(Component.text(" niveaux à la guilde ", NamedTextColor.GREEN))
                    .append(Component.text(guild.getName(), NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.GREEN)));
        });
    }

    @SubCommand(names = {"removelevel"}, weight = RankWeight.RESP)
    public void removeLevel(CommandSource source, @Param(name = "nom") String name, @Param(name = "level") int level) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            GuildData data = guild.getData();
            data.removeLevel(level);
            data.setExperience(0);

            if (data.getLevel() < 1) {
                data.setLevel(1);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez retiré ", NamedTextColor.RED))
                    .append(Component.text(level, NamedTextColor.WHITE))
                    .append(Component.text(" niveaux à la guilde ", NamedTextColor.RED))
                    .append(Component.text(guild.getName(), NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.RED)));
        });
    }

    @SubCommand(names = {"addprestige"}, weight = RankWeight.RESP)
    public void addPrestige(CommandSource source, @Param(name = "nom") String name, @Param(name = "member", completePlayers = true) String member,
                            @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
            if (memberId == null) {
                source.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }

            GuildMember guildMember = guild.getMember(memberId);
            if (guildMember == null) {
                source.sendMessage(CC.error("Ce joueur n'est pas dans cette guilde."));
                return;
            }

            GuildPrestige prestige = guildMember.getPrestige();
            prestige.addPrestigeExperience(exp);
            if (prestige.getPrestigeExperience() >= PrestigeType.OBSIDIAN_I.getExperienceNeeded()) {
                prestige.setPrestigeExperience(PrestigeType.OBSIDIAN_I.getExperienceNeeded());
            }
            guildHandler.saveGuild(guild);

            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez ajouté ", NamedTextColor.GREEN))
                    .append(Component.text(exp, NamedTextColor.WHITE))
                    .append(Component.text(" d'expérience de prestige à ", NamedTextColor.GREEN))
                    .append(Component.text(member, NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.GREEN)));
        });
    }

    @SubCommand(names = {"removeprestige"}, weight = RankWeight.RESP)
    public void removePrestige(CommandSource source, @Param(name = "nom") String name, @Param(name = "member", completePlayers = true) String member,
                               @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.error("Cette guilde n'existe pas."));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
            if (memberId == null) {
                source.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }

            GuildMember guildMember = guild.getMember(memberId);
            if (guildMember == null) {
                source.sendMessage(CC.error("Ce joueur n'est pas dans cette guilde."));
                return;
            }

            GuildPrestige prestige = guildMember.getPrestige();
            prestige.removePrestigeExperience(exp);
            if (prestige.getPrestigeExperience() < 0) {
                prestige.setPrestigeExperience(0);
            }
            guildHandler.saveGuild(guild);

            source.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez retiré ", NamedTextColor.RED))
                    .append(Component.text(exp, NamedTextColor.WHITE))
                    .append(Component.text(" d'expérience de prestige à ", NamedTextColor.RED))
                    .append(Component.text(member, NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.RED)));
        });
    }
}
