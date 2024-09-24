package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.guild.ClientGuild;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.guild.modules.member.GuildMember;
import fr.akiramc.shared.guild.modules.member.GuildRole;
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
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = {"guild", "g"}, helpCommand = "help", displayName = "Guildes")
public class GuildCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "create", description = "Créer une guilde", priority = 1)
    public void createGuild(Player player, @Param(name = "nom") String name, @Param(name = "tag") String tag) {
        if (name.length() < 3) {
            player.sendMessage(CC.prefix("§cLe nom de la guilde doit faire au moins 3 caractères.", CC.GUILDE_PREFIX));
            return;
        }

        if (name.length() > 10) {
            player.sendMessage(CC.prefix("§cLe nom de la guilde ne doit pas dépasser 10 caractères.", CC.GUILDE_PREFIX));
            return;
        }

        if (tag.length() != 3) {
            player.sendMessage(CC.prefix("§cLe tag de la guilde doit faire exactement 3 caractères.", CC.GUILDE_PREFIX));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile.getGuildId() != null) {
            player.sendMessage(CC.prefix("§cTu es déjà dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        ProfileCoins coins = profile.getCoins();

        if (coins.getCoins() < 5_000) {
            player.sendMessage(CC.prefix("§cTu dois posséder §45 000 coins §cpour créer une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (guildHandler.exists(name)) {
            player.sendMessage(CC.prefix("§cUne guilde avec ce nom existe déjà.", CC.GUILDE_PREFIX));
            return;
        }

        coins.setCoins(coins.getCoins() - 5_000);
        ClientGuild guild = new ClientGuild(player.getUniqueId(), name, tag);
        profile.setGuildId(guild.getId());

        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        guildHandler.createGuild(guild);
        guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);

        player.playSound(Sound.sound(Key.key("fireworks.blast"), Sound.Source.AMBIENT, 1.0f, 1.0f));

        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §3§lTu viens de créer ta Guilde !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eNom: §6" + name + " §7(§e" + tag + "§7)"));
        player.sendMessage(CC.parseText("  §7■ §eLeader: §6" + player.getUsername()));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §f[§a+§f] §aUtilise /guilde invite pour inviter."));
        player.sendMessage(CC.parseText(" §f[§3*§f] §3Ce symbole permet de discuter en guilde."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
    }

    @SubCommand(names = "invite", description = "Inviter un joueur", priority = 2)
    public void invitePlayer(Player player, @Param(name = "joueur") Player target) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile.getGuildId() == null) {
            player.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        ClientGuild guild = (ClientGuild) profile.getGuild();
        GuildMember member = guild.getMember(player.getUniqueId());
        if (member.getRole() != GuildRole.LEADER) {
            player.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (guild.getMembers().size() >= guild.getSlots()) {
            player.sendMessage(CC.prefix("§cCette guilde est pleine.", CC.GUILDE_PREFIX));
            return;
        }

        if (guild.getMember(target.getUniqueId()) != null) {
            player.sendMessage(CC.prefix("§CCe joueur est déjà dans la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (guild.getInvites().contains(target.getUniqueId())) {
            player.sendMessage(CC.prefix("§cTu as déjà invité ce joueur.", CC.GUILDE_PREFIX));
            return;
        }

        guild.addInvite(target.getUniqueId());
        guildHandler.saveGuild(guild);


        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §3§lInvitation envoyée avec succès !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eInfo: §b" + target.getUsername() + " §7a été invité."));
        player.sendMessage(CC.parseText(" §f[§a?§f] §aCette invitation n'expire pas."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));

        target.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText(" §8» §3§lTu as reçu une invitation de guilde !"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText("  §7■ §eInfo: §b" + player.getUsername() + " §7t'invite à rejoindre sa guilde."));
        target.sendMessage(CC.parseText("  §7■ §eGuilde: §6" + guild.getName()));
        target.sendMessage(Component.empty());

        Component clickMe = Component.empty()
                .append(CC.parseText("  §8[§a§lAccepter §a- ✔§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§aClique pour accepter")))
                        .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/guild accept " + guild.getName()))
                ).append(CC.parseText(" §8[§c§lRefuser §c- ✖§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§cClique pour refuser")))
                        .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/friend deny " + guild.getName()))
                );
        target.sendMessage(clickMe);
        target.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
    }

    @SubCommand(names = "accept", description = "Accepter une invitation", priority = 3)
    public void acceptInvite(Player sender, @Param(name = "guilde") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() != null) {
            sender.sendMessage(CC.prefix("§cTu es déjà dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            sender.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            if (!guild.getInvites().contains(sender.getUniqueId())) {
                sender.sendMessage(CC.prefix("§cTu n'as pas été invité dans cette guilde.", CC.GUILDE_PREFIX));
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

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText(" §8» §3§lNouveau membre de la Guilde !"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("  §7■ §eInfo: §b" + sender.getUsername() + " §7a rejoint la guilde."));
                    player.sendMessage(CC.parseText("  §7■ §eGuilde: §6" + guild.getName()));
                    player.sendMessage(CC.parseText(" §f[§3*§f] §3Ce symbole permet de discuter en guilde."));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
                });
            }
        });
    }

    @SubCommand(names = "deny", description = "Refuser une invitation", priority = 4)
    public void denyInvite(Player sender, @Param(name = "guilde") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            sender.sendMessage(CC.prefix("§cLa guilde §4" + name + " §cn'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            if (!guild.getInvites().contains(sender.getUniqueId())) {
                sender.sendMessage(CC.prefix("§cTu n'as pas été invité dans cette guilde.", CC.GUILDE_PREFIX));
                return;
            }

            guild.removeInvite(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            sender.sendMessage(CC.parseText("§7▎ §f(§c✖§f) §fTu as refusé l'invitation de la guilde §3" + guild.getName() + "§f."));
        });
    }

    @SubCommand(names = {"info", "list"}, description = "Information d'une guilde", priority = 5)
    public void seeGuildInformation(Player sender,
                                    @Param(name = "nom/joueur", completePlayers = true, baseValue = "$self") String name) {
        if (name.equals("$self")) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
            if (profile.getGuild() == null) {
                sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
                return;
            }

            name = profile.getGuild().getName();
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            UUID targetId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(name);
            if (targetId == null) {
                sender.sendMessage(CC.prefix("§cCette guilde/joueur n'existe pas.", CC.GUILDE_PREFIX));
                return;
            }

            guildHandler.loadGuildFromPlayer(targetId, guild -> {
                if (guild == null) {
                    sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans une guilde.", CC.GUILDE_PREFIX));
                    return;
                }

                velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild));
            });
            return;
        }

        guildHandler.loadGuild(guildId, guild ->
                velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new GuildMenuPacket(sender.getUniqueId(), (ClientGuild) guild)));
    }

    @SubCommand(names = "leave", description = "Quitter une guilde", priority = 6)
    public void leaveGuild(Player sender) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        guildHandler.loadGuild(profile.getGuildId(), guild -> {
            if (guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
                sender.sendMessage(CC.prefix("§cTu ne peux pas quitter la guilde en étant le leader.", CC.GUILDE_PREFIX));
                return;
            }

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText(" §8» §c§lUn membre a quitté la guilde !"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("  §7■ §eInfo: §c" + sender.getUsername() + " §7a quitté la guilde."));
                    player.sendMessage(CC.parseText("  §7■ §6Info: §eLe joueur a quitté la guilde."));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                });
            }

            guild.removeMember(sender.getUniqueId());
            guildHandler.saveGuild(guild);

            profile.setGuildId(null);
            velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        });
    }

    @SubCommand(names = "kick", description = "Expulser un joueur de la guilde", priority = 7)
    public void kickPlayer(Player sender, @Param(name = "target", completePlayers = true) String target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();
        guildHandler.loadGuild(profile.getGuildId(), guild -> {
            if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
                sender.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
                return;
            }

            UUID targetId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(target);
            if (targetId == null) {
                sender.sendMessage(CC.prefix("§cLe joueur §4" + target + " §cn'existe pas.", CC.GUILDE_PREFIX));
                return;
            }

            if (!guild.getMembers().stream().map(GuildMember::getUniqueId).toList().contains(targetId)) {
                sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans votre guilde.", CC.GUILDE_PREFIX));
                return;
            }

            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText(" §8» §c§lUn membre a quitté la guilde !"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("  §7■ §eInfo: §c" + sender.getUsername() + " §7a quitté la guilde."));
                    player.sendMessage(CC.parseText("  §7■ §6Info: §eLe joueur a été expulsé de la guilde."));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                });
            }

            guild.removeMember(targetId);
            guildHandler.saveGuild(guild);

            velocityEngine.getClientAPI().getProfileHandler().loadProfile(targetId, targetProfile -> {
                targetProfile.setGuildId(null);
                velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);
            });
        });
    }

    @SubCommand(names = "promote", description = "Promouvoir un joueur", priority = 8)
    public void promoteMember(Player sender, @Param(name = "membre", completePlayers = true) String member) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + member + " §cn'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans ta guilde.", CC.GUILDE_PREFIX));
            return;
        }

        int officerCount = (int) guild.getMembers().stream().filter(member1 -> member1.getRole() == GuildRole.OFFICER).count();
        if (officerCount >= 3) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas promouvoir plus de 3 officiers.", CC.GUILDE_PREFIX));
            return;
        }

        if (guildMember.getRole() != GuildRole.MEMBER) {
            sender.sendMessage(CC.prefix("§cCe joueur est déjà promu.", CC.GUILDE_PREFIX));
            return;
        }

        guildMember.setRole(GuildRole.OFFICER);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix("Le joueur a été §3" + member + " §fa été promu au rang d'§6Officier§f.", CC.GUILDE_PREFIX));
            });
        }
    }

    @SubCommand(names = "demote", description = "Rétrograder un joueur", priority = 9)
    public void demoteMember(Player sender, @Param(name = "membre", completePlayers = true) String member) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + member + " §cn'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans ta guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (guildMember.getRole() != GuildRole.OFFICER) {
            sender.sendMessage(CC.prefix("§cCe joueur est déjà un membre.", CC.GUILDE_PREFIX));
            return;
        }

        guildMember.setRole(GuildRole.MEMBER);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix("Le joueur a été §3" + member + " §fa été rétrogradé au rang de §7Membre§f.", CC.GUILDE_PREFIX));
            });
        }
    }

    @SubCommand(names = "settag", description = "Changer le tag d'un membre", priority = 10)
    public void setTag(Player sender, @Param(name = "membre", completePlayers = true) String member,
                       @Param(name = "tag", wildcard = true) String tag) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        UUID memberId = velocityEngine.getClientAPI().getProfileHandler().getUniqueId(member);
        if (memberId == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + member + " §cn'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        GuildMember guildMember = guild.getMember(memberId);
        if (guildMember == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans ta guilde.", CC.GUILDE_PREFIX));
            return;
        }

        guildMember.setTag(tag);
        velocityEngine.getClientAPI().getGuildHandler().saveGuild(guild);

        for (GuildMember member1 : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member1.getUniqueId()).ifPresent(player -> {
                player.sendMessage(CC.prefix("Le tag de §3" + member + " §fa été changé en §7" + tag + "§f.", CC.GUILDE_PREFIX));
            });
        }
    }

    @SubCommand(names = "disband", description = "Dissoudre la guilde", priority = 11)
    public void disband(Player sender) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
        Guild guild = profile.getGuild();

        if (guild == null) {
            sender.sendMessage(CC.prefix("§cTu n'es pas dans une guilde.", CC.GUILDE_PREFIX));
            return;
        }

        if (!guild.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cTu n'es pas le leader de la guilde.", CC.GUILDE_PREFIX));
            return;
        }

        velocityEngine.getClientAPI().getGuildHandler().deleteGuild(guild);

        for (GuildMember member : guild.getMembers()) {
            velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
                targetProfile.setGuildId(null);
                velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);

                player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText(" §8» §c§lGuilde dissoute !"));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText("  §7■ §eInfo: §c" + sender.getUsername() + " §7a supprimé la guilde."));
                player.sendMessage(CC.parseText("  §7■ §eGuilde: §c" + guild.getName()));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText(" §f[§c?§f] §cLa guilde a été supprimée définitivement."));
                player.sendMessage(Component.empty());
                player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
            });
        }
    }

    @SubCommand(names = {"delete"}, weight = RankWeight.RESP)
    public void delete(CommandSource source, @Param(name = "nom") String name) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        source.sendMessage(CC.prefix("Vous avez §cdissous§f la guilde §c" + name + "§f.", CC.GUILDE_PREFIX));

        guildHandler.loadGuild(guildId, guild -> {
            guildHandler.deleteGuild(guild);
            for (GuildMember member : guild.getMembers()) {
                velocityEngine.getServer().getPlayer(member.getUniqueId()).ifPresent(player -> {
                    Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
                    targetProfile.setGuildId(null);
                    velocityEngine.getClientAPI().getProfileHandler().saveProfile(targetProfile);

                    String executorName = source instanceof Player ? ((Player) source).getUsername() : "§cConsole";
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText(" §8» §c§lGuilde dissoute !"));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("  §7■ §eInfo: §c" + executorName + " §7a supprimé la guilde."));
                    player.sendMessage(CC.parseText("  §7■ §eGuilde: §c" + guild.getName()));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText(" §f[§c?§f] §cLa guilde a été supprimée définitivement."));
                    player.sendMessage(Component.empty());
                    player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
                });
            }
        });
    }

    @SubCommand(names = {"addexperience"}, weight = RankWeight.RESP)
    public void addExperience(CommandSource source, @Param(name = "nom") String name, @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            guild.setExperience(guild.getExperience() + exp);

            if (guild.getExperience() >= guild.getExperienceNeeded()) {
                guild.setLevel(guild.getLevel() + 1);
                guild.setExperienceNeeded(guild.calculateExperienceNeeded(guild.getLevel()));
                guild.setExperience(0);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix("§fVous avez ajouté §a" + exp + " §fd'expérience à la guilde §3" + guild.getName() + "§f.", CC.GUILDE_PREFIX));
        });
    }

    @SubCommand(names = {"removeexperience"}, weight = RankWeight.RESP)
    public void removeExperience(CommandSource source, @Param(name = "nom") String name, @Param(name = "exp") int exp) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            guild.setExperience(guild.getExperience() - exp);

            if (guild.getExperience() < 0) {
                guild.setExperience(0);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix("§fVous avez retiré §c" + exp + " §fd'expérience à la guilde §3" + guild.getName() + "§f.", CC.GUILDE_PREFIX));
        });
    }

    @SubCommand(names = {"addlevel"}, weight = RankWeight.RESP)
    public void addLevel(CommandSource source, @Param(name = "nom") String name, @Param(name = "level") int level) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            guild.setLevel(guild.getLevel() + level);
            guild.setExperienceNeeded(guild.calculateExperienceNeeded(guild.getLevel()));
            guild.setExperience(0);

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix("§fVous avez ajouté §a" + level + " §fniveaux à la guilde §3" + guild.getName() + "§f.", CC.GUILDE_PREFIX));
        });
    }

    @SubCommand(names = {"removelevel"}, weight = RankWeight.RESP)
    public void removeLevel(CommandSource source, @Param(name = "nom") String name, @Param(name = "level") int level) {
        ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

        UUID guildId = guildHandler.getNameToId().get(name.toLowerCase());
        if (guildId == null) {
            source.sendMessage(CC.prefix("§cCette guilde n'existe pas.", CC.GUILDE_PREFIX));
            return;
        }

        guildHandler.loadGuild(guildId, guild -> {
            guild.setLevel(guild.getLevel() - level);
            guild.setExperience(0);

            if (guild.getLevel() < 1) {
                guild.setLevel(1);
            }

            guildHandler.saveGuild(guild);
            source.sendMessage(CC.prefix("§fVous avez retiré §c" + level + " §fniveaux à la guilde §3" + guild.getName() + "§f.", CC.GUILDE_PREFIX));
        });
    }
}
