package fr.akiramc.velocity.server.updater;

import fr.akiramc.shared.API;
import fr.akiramc.velocity.VelocityEngine;
import net.kyori.adventure.text.TextComponent;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BroadcastThread {
    public static final List<Collection<TextComponent.Builder>> COMPONENTS = List.of(
            /*Arrays.asList(
                    Component.text(),
                    Component.text()
                            .append(Component.text("┃ ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD))
                            .append(Component.text("Nous recherchons actuellement du personnel pour notre équipe de ", NamedTextColor.WHITE))
                            .append(Component.text("modération", NamedTextColor.DARK_AQUA, TextDecoration.BOLD))
                            .append(Component.text(". ", NamedTextColor.WHITE))
                            .append(Component.text("[", NamedTextColor.AQUA))
                            .append(Component.text("✦", NamedTextColor.DARK_AQUA))
                            .append(Component.text(" Postuler]", NamedTextColor.AQUA))
                            .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL, "https://akiramc.fr/recrutements")),
                    Component.text()
            )*/ // todo remake
    );

    private final VelocityEngine velocityEngine;

    private int index = 0;

    public BroadcastThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        velocityEngine.getClientAPI().getExecutorService().scheduleAtFixedRate(this::run, 0, 10 * 60, TimeUnit.SECONDS);
    }

    public void run() {
        if (COMPONENTS.isEmpty()) {
            return;
        }

        if (index >= COMPONENTS.size()) {
            index = 0;
        }

        Collection<TextComponent.Builder> component = COMPONENTS.get(index);
        for (TextComponent.Builder builder : component) {
            velocityEngine.getServer().sendMessage(builder.build());
        }
        index++;
    }
}
