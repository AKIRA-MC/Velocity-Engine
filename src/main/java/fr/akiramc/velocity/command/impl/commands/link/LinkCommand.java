package fr.akiramc.velocity.command.impl.commands.link;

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
import fr.akiramc.velocity.server.scheduler.Scheduler;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class LinkCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = "haship", weight = RankWeight.ADMIN)
    public void hashIp(Player player, @Param(name = "ip") String ip) {
        player.sendMessage(CC.fromLegacyPrefix("Hashed ip is: §a" + HashUtils.hash(ip)));
    }

    @Command(names = "linkallmatches", weight = RankWeight.ADMIN)
    public void linkAllMatches(Player player) {
        if (ClientAPI.DEV) {
            player.sendMessage(CC.error("This command is only available in dev mode."));
            return;
        }

        API.getExecutorService().execute(() -> {
            AtomicInteger i = new AtomicInteger();
            AtomicInteger j = new AtomicInteger();
            velocityEngine.getClientAPI().getMongoHandler().getMatchCollection().findHistories()
                    .doOnError(Throwable::printStackTrace)
                    .subscribe(clientMatchData -> {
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
                    }, Throwable::printStackTrace, () -> player.sendMessage(CC.fromLegacyPrefix("Inserted " + i + " matches. Updated " + j + " profiles.")));
            player.sendMessage(CC.fromLegacyPrefix("Starting to insert matches..."));
        });
    }

    @Command(names = "unlink")
    public void unlink(Player player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getDiscordId() == null) {
            player.sendMessage(CC.error("Vous n'êtes pas lié à un compte Discord."));
            return;
        }

        ClientProfileHandler profileHandler = velocityEngine.getClientAPI().getProfileHandler();

        String discordId = profile.getDiscordId();
        profile.setDiscordId(null);
        profileHandler.getDiscordToUUIDCache().removeAsync(discordId);
        profileHandler.saveProfile(profile);

        new Scheduler.Builder()
                .asLaterTask(40)
                .asTask(() -> player.disconnect(CC.prefix().append(
                        Component.text("Vous avez bien été délié de votre compte Discord.", NamedTextColor.GREEN)).build()))
                .run();
    }

    @Command(names = "link")
    public void link(Player player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (velocityEngine.getClientAPI().getProfileHandler().hasCode(profile.getUniqueId())) {
            player.sendMessage(CC.error("Vous avez déjà un code de liage."));
            return;
        }

        if (profile.getDiscordId() != null) {
            player.sendMessage(CC.error("Vous êtes déjà lié à un compte Discord."));
            return;
        }

        int code = (int) (Math.random() * 1000000);
        velocityEngine.getClientAPI().getProfileHandler().getDiscordCodeToUUIDCache().putAsync(code, profile.getUniqueId());

        ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, String.valueOf(code));
        HoverEvent<Component> hoverEvent = HoverEvent.showText(CC.prefix().append(Component.text("Cliquez pour copier le code")));
        player.sendMessage(CC.prefix()
                .append(Component.text("Copiez le code et suivez les instructions sur le channel ", NamedTextColor.WHITE))
                .append(Component.text("#", NamedTextColor.GOLD))
                .append(Component.text("lier-son-compte", NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.WHITE)));
        player.sendMessage(CC.prefix()
                .append(Component.text("Votre code est '", NamedTextColor.WHITE))
                .append(Component.text(code, NamedTextColor.GOLD))
                .append(Component.text("'.", NamedTextColor.WHITE))
                .append(Component.text(" (", NamedTextColor.DARK_GRAY))
                .append(Component.text("« ", NamedTextColor.YELLOW))
                .append(Component.text("Clique", NamedTextColor.GRAY))
                .append(Component.text(")", NamedTextColor.DARK_GRAY))
                .clickEvent(clickEvent)
                .hoverEvent(hoverEvent)
                .build());

    }
}
