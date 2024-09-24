package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class PlayerType implements PType<Player> {
    private final VelocityEngine velocityEngine;

    @Override
    public Player transform(CommandSource sender, String source) {
        if (sender instanceof Player && (source.equalsIgnoreCase("self") || source.isEmpty())) {
            return ((Player) sender);
        }
        if (!(sender instanceof Player) && (source.equalsIgnoreCase("self") || source.isEmpty())) {
            return (null);
        }

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            if (allPlayer.getUsername().equalsIgnoreCase(source)) {
                return allPlayer;
            }
        }

        sender.sendMessage(CC.prefix("§cLe joueur §4" + source + "§c n'est pas en ligne.", CC.AKIRA_PREFIX));
        return null;
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (Player player : velocityEngine.getServer().getAllPlayers()) {
            if (player.getUsername().toLowerCase().startsWith(source.toLowerCase())) {
                completions.add(player.getUsername());
            }
        }

        return (completions);
    }
}