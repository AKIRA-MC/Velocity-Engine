package fr.akiramc.velocity.updater;

import fr.akiramc.velocity.VelocityEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.Arrays;
import java.util.List;

public class BroadcastThread extends Thread {
    public static final List<TextComponent.Builder> COMPONENTS = Arrays.asList(
            Component.text()
                    .append(Component.newline())
                    .append(Component.text("┃ ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD))
                    .append(Component.text("Nous recherchons actuellement du personnel pour notre équipe de ", NamedTextColor.WHITE))
                    .append(Component.text("modération", NamedTextColor.DARK_AQUA, TextDecoration.BOLD))
                    .append(Component.text(".", NamedTextColor.WHITE))
                    .append(Component.newline())
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("Cliques ici pour postuler", NamedTextColor.AQUA, TextDecoration.UNDERLINED)
                            .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL, "https://akiramc.fr/recrutements")))
                    .append(Component.newline())
    );

    private final VelocityEngine velocityEngine;

    private int index = 0;

    public BroadcastThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.start();
    }

    @Override
    public void run() {
        while (true) {
            if (index >= COMPONENTS.size()) {
                index = 0;
            }

            TextComponent.Builder component = COMPONENTS.get(index);
            velocityEngine.getServer().sendMessage(component.build());
            index++;

            try {
                Thread.sleep(60 * 10 * 1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
