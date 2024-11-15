package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.ClientMatch;
import fr.akiramc.shared.match.impl.ClientMatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.match.ProfileMatch;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.HashUtils;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.scheduler.Scheduler;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class LinkCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = "haship", weight = RankWeight.ADMIN)
    public void hashIp(Player player, @Param(name = "ip") String ip) {
        player.sendMessage(CC.parseText("§aHashed ip is: §a" + HashUtils.hash(ip)));
    }

    @Command(names = "unhaship", weight = 1000)
    public void unhashIp(Player player, @Param(name = "hash") String hash) {
        Set<String> allIps = velocityEngine.getClientAPI().getConnectionHandler().getCache().keySet();
        player.sendMessage(CC.prefix("Parsing a total of §a" + allIps.size() + "§f ips...", CC.AKIRA_PREFIX));

        for (String ip : allIps) {
            if (HashUtils.hash(ip).equals(hash)) {
                player.sendMessage(CC.prefix("§a" + ip, CC.AKIRA_PREFIX));
                return;
            }
        }

        player.sendMessage(CC.prefix("§cNo ip found for hash §a" + hash, CC.AKIRA_PREFIX));
    }

    @Command(names = "linkallmatches", weight = RankWeight.ADMIN)
    public void linkAllMatches(Player player) {
        if (ClientAPI.DEV) {
            player.sendMessage(CC.parseText("§cThis command is only available in dev mode."));
            return;
        }

        API.getExecutorService().execute(() -> {
            AtomicInteger i = new AtomicInteger();
            AtomicInteger j = new AtomicInteger();
            velocityEngine.getClientAPI().getMongoHandler().getMatchCollection().findMatches().doOnError(Throwable::printStackTrace).subscribe(clientMatchData -> {
                ClientMatch match = clientMatchData.getMatch();
                if (match instanceof ClientMatchUHC<?, ?> matchUHC) {
                    for (MatchUHCProfile profiles : matchUHC.getProfiles()) {
                        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(profiles.getUniqueId());
                        if (profile == null) {
                            continue;
                        }

                        ProfileMatch profileMatch = profile.getMatch();
                        if (!profileMatch.getMatchIds().contains(clientMatchData.getId())) {
                            System.out.println("Adding match " + clientMatchData.getId() + " to " + profile.getName());
                            profile.getMatch().addMatchId(clientMatchData.getId());
                            velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
                            j.getAndIncrement();
                        }
                    }
                    i.getAndIncrement();
                }
            }, Throwable::printStackTrace, () -> player.sendMessage(CC.parseText("Inserted " + i + " matches. Updated " + j + " profiles.")));
            player.sendMessage(CC.parseText("§aStarting to insert matches..."));
        });
    }

    @Command(names = "unlink")
    public void unlink(Player player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getDiscordId() == null) {
            player.sendMessage(CC.prefix("§cTu n'es pas lié à un compte Discord.", CC.AKIRA_PREFIX));
            return;
        }

        ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();

        String discordId = profile.getDiscordId();
        profile.setDiscordId(null);
        profileHandler.getDiscordToUUIDCache().removeAsync(discordId);
        profileHandler.saveProfile(profile);

        List<String> message = List.of(
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                " ",
                "§6§lAKIRA §7▎ §cCompte délié",
                " ",
                "§f[§c?§f] §fTon compte §9Discord §f a bien été §cdélié",
                " ",
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
        );

        new Scheduler.Builder().asLaterTask(40).asTask(() -> player.disconnect(CC.parseText(String.join("\n", message.toArray(new String[0]))))).run();
    }

    @Command(names = "link")
    public void link(Player player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getDiscordId() != null) {
            player.sendMessage(CC.prefix("§cTu es déjà lié à un compte Discord.", CC.AKIRA_PREFIX));
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().hasCode(profile.getUniqueId())) {
            player.sendMessage(CC.prefix("§cTu possèdes déjà un code de liage. Pour le réinitialiser, il te suffit de te " +
                    "déconnecter et de te reconnecter.", CC.AKIRA_PREFIX));
            return;
        }

        int code = (int) (Math.random() * 1000000);
        velocityEngine.getClientAPI().getProfileHandler().getDiscordCodeToUUIDCache().putAsync(code, profile.getUniqueId());

        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §8» §9§lCode de liaison Discord"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("  §7■ §eInfo: §7Rentre le code dans §b#lier-son-compte"));

        Component component = Component.text("  §7■ §6Code: §e" + code + " §7(§e§lCopier §e- ➲§7)")
                .hoverEvent(CC.parseText("§eClique pour copier le code"))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, String.valueOf(code)));
        player.sendMessage(component);

        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText(" §f[§9☰§f] §bdiscord.gg/akiramc"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.parseText("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+"));

    }
}
