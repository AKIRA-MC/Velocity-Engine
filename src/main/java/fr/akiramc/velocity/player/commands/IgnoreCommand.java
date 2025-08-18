package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@MainCommand(names = {"i", "ignore"}, displayName = "Ignorer", helpCommand = "help", keyDescription = true)
public class IgnoreCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", description = "ignore_cmd_list", priority = 1, async = true)
    public void ignoreList(Player player, @Param(name = "page", baseValue = "1") int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "profile_load_error", "§cUne erreur est survenue lors de la récupération de votre profil."));
            return;
        }

        player.sendMessage(CC.parseText("§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translateOrDefault(player, "ignore_list_header", " §8» §c§lListe des joueurs ignorés"));
        player.sendMessage(Component.empty());

        List<String> ignoredPlayers = new ArrayList<>(profile.getBlocks().getIgnoredPlayers());
        
        if (ignoredPlayers.isEmpty()) {
            player.sendMessage(CC.translateOrDefault(player, "no_ignored_players", "  §7■ §cAucun joueur ignoré"));
        } else {
            int maxPage = (int) Math.ceil((double) ignoredPlayers.size() / 6);
            if (page < 1 || page > maxPage) {
                page = 1;
            }

            int startIndex = (page - 1) * 6;
            int endIndex = Math.min(startIndex + 6, ignoredPlayers.size());

            List<String> paginatedIgnored = ignoredPlayers.subList(startIndex, endIndex);

            for (String ignoredPlayer : paginatedIgnored) {
                player.sendMessage(CC.translateOrDefault(player, "ignored_player_entry", "  §7■ §c{0}", ignoredPlayer));
            }

            player.sendMessage(Component.empty());
            if (maxPage > 1) {
                player.sendMessage(CC.translateOrDefault(player, "ignore_list_page_info", "  §fPage §a{0}/{1} §7(§a{2} joueurs ignorés§7)", String.valueOf(page), String.valueOf(maxPage), String.valueOf(ignoredPlayers.size())));
                player.sendMessage(CC.translateOrDefault(player, "ignore_page_format", "  §fUtilisez /ignore list <page> pour naviguer."));
            }
        }

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"));
    }

    @SubCommand(names = "add", description = "ignore_cmd_add", priority = 2)
    public void ignoreAdd(Player player, @Param(name = "joueur") Player target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getBlocks().isIgnored(target.getUsername())) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "already_ignoring_player", "§cVous ignorez déjà ce joueur."));
            return;
        }

        Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "player_not_found", "§cLe joueur §4{0} §cn'existe pas.", target.getUsername()));
            return;
        }

        profile.getBlocks().addIgnored(target.getUsername());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "player_ignored", "§fVous ignorez désormais §c{0}§f.", target.getUsername()));
    }

    @SubCommand(names = "remove", description = "ignore_cmd_remove", priority = 3)
    public void ignoreRemove(Player player, @Param(name = "joueur") String target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (!profile.getBlocks().isIgnored(target)) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "not_ignoring_player", "§cVous n'ignorez pas ce joueur."));
            return;
        }

        profile.getBlocks().removeIgnored(target);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "player_unignored", "§fVous n'ignorez plus le joueur §a{0}§f.", target));
    }
}
