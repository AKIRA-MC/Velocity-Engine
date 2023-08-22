package fr.rhodless.velocity.command.parameter.defaults;


import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlayerType implements PType<Player> {
    @Override
    public Player transform(CommandSource sender, String source) {
        if (sender instanceof Player && (source.equalsIgnoreCase("self") || source.equals(""))) {
            return ((Player) sender);
        }
        if (!(sender instanceof Player) && (source.equalsIgnoreCase("self") || source.equals(""))) {
            return (null);
        }

        Optional<Player> player = VelocityEngine.getInstance().getServer().getPlayer(source);

        if (player.isEmpty()) {
            if (sender instanceof Player) {
                sender.sendMessage(CC.error("Ce joueur n'est pas connecté."));
            }
            return null;
        }

        return player.get();
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (Player player : VelocityEngine.getInstance().getServer().getAllPlayers()) {
            if (player.getUsername().toLowerCase().startsWith(source.toLowerCase())) {
                completions.add(player.getUsername());
            }
        }

        return (completions);
    }
}