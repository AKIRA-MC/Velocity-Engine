package fr.akiramc.velocity.command.impl.commands.link;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.command.annotations.Command;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
public class LinkCommand {
    private final VelocityEngine velocityEngine;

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

        player.disconnect(CC.prefix().append(Component.text("Vous avez bien été délié de votre compte Discord.", NamedTextColor.GREEN)).build());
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

        ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/link " + code);
        HoverEvent<Component> hoverEvent = HoverEvent.showText(CC.prefix().append(Component.text("Cliquez pour copier le code")));
        player.sendMessage(CC.prefix()
                .append(Component.text("Utilisez la commande ", NamedTextColor.WHITE))
                .append(Component.text("/", NamedTextColor.GOLD))
                .append(Component.text("link ", NamedTextColor.YELLOW))
                .append(Component.text(code, NamedTextColor.GRAY))
                .append(Component.text(" sur le serveur Discord pour lier votre compte Minecraft à votre compte Discord.", NamedTextColor.WHITE))
                .append(Component.text(" (", NamedTextColor.DARK_GRAY))
                .append(Component.text("« ", NamedTextColor.YELLOW))
                .append(Component.text("Clique", NamedTextColor.GRAY))
                .append(Component.text(")", NamedTextColor.DARK_GRAY))
                .clickEvent(clickEvent)
                .hoverEvent(hoverEvent)
                .build());

    }
}
