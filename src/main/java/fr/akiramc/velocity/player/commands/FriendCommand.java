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
@MainCommand(names = {"a", "ami", "amis", "friend", "f", "friends"}, displayName = "Amis", helpCommand = "help", keyDescription = true)
public class FriendCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "add", description = "friend_cmd_add", priority = 1)
    public void addFriend(Player player, @Param(name = "joueur") Player target) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null || playerProfile == null) {
            return;
        }

        if (player.equals(target)) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "friend_cannot_add_self", "§cTu ne peux pas t'ajouter en ami."));
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "friend_requests_disabled", "§cCe joueur n'accepte pas les requêtes d'amis."));
            return;
        }

        if (targetProfile.getFriends().hasFriendRequest(player.getUniqueId())) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "friend_request_already_sent", "§cVous avez déjà envoyé une requête d'ami à ce joueur."));
            return;
        }

        if (playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "friend_already_friends", "§cVous êtes déjà ami avec ce joueur."));
            return;
        }

        ProfileRanks ranks = playerProfile.getRanks();
        int maxFriends = ranks.hasPermission(RankWeight.CUSTOM) ? Integer.MAX_VALUE : ranks.hasPermission(RankWeight.VIP_PLUS) ? 60 : ranks.hasPermission(RankWeight.VIP) ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(Component.empty());
            player.sendMessage(CC.translateOrDefault(player, "friend_limit_reached", "  §d§lAMIS §f▎ §fVous avez atteint la limite d'§damis§f."));
            TextComponent textComponent = Component.text(CC.translateText(player, "friend_get_more_friends", "  §e[≡ §lPlus d'amis ?§e] §8(§a☀ Clique§8)"))
                    .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(player, "click_to_learn_more", "§eClique pour en savoir plus")))
                    .clickEvent(ClickEvent.openUrl("https://store.akiramc.net"));
            player.sendMessage(textComponent);
            player.sendMessage(Component.empty());
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "friend_requests_disabled", "§cCe joueur n'accepte pas les requêtes d'amis."));
            return;
        }

        targetProfile.getFriends().addFriendRequest(player.getUniqueId());
        API.getProfileHandler().saveProfile(targetProfile);

        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "friend_request_sent_header", " §8» §a§lDemande d'ami envoyée !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "friend_request_sent_info", "  §7■ §eInfo: §7Demande d'amis envoyée à §b{0}§7.", target.getUsername()));
        player.sendMessage(CC.translateOrDefault(player, "friend_invitation_never_expires", " §f[§a?§f] §aL'invitation n'expirera jamais."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));

        target.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.translateOrDefault(target, "friend_request_received_header", " §8» §a§lDemande d'ami reçue !"));
        target.sendMessage(Component.empty());
        target.sendMessage(CC.translateOrDefault(target, "friend_request_received_info", "  §7■ §eInfo: §b{0} §7te demande en ami.", player.getUsername()));
        target.sendMessage(CC.translateOrDefault(target, "friend_invitation_never_expires", " §f[§a?§f] §aCette invitation n'expirera jamais."));
        target.sendMessage(Component.empty());

        Component clickMe = Component.empty()
                .append(CC.translateOrDefault(target, "friend_accept_button", "  §8[§a§lAccepter §a- ✔§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(target, "click_to_accept", "§aClique pour accepter")))
                        .clickEvent(ClickEvent.runCommand("/friend accept " + player.getUsername()))
                ).append(CC.translateOrDefault(target, "friend_deny_button", " §8[§c§lRefuser §c- ✖§8]")
                        .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(target, "click_to_deny", "§cClique pour refuser")))
                        .clickEvent(ClickEvent.runCommand("/friend deny " + player.getUsername()))
                );
        target.sendMessage(clickMe);
        target.sendMessage(Component.empty());
        target.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "list", description = "friend_cmd_list", priority = 2, async = true)
    public void friendList(Player player, @Param(name = "page", baseValue = "1") int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "profile_load_error", "§cUne erreur est survenue lors de la récupération de votre profil."));
            return;
        }

        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "friend_list_header", " §8» §a§lListe d'amis"));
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
                    player.sendMessage(CC.translateOrDefault(player, "friend_offline", "  §7■ §c{0}", name));
                } else {
                    String server = friendPlayer.getCurrentServer()
                            .map(serverConnection -> serverConnection.getServerInfo().getName())
                            .orElse(null);
                    player.sendMessage(CC.translateOrDefault(player, server == null ? "friend_online" : "friend_online_with_server", server == null ? "  §7■ §a{0}" : "  §7■ §a{0} §7(§b{1}§7)", name, server));
                }
            }

            player.sendMessage(Component.empty());
            if (maxPage > 1) {
                player.sendMessage(CC.translateOrDefault(player, "friend_list_page_info", "  §fPage §a{0}/{1} §7(§a{2} friends§7)", String.valueOf(page), String.valueOf(maxPage), String.valueOf(friends.size())));
                player.sendMessage(CC.translateOrDefault(player, "friends_page_format", "  §fUtilisez /friend list <page> pour naviguer."));
            }
        }

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "requests", description = "friend_cmd_requests", priority = 3, async = true)
    public void requestsList(Player player, @Param(name = "page", baseValue = "1") int page)
    {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "profile_load_error", "§cUne erreur est survenue lors de la récupération de votre profil."));
            return;
        }

        List<UUID> requests = new ArrayList<>(profile.getFriends().getFriendRequests());
        if (requests.isEmpty()) {
            player.sendMessage(CC.translateOrDefault(player, "no_friend_requests", "§cAucune requête d'ami trouvée."));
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
        player.sendMessage(CC.translateOrDefault(player, "friend_requests_header", " §8» §a§lRequêtes d'amis"));
        player.sendMessage(Component.empty());

        for (UUID uuid : paginatedRequests) {
            String name = velocityEngine.getClientAPI().getProfileHandler().getUsername(uuid);

            TextComponent.Builder builder = Component.text().append(CC.parseText("  §7■ §b" + name));

            TextComponent.Builder acceptComponent = Component.text().append(CC.parseText(" §8[§a§l✔§8]")
                            .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(player, "friend_request_accept", "§aClique pour accepter")))
                            .clickEvent(ClickEvent.runCommand("/friend accept " + name)));
            TextComponent.Builder denyComponent = Component.text().append(CC.parseText(" §8[§c§l✕§8]")
                            .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(player, "friend_request_deny", "§cClique pour refuser")))
                            .clickEvent(ClickEvent.runCommand("/friend deny " + name)));

            player.sendMessage(builder.append(acceptComponent).append(denyComponent).build());
        }

        player.sendMessage(Component.empty());
        if (maxPage > 1) {
            player.sendMessage(CC.translateOrDefault(player, "friend_requests_page_info", "  §fPage §a{0}/{1} §7(§a{2} requêtes§7)", String.valueOf(page), String.valueOf(maxPage), String.valueOf(requests.size())));
            player.sendMessage(CC.translateOrDefault(player, "friend_requests_page_format", "  §fUtilisez /friend requests <page> pour naviguer."));
        }

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "remove", description = "friend_cmd_remove", priority = 4)
    public void removeFriend(Player player, @Param(name = "joueur") String pseudo) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "player_not_found", "§cLe joueur §4{0} §cn'existe pas.", pseudo));
            return;
        }

        if (!profile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "not_friends_with", "§cTu n'es pas ami avec §4{0}§c.", pseudo));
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
        player.sendMessage(CC.translateOrDefault(player, "friend_removed_header", " §8» §c§lAmi supprimé avec succès !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "friend_removed_info", "  §7■ §eInfo: §7Tu n'es plus ami avec §c{0}§7.", pseudo));
        player.sendMessage(CC.translateOrDefault(player, "friend_removed_reason", "  §7■ §6Raison: §eAmi supprimé"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"));
    }

    @SubCommand(names = "accept", description = "friend_cmd_accept", priority = 5)
    public void acceptRequest(Player player, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "player_not_found", "§cLe joueur §4{0} §cn'existe pas.", pseudo));
            return;
        }

        if (playerProfile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "already_friends_with", "§cTu es déjà ami avec §4{0}§c.", pseudo));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "no_friend_request_from", "§cTu n'as pas reçu de requête d'ami de §4{0}§c.", pseudo));
            return;
        }

        ProfileRanks ranks = playerProfile.getRanks();
        int maxFriends = ranks.hasPermission(RankWeight.CUSTOM) ? Integer.MAX_VALUE : ranks.hasPermission(RankWeight.VIP_PLUS) ? 60 : ranks.hasPermission(RankWeight.VIP) ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(Component.empty());
            player.sendMessage(CC.translateOrDefault(player, "friend_limit_reached", "  §d§lAMIS §f▎ §fVous avez atteint la limite d'§damis§f."));
            TextComponent textComponent = Component.text(CC.translateText(player, "friend_get_more_friends", "  §e[≡ §lPlus d'amis ?§e] §8(§a☀ Clique§8)"))
                    .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.translateOrDefault(player, "click_to_learn_more", "§eClique pour en savoir plus")))
                    .clickEvent(ClickEvent.openUrl("https://store.akiramc.net"));
            player.sendMessage(textComponent);
            player.sendMessage(Component.empty());
            return;
        }

        API.getProfileHandler().loadProfile(uuid, profile -> {
            if (profile == null) {
                player.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, player, "profile_load_error", "§cUne erreur est survenue lors de la récupération du profil."));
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
        player.sendMessage(CC.translateOrDefault(player, "new_friend_added_header", " §8» §a§lNouvel ami ajouté !"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "new_friend_added_info", "  §7■ §eInfo: §b{0} §7est désormais votre ami.", addedFriend.getName()));
        player.sendMessage(CC.translateOrDefault(player, "now_both_friends", " §f[§a?§f] §aVous êtes désormais tous les deux amis."));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
    }

    @SubCommand(names = "deny", description = "friend_cmd_deny", priority = 6)
    public void denyRequest(Player sender, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            sender.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, sender, "player_not_found", "§cLe joueur §4{0} §cn'existe pas.", pseudo));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            sender.sendMessage(CC.translateOrDefault(CC.FRIEND_PREFIX, sender, "no_friend_request_from", "§cTu n'as pas reçu de requête d'ami de §4{0}§c.", pseudo));
            return;
        }

        sender.sendMessage(CC.translateOrDefault(sender, "friend_request_denied", "§7▎ §f(§c✖§f) §fTu as refusé la demande d'ami de §c{0}§f.", pseudo));
        playerProfile.getFriends().removeFriendRequest(uuid);
        API.getProfileHandler().saveProfile(playerProfile);
    }
}
