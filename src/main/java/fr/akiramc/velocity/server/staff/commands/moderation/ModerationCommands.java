package fr.akiramc.velocity.server.staff.commands.moderation;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ConnectionRequestBuilder;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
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
                                "Reset des sanctions",
                                1000,
                                punishment.getDuration()
                        )
                );
                ClientAPI.getInstance().getPunishmentHandler().updatePunishment(punishment);
                i++;
            }
        }

        source.sendMessage(CC.parseText("Vous avez unban " + i + " joueurs"));
    }

    @Command(names = "lookup", weight = RankWeight.MOD_TEST)
    public void lookup(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas connecté sur un serveur", CC.AKIRA_PREFIX));
            return;
        }

        sender.sendMessage(CC.prefix("§e" + target.getUsername() + " §7est connecté sur §e" + target.getCurrentServer().get().getServerInfo().getName(), CC.AKIRA_PREFIX));
    }

    @Command(names = "whois", weight = RankWeight.MOD_TEST)
    public void whoIs(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas connecté sur un serveur", CC.AKIRA_PREFIX));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (profile == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'existe pas", CC.AKIRA_PREFIX));
            return;
        }

        ProfileDisguise disguise = profile.getDisguise();
        if (disguise.isDisguised()) {
            sender.sendMessage(CC.prefix("§3" + profile.getName() + "§b est disguise en §3" + disguise.getName(), CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas disguise", CC.AKIRA_PREFIX));
        }
    }

    @Command(names = {"playerteleport", "ptp"}, weight = RankWeight.MOD_TEST)
    public void playerTeleport(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (sender.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.prefix("§Tu n'es connecté sur aucun serveur.", CC.AKIRA_PREFIX));
            return;
        }

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas connecté sur un serveur", CC.AKIRA_PREFIX));
            return;
        }

        if (target.getCurrentServer().get().equals(sender.getCurrentServer().get())) {
            sender.sendMessage(CC.prefix("§cTu es déjà sur le même serveur que " + target.getUsername(), CC.AKIRA_PREFIX));
            return;
        }

        sender.createConnectionRequest(target.getCurrentServer().get().getServer()).fireAndForget();
        sender.sendMessage(CC.prefix("Tu as été téléporté sur le serveur de §6" + target.getUsername() + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = "glist", weight = RankWeight.MOD_TEST)
    public void serverList(CommandSource source, @Param(name = "showall", baseValue = "default", tabCompleteFlags = "showall") String showall) {
        source.sendMessage(Component.empty().append(Component.text("-----------------------------------",
                NamedTextColor.GRAY, TextDecoration.STRIKETHROUGH)));
        source.sendMessage(CC.parseText(" §8»§f Il y a un total de §a" + velocityEngine.getServer().getAllPlayers().size() +
                " §fjoueurs en ligne pour un total de §a" + velocityEngine.getServer().getAllServers().size() + " §fserveurs."));

        TextComponent.Builder servers = Component.text();

        boolean all = showall.equalsIgnoreCase("showall");
        boolean first = true;

        for (RegisteredServer allServer : velocityEngine.getServer().getAllServers()) {
            if (!first) {
                if (!all) {
                    servers.append(Component.text(", ", NamedTextColor.DARK_GRAY));
                } else {
                    servers.append(Component.newline().append(CC.parseText("  §7■ ")));
                }
            } else {
                first = false;
            }

            HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText(
                    "§eClique pour te connecter sur ce serveur"));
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

                servers.append(CC.parseText(allServer.getPlayersConnected().stream()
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
        commandSource.sendMessage(CC.prefix("Tu as été télporté sur le serveur §6build§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = "server", weight = RankWeight.MOD_TEST)
    public void server(CommandSource source, @Param(name = "serveur") String serverName) {
        Player sender = (Player) source;

        Optional<RegisteredServer> server = velocityEngine.getServer().getServer(serverName);
        if (server.isEmpty()) {
            sender.sendMessage(CC.prefix("§cCe serveur n'existe pas", CC.AKIRA_PREFIX));
            return;
        }

        sender.createConnectionRequest(server.get()).fireAndForget();
        sender.sendMessage(CC.prefix("Tu as été téléporté sur le serveur §6" + server.get().getServerInfo().getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"alert", "bc", "announce"}, weight = RankWeight.RESP)
    public void broadcast(CommandSource source, @Param(name = "message", wildcard = true) String message) {
        Profile profile = source instanceof Player player ? API.getProfileHandler().getProfile(player.getUniqueId()) : null;
        Rank currentRank = profile == null ? null : profile.getRanks().getActiveGrant().getRank();
        String prefixFormat = profile == null ? "§cConsole" : currentRank.getPrefix() +
                (currentRank.isSpaceAfterPrefix() ? " " : "") + profile.getName();

        velocityEngine.getServer().sendMessage(Component.empty());
        velocityEngine.getServer().sendMessage(CC.parseText(" §c§lANNONCE §7▎ " + prefixFormat + " §8» §3" + message));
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
        source.sendMessage(CC.parseText(" §8» §fIl y a un total de §a" + staff.size() + " §fserveurs avec du staff en ligne."));
        source.sendMessage(Component.empty());
        for (Map.Entry<ServerInfo, List<Player>> entry : staff.entrySet()) {
            TextComponent.Builder builder = Component.text().append(CC.parseText("  §7■§f"));
            builder.append(Component.text(entry.getKey().getName(), NamedTextColor.YELLOW))
                    .append(Component.text(" [", NamedTextColor.DARK_GRAY))
                    .append(Component.text(entry.getValue().size(), NamedTextColor.YELLOW))
                    .append(Component.text("]", NamedTextColor.DARK_GRAY))
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY));

            HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT,
                    CC.parseText("§eClique pour te connecter sur ce serveur"));
            ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/server " + entry.getKey().getName());
            builder.hoverEvent(hoverEvent).clickEvent(clickEvent);

            builder.append(CC.parseText(entry.getValue().stream()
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
        Optional<RegisteredServer> server = velocityEngine.getServer().getServer(serverName);
        if (server.isEmpty()) {
            source.sendMessage(CC.prefix("§cCe serveur n'existe pas", CC.AKIRA_PREFIX));
            return;
        }

        ConnectionRequestBuilder.Result result = target.createConnectionRequest(server.get()).connect().join();
        if (result.isSuccessful()) {
            source.sendMessage(CC.prefix("§a" + target.getUsername() + " §fà bien été envoyé sur le server §b" + serverName + "§f.", CC.AKIRA_PREFIX));
        } else {
            source.sendMessage(CC.prefix("§cUne erreur est survenue lors de l'envoie de §c§l" + target.getUsername() + " §cpour la raison §c§l" +
                    result.getStatus() + "§c.", CC.AKIRA_PREFIX));
        }
    }

    @Command(names = "sendall", weight = RankWeight.MOD)
    public void sendAll(CommandSource source, @Param(name = "from") String from, @Param(name = "to") String to) {
        Optional<RegisteredServer> fromServer = velocityEngine.getServer().getServer(from);
        if (fromServer.isEmpty()) {
            source.sendMessage(CC.prefix("§cLe serveur de départ n'existe pas", CC.AKIRA_PREFIX));
            return;
        }

        Optional<RegisteredServer> toServer = velocityEngine.getServer().getServer(to);
        if (toServer.isEmpty()) {
            source.sendMessage(CC.prefix("§cLe serveur d'arrivée n'existe pas", CC.AKIRA_PREFIX));
            return;
        }

        Collection<Player> allPlayers = fromServer.get().getPlayersConnected();
        int connectedPlayers = allPlayers.size();
        for (Player allPlayer : allPlayers) {
            allPlayer.createConnectionRequest(toServer.get()).fireAndForget();
        }

        source.sendMessage(CC.prefix("Vous avez envoyé §a" + connectedPlayers + "§f joueurs du serveur §6" + from + "§f sur le serveur §6" + to + "§f.", CC.AKIRA_PREFIX));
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
        player.sendMessage(CC.prefix("Tu as " + (profile.getStaff().isStaffChat() ? "§aactivé" : "§cdésactivé") + "§f ton §astaffchat§f.", CC.AKIRA_PREFIX));
    }
}
