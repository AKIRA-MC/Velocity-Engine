package fr.akiramc.velocity.command.impl.commands.moderation;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.ClientPunishment;
import fr.akiramc.shared.punishment.ClientPunishmentModification;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ModerationCommands {

    private final VelocityEngine velocityEngine;

    @Command(names = "unvalidpunishments", weight = RankWeight.ADMIN)
    public void unValidPunishments(CommandSource source) {
        int i = 0;
        for (List<ClientPunishment> value : ClientAPI.getInstance().getPunishmentHandler().getPunishments().values()) {
            for (ClientPunishment punishment : value) {
                if (!punishment.isValid()) {
                    continue;
                }

                punishment.addModification(
                        new ClientPunishmentModification(
                                new UUID(0, 0),
                                "Unban All",
                                1000,
                                punishment.getDuration()
                        )
                );
                ClientAPI.getInstance().getPunishmentHandler().updatePunishment(punishment);
                i++;
            }
        }

        source.sendMessage(CC.prefix().append(Component.text("Vous avez unban " + i + " joueurs")));
    }

    @Command(names = "lookup", weight = RankWeight.MOD_TEST)
    public void lookup(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas connecté sur un serveur"));
            return;
        }

        sender.sendMessage(CC.prefix()
                .append(Component.text(target.getUsername(), NamedTextColor.YELLOW))
                .append(Component.text(" est connecté sur ", NamedTextColor.WHITE))
                .append(Component.text(target.getCurrentServer().get().getServerInfo().getName(), NamedTextColor.YELLOW))
        );
    }

    @Command(names = "whois", weight = RankWeight.MOD_TEST)
    public void whoIs(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas connecté sur un serveur"));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (profile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas"));
            return;
        }

        if (profile.isDisguiseProfile()) {
            UUID realId = velocityEngine.getClientAPI().getProfileHandler().getDisguiseToRealProfile().get(profile.getUniqueId());
            if (realId != null) {
                sender.sendMessage(CC.prefix()
                        .append(Component.text(target.getUsername(), NamedTextColor.RED))
                        .append(Component.text(" est ", NamedTextColor.WHITE))
                        .append(Component.text("disguisé", NamedTextColor.GREEN))
                        .append(Component.text(" en ", NamedTextColor.WHITE))
                        .append(Component.text(API.getProfileHandler().getProfile(realId).getName(), NamedTextColor.RED))
                );
            } else {
                sender.sendMessage(CC.error("Une erreur est survenue lors de la recherche du vrai joueur"));
            }
        } else {
            sender.sendMessage(CC.error("Ce joueur n'est pas un disguise"));
        }
    }

    @Command(names = {"playerteleport", "ptp"}, weight = RankWeight.MOD_TEST)
    public void playerTeleport(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (sender.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas connecté sur un serveur"));
            return;
        }

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas connecté sur un serveur"));
            return;
        }

        if (target.getCurrentServer().get().equals(sender.getCurrentServer().get())) {
            sender.sendMessage(CC.error("Vous êtes déjà sur le même serveur que " + target.getUsername()));
            return;
        }

        sender.createConnectionRequest(target.getCurrentServer().get().getServer()).fireAndForget();
        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez été téléporté sur le serveur de ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.YELLOW))
        );
    }

    @Command(names = "glist", weight = RankWeight.MOD_TEST)
    public void serverList(CommandSource source, @Param(name = "showall", baseValue = "default", tabCompleteFlags = "showall") String showall) {
        source.sendMessage(Component.empty().append(Component.text("-----------------------------------",
                NamedTextColor.GRAY, TextDecoration.STRIKETHROUGH)));
        source.sendMessage(CC.fromLegacyPrefix("Il y a un total de §a" + velocityEngine.getServer().getAllPlayers().size() +
                " §fjoueurs en ligne pour un total de §a" + velocityEngine.getServer().getAllServers().size() + " §fserveurs."));

        TextComponent.Builder servers = CC.prefix();

        boolean all = showall.equalsIgnoreCase("showall");
        boolean first = true;

        for (RegisteredServer allServer : velocityEngine.getServer().getAllServers()) {
            if (!first) {
                if (!all) {
                    servers.append(Component.text(", ", NamedTextColor.DARK_GRAY));
                } else {
                    servers.append(Component.newline().append(CC.prefix()));
                }
            } else {
                first = false;
            }

            HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.fromLegacyPrefix(
                    "§aCliquez pour vous connecter sur ce serveur"));
            ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/server " + allServer.getServerInfo().getName());

            if (!all) {
                servers.append(Component.text(allServer.getServerInfo().getName())
                        .append(Component.text(" [", NamedTextColor.DARK_GRAY))
                        .append(Component.text(allServer.getPlayersConnected().size(), NamedTextColor.YELLOW))
                        .append(Component.text("]", NamedTextColor.DARK_GRAY))
                        .hoverEvent(hoverEvent)
                        .clickEvent(clickEvent));
            } else {
                servers.append(Component.text(allServer.getServerInfo().getName(), NamedTextColor.YELLOW))
                        .append(Component.text(" [", NamedTextColor.DARK_GRAY))
                        .append(Component.text(allServer.getPlayersConnected().size(), NamedTextColor.YELLOW))
                        .append(Component.text("]", NamedTextColor.DARK_GRAY))
                        .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                        .hoverEvent(hoverEvent).clickEvent(clickEvent);

                servers.append(CC.fromLegacy(allServer.getPlayersConnected().stream()
                        .sorted((o1, o2) -> {
                            Profile p1 = API.getProfileHandler().getProfile(o1.getUniqueId());
                            Profile p2 = API.getProfileHandler().getProfile(o2.getUniqueId());

                            if (p1 == null || p2 == null) {
                                return 0;
                            }

                            return Integer.compare(p2.getRanks().getActiveGrant().getRank().getWeight(),
                                    p1.getRanks().getActiveGrant().getRank().getWeight());
                        })
                        .map(player -> {
                            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

                            if (profile == null) {
                                return null;
                            }

                            return profile.getDisplayPrefix().substring(0, 2) + player.getUsername();
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining("§7,§f "))
                ));
            }
        }

        source.sendMessage(servers.build());
        source.sendMessage(Component.empty().append(Component.text("-----------------------------------",
                NamedTextColor.GRAY, TextDecoration.STRIKETHROUGH)));
    }

    @Command(names = "build", weight = RankWeight.STAFF)
    public void build(CommandSource commandSource) {
        velocityEngine.getServer().getServer("Build").ifPresent(registeredServer -> ((Player) commandSource)
                .createConnectionRequest(registeredServer).fireAndForget());
        commandSource.sendMessage(CC.prefix().append(Component.text("Vous avez été téléporté sur le serveur ", NamedTextColor.WHITE))
                .append(Component.text("build", NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.WHITE))
        );
    }

    @Command(names = "server", weight = RankWeight.MOD_TEST)
    public void server(CommandSource source, @Param(name = "serveur") String serverName) {
        Player sender = (Player) source;

        Optional<RegisteredServer> server = velocityEngine.getServer().getServer(serverName);
        if (server.isEmpty()) {
            sender.sendMessage(CC.error("Ce serveur n'existe pas"));
            return;
        }

        sender.createConnectionRequest(server.get()).fireAndForget();
        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez été téléporté sur le serveur ", NamedTextColor.WHITE))
                .append(Component.text(server.get().getServerInfo().getName(), NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.WHITE))
        );
    }

    @Command(names = {"alert", "bc", "announce"}, weight = RankWeight.RESP)
    public void broadcast(CommandSource source, @Param(name = "message", wildcard = true) String message) {
        Profile profile = source instanceof Player player ? API.getProfileHandler().getProfile(player.getUniqueId()) : null;
        Rank currentRank = profile == null ? null : profile.getRanks().getActiveGrant().getRank();
        String prefixFormat = profile == null ? "§cConsole" : currentRank.getPrefix() +
                (currentRank.isSpaceAfterPrefix() ? " " : "") + profile.getName();

        velocityEngine.getServer().sendMessage(Component.empty());
        velocityEngine.getServer().sendMessage(CC.prefix()
                .append(Component.text("Annonce ", NamedTextColor.RED, TextDecoration.BOLD))
                .append(Component.text("(", NamedTextColor.GRAY))
                .append(CC.fromLegacy(prefixFormat))
                .append(Component.text(") ", NamedTextColor.GRAY))
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text(message, NamedTextColor.DARK_AQUA)));
        velocityEngine.getServer().sendMessage(Component.empty());
    }

    @Command(names = {"stafflist", "sl"}, weight = RankWeight.MOD_TEST)
    public void staffList(CommandSource source) {
        Map<ServerInfo, List<Player>> staff = new HashMap<>();

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = API.getProfileHandler().getProfile(allPlayer.getUniqueId());

            if (profile == null) {
                continue;
            }

            ServerConnection serverConnection = allPlayer.getCurrentServer().orElse(null);
            if (serverConnection == null || serverConnection.getServerInfo() == null) {
                continue;
            }

            ServerInfo serverInfo = serverConnection.getServerInfo();
            List<Player> players = staff.getOrDefault(serverInfo, new ArrayList<>());
            players.add(allPlayer);

            staff.put(serverInfo, players);
        }

        source.sendMessage(Component.empty().append(Component.text("-----------------------------------",
                NamedTextColor.GRAY, TextDecoration.STRIKETHROUGH)));
        source.sendMessage(CC.fromLegacyPrefix("Il y a un total de §a" + staff.size() + " §fserveurs avec du staff en ligne."));
        source.sendMessage(Component.empty());
        for (Map.Entry<ServerInfo, List<Player>> entry : staff.entrySet()) {
            TextComponent.Builder builder = CC.prefix();
            builder.append(Component.text(entry.getKey().getName(), NamedTextColor.YELLOW))
                    .append(Component.text(" [", NamedTextColor.DARK_GRAY))
                    .append(Component.text(entry.getValue().size(), NamedTextColor.YELLOW))
                    .append(Component.text("]", NamedTextColor.DARK_GRAY))
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY));

            HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT,
                    CC.fromLegacyPrefix("§aCliquez pour vous connecter sur ce serveur"));
            ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/server " + entry.getKey().getName());
            builder.hoverEvent(hoverEvent).clickEvent(clickEvent);

            builder.append(CC.fromLegacy(entry.getValue().stream()
                    .filter(player -> API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator())
                    .map(player -> {
                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

                        if (profile == null) {
                            return null;
                        }

                        boolean isStaff = profile.getStaff().isStaff();
                        return (isStaff ? "§8[§cS§8]" : "") + profile.getRanks().getActiveGrant().getRank().getPrefix().substring(0, 2) +
                                player.getUsername();
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("§7,§f "))
            ));

            source.sendMessage(builder.build());
        }
        source.sendMessage(Component.empty().append(Component.text("-----------------------------------",
                NamedTextColor.GRAY, TextDecoration.STRIKETHROUGH)));
    }

    @Command(names = "send", weight = RankWeight.MOD_TEST)
    public void send(CommandSource source, @Param(name = "joueur") Player target, @Param(name = "serveur") String serverName) {
        Player sender = (Player) source;

        Optional<RegisteredServer> server = velocityEngine.getServer().getServer(serverName);
        if (server.isEmpty()) {
            sender.sendMessage(CC.error("Ce serveur n'existe pas"));
            return;
        }

        target.createConnectionRequest(server.get()).fireAndForget();
        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez envoyé ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.YELLOW))
                .append(Component.text(" sur le serveur ", NamedTextColor.WHITE))
                .append(Component.text(server.get().getServerInfo().getName(), NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.WHITE))
        );
    }

    @Command(names = "sendall", weight = RankWeight.MOD)
    public void sendAll(CommandSource source, @Param(name = "from") String from, @Param(name = "to") String to) {
        Player sender = (Player) source;

        Optional<RegisteredServer> fromServer = velocityEngine.getServer().getServer(from);
        if (fromServer.isEmpty()) {
            sender.sendMessage(CC.error("Le serveur de départ n'existe pas"));
            return;
        }

        Optional<RegisteredServer> toServer = velocityEngine.getServer().getServer(to);
        if (toServer.isEmpty()) {
            sender.sendMessage(CC.error("Le serveur d'arrivée n'existe pas"));
            return;
        }

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            if (allPlayer.getCurrentServer().isEmpty() || !allPlayer.getCurrentServer().get().getServerInfo().getName().equalsIgnoreCase(from)) {
                continue;
            }

            allPlayer.createConnectionRequest(toServer.get()).fireAndForget();
        }

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez envoyé tous les joueurs du serveur ", NamedTextColor.WHITE))
                .append(Component.text(from, NamedTextColor.YELLOW))
                .append(Component.text(" sur le serveur ", NamedTextColor.WHITE))
                .append(Component.text(to, NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.WHITE))
        );
    }

    @Command(names = "socialspy", weight = RankWeight.MOD_TEST)
    public void socialSpy(CommandSource source) {
        Player player = (Player) source;

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        profile.getStaff().setSocialSpy(!profile.getStaff().isSocialSpy());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez ", NamedTextColor.WHITE))
                .append(Component.text(profile.getStaff().isSocialSpy() ? "activé" : "désactivé", profile.getStaff().isSocialSpy() ?
                        NamedTextColor.GREEN : NamedTextColor.RED))
                .append(Component.text(" le socialspy.", NamedTextColor.WHITE)));
    }

    @Command(names = {"staffchat", "sc"}, weight = RankWeight.MOD_TEST)
    public void staffchat(CommandSource source) {
        Player player = (Player) source;
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        profile.getStaff().setStaffChat(!profile.getStaff().isStaffChat());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez ", NamedTextColor.WHITE))
                .append(Component.text(profile.getStaff().isStaffChat() ? "activé" : "désactivé", profile.getStaff().isStaffChat() ?
                        NamedTextColor.GREEN : NamedTextColor.RED))
                .append(Component.text(" le staffchat.", NamedTextColor.WHITE)));
    }
}
