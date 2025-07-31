package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class DoubleType implements PType<Double> {
    private final VelocityEngine velocityEngine;

    @Override
    public Double transform(CommandSource sender, String source) {
        if (source.toLowerCase().contains("e")) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return null;
        }

        try {
            double parsed = Double.parseDouble(source);

            if (Double.isNaN(parsed) || !Double.isFinite(parsed)) {
                if (sender instanceof Player player) {
                    sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
                }
                return (null);
            }

            return (parsed);
        } catch (NumberFormatException exception) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }

}