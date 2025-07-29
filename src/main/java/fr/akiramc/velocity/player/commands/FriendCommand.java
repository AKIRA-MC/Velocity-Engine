package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.friend.ProfileFriend;
import fr.akiramc.shared.profile.modules.rank.ProfileRanks;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = {"a", "ami", "amis", "friend", "f", "friends"}, displayName = "Amis", helpCommand = "help")
public class FriendCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "add", description = "Ajouter un ami", priority = 1)
    public void addFriend(Player player, @Param(name = "joueur") Player target) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null || playerProfile == null) {
            return;
        }

        if (player.equals(target)) {
            player.sendMessage(CC.prefix("§cTu ne peux pas t'ajouter en ami.", CC.FRIEND_PREFIX));
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.prefix("§cCe joueur n'accepte pas les requêtes d'amis.", CC.FRIEND_PREFIX));
            return;
        }

        if (targetProfile.getFriends().hasFriendRequest(player.getUniqueId())) {
            player.sendMessage(CC.prefix("§cVous avez déjà envoyé une requête d'ami à ce joueur.", CC.FRIEND_PREFIX));
            return;
        }

        if (playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.prefix("§cVous êtes déjà ami avec ce joueur.", CC.FRIEND_PREFIX));
            return;
        }

        ProfileRanks ranks = playerProfile.getRanks();
        int maxFriends = ranks.hasPermission(RankWeight.CUSTOM) ? Integer.MAX_VALUE : ranks.hasPermission(RankWeight.VIP_PLUS) ? 60 : ranks.hasPermission(RankWeight.VIP) ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText("  §d§lAMIS §f▎ §fVous avez atteint la limite d'§damis§f."));
            TextComponent textComponent = Component.text("  §e[≡ §lPlus d'amis ?§e] §8(§a☀ Clique§8)")
                    .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§eClique pour en savoir plus")))
                    .clickEvent(ClickEvent.openUrl("https://store.akiramc.net"));
            player.sendMessage(textComponent);
            player.sendMessage(Component.empty());
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.prefix("§cCe joueur n'accepte pas les requêtes d'amis.", CC.FRIEND_PREFIX));
            return;
        }

        targetProfile.getFriends().addFriendRequest(player.getUniqueId());
        API.getProfileHandler().saveProfile(targetProfile);

        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §a§lDemande d'ami envoyée !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eInfo: §7Demande d'amis envoyée à §b" + target.getUsername() + "§7."));
        player.sendMessage(CC.parseText(" §f[§a?§f] §aL'invitation n'expirera jamais."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));

        target.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText(" §8» §a§lDemande d'ami reçue !"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText("  §7■ §eInfo: §b" + player.getUsername() + " §7te demande en ami."));
        target.sendMessage(CC.parseText(" §f[§a?§f] §aCette invitation n'expirera jamais."));
        target.sendMessage(Component.empty());

        Component clickMe = Component.empty()
                .append(CC.parseText("  §8[§a§lAccepter §a- ✔§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§aClique pour accepter")))
                        .clickEvent(ClickEvent.runCommand("/friend accept " + player.getUsername()))
                ).append(CC.parseText(" §8[§c§lRefuser §c- ✖§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§cClique pour refuser")))
                        .clickEvent(ClickEvent.runCommand("/friend deny " + player.getUsername()))
                );
        target.sendMessage(clickMe);
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "list", description = "Votre liste d'amis", priority = 2, async = true)
    public void friendList(Player player, @Param(name = "page", baseValue = "1") int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la récupération de votre profil.", CC.FRIEND_PREFIX));
            return;
        }

        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translate(player, "friend_list_header"));
        player.sendMessage(Component.empty());

        List<ProfileFriend> friends = new ArrayList<>(profile.getFriends().getFriends());
        friends.sort((f1, f2) -> {
            boolean f1Online = velocityEngine.getServer().getPlayer(f1.getUniqueId()).isPresent();
            boolean f2Online = velocityEngine.getServer().getPlayer(f2.getUniqueId()).isPresent();
            if (f1Online && !f2Online) {
                return -1;
            } else if (!f1Online && f2Online) {
                return 1;
            }
            return 0;
        });

        if (friends.isEmpty()) {
            player.sendMessage(CC.parseText("  §7■ §c" + CC.translateText(player, "no_friends_found")));
        } else {
            int maxPage = (int) Math.ceil((double) friends.size() / 6);
            if (page < 1 || page > maxPage) {
                page = 1;
            }

            int startIndex = (page - 1) * 6;
            int endIndex = Math.min(startIndex + 6, friends.size());

            List<ProfileFriend> paginatedFriends = friends.subList(startIndex, endIndex);

            for (ProfileFriend friend : paginatedFriends) {
                UUID friendUUID = friend.getUniqueId();
                Player friendPlayer = velocityEngine.getServer().getPlayer(friendUUID).orElse(null);

                String name = velocityEngine.getClientAPI().getProfileHandler().getUsername(friendUUID);
                if (friendPlayer == null) {
                    player.sendMessage(CC.parseText("  §7■ §c" + name));
                } else {
                    String server = friendPlayer.getCurrentServer()
                            .map(serverConnection -> serverConnection.getServerInfo().getName())
                            .orElse(null);
                    player.sendMessage(CC.parseText("  §7■ §a" + name + (server == null ? "" : " §7(§b" + server + "§7)")));
                }
            }

            player.sendMessage(Component.empty());
            if (maxPage > 1) {
                player.sendMessage(CC.parseText("  §fPage §a" + page + "/" + maxPage + " §7(§a" + friends.size() + " friends§7)"));
                player.sendMessage(CC.translate(player, "friends_page_format"));
            }
        }

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "requests", description = "Requêtes d'amis", priority = 3, async = true)
    public void requestsList(Player player, @Param(name = "page", baseValue = "1") int page)
    {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la récupération de votre profil.", CC.FRIEND_PREFIX));
            return;
        }

        List<UUID> requests = new ArrayList<>(profile.getFriends().getFriendRequests());
        if (requests.isEmpty()) {
            player.sendMessage(CC.parseText("§cAucune requête d'ami trouvée."));
            return;
        }

        int maxPage = (int) Math.ceil((double) requests.size() / 6);
        if (page < 1 || page > maxPage) {
            page = 1;
        }

        int startIndex = (page - 1) * 6;
        int endIndex = Math.min(startIndex + 6, requests.size());

        List<UUID> paginatedRequests = requests.subList(startIndex, endIndex);
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translate(player, "friend_requests_header"));
        player.sendMessage(Component.empty());

        for (UUID uuid : paginatedRequests) {
            String name = velocityEngine.getClientAPI().getProfileHandler().getUsername(uuid);

            TextComponent.Builder builder = Component.text().append(CC.parseText("  §7■ §b" + name));

            TextComponent.Builder acceptComponent = Component.text().append(CC.parseText(" §8[§a§l✔§8]")
                            .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translate(player, "friend_request_accept")))
                            .clickEvent(ClickEvent.runCommand("/friend accept " + name)));
            TextComponent.Builder denyComponent = Component.text().append(CC.parseText(" §8[§c§l✕§8]")
                            .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translate(player, "friend_request_deny")))
                            .clickEvent(ClickEvent.runCommand("/friend deny " + name)));

            player.sendMessage(builder.append(acceptComponent).append(denyComponent).build());
        }

        player.sendMessage(Component.empty());
        if (maxPage > 1) {
            player.sendMessage(CC.parseText("  §fPage §a" + page + "/" + maxPage + " §7(§a" + requests.size() + " requêtes§7)"));
            player.sendMessage(CC.translate(player, "friend_requests_page_format"));
        }

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "remove", description = "Supprimer un ami", priority = 4)
    public void removeFriend(Player player, @Param(name = "joueur") String pseudo) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + pseudo + " §cn'existe pas.", CC.FRIEND_PREFIX));
            return;
        }

        if (!profile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.prefix("§cTu n'es pas ami avec §4" + pseudo + "§c.", CC.FRIEND_PREFIX));
            return;
        }

        profile.getFriends().removeFriend(uuid);
        API.getProfileHandler().saveProfile(profile);

        API.getProfileHandler().loadProfile(uuid, profile1 -> {
            profile1.getFriends().removeFriend(player.getUniqueId());
            API.getProfileHandler().saveProfile(profile1);
        });

        player.sendMessage(CC.parseText("§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §c§lAmi supprimé avec succès !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eInfo: §7Tu n'es plus ami avec §c" + pseudo + "§7."));
        player.sendMessage(CC.parseText("  §7■ §6Raison: §eAmi supprimé"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"));
    }

    @SubCommand(names = "accept", description = "Accepter une demande", priority = 5)
    public void acceptRequest(Player player, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + pseudo + " §cn'existe pas.", CC.FRIEND_PREFIX));
            return;
        }

        if (playerProfile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.prefix("§cTu es déjà ami avec §4" + pseudo + "§c.", CC.FRIEND_PREFIX));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            player.sendMessage(CC.prefix("§cTu n'as pas reçu de requête d'ami de §4" + pseudo + "§c.", CC.FRIEND_PREFIX));
            return;
        }

        ProfileRanks ranks = playerProfile.getRanks();
        int maxFriends = ranks.hasPermission(RankWeight.CUSTOM) ? Integer.MAX_VALUE : ranks.hasPermission(RankWeight.VIP_PLUS) ? 60 : ranks.hasPermission(RankWeight.VIP) ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText("  §d§lAMIS §f▎ §fVous avez atteint la limite d'§damis§f."));
            TextComponent textComponent = Component.text("  §e[≡ §lPlus d'amis ?§e] §8(§a☀ Clique§8)")
                    .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.parseText("§eClique pour en savoir plus")))
                    .clickEvent(ClickEvent.openUrl("https://store.akiramc.net"));
            player.sendMessage(textComponent);
            player.sendMessage(Component.empty());
            return;
        }

        API.getProfileHandler().loadProfile(uuid, profile -> {
            if (profile == null) {
                player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la récupération du profil.", CC.FRIEND_PREFIX));
                return;
            }

            playerProfile.getFriends().removeFriendRequest(uuid);
            playerProfile.getFriends().addFriend(uuid);
            API.getProfileHandler().saveProfile(playerProfile);

            profile.getFriends().addFriend(player.getUniqueId());
            API.getProfileHandler().saveProfile(profile);

            sendNewFriendMessage(profile, player);

            velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(targetPlayer -> {
                sendNewFriendMessage(playerProfile, targetPlayer);
            });
        });
    }

    private void sendNewFriendMessage(Profile addedFriend, Player player) {
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §a§lNouvel ami ajouté !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eInfo: §b" + addedFriend.getName() + " §7est désormais votre ami."));
        player.sendMessage(CC.parseText(" §f[§a?§f] §aVous êtes désormais tous les deux amis."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "deny", description = "Refuser une demande", priority = 6)
    public void denyRequest(Player sender, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + pseudo + " §cn'existe pas.", CC.FRIEND_PREFIX));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            sender.sendMessage(CC.prefix("§cTu n'as pas reçu de requête d'ami de §4" + pseudo + "§c.", CC.FRIEND_PREFIX));
            return;
        }

        sender.sendMessage(CC.parseText("§7▎ §f(§c✖§f) §fTu as refusé la demande d'ami de §c" + pseudo + "§f."));
        playerProfile.getFriends().removeFriendRequest(uuid);
        API.getProfileHandler().saveProfile(playerProfile);
    }
}
