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
public class FloatType implements PType<Float> {
    private final VelocityEngine velocityEngine;

    @Override
    public Float transform(CommandSource sender, String source) {
        if (source.toLowerCase().contains("e")) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return (null);
        }

        try {
            float parsed = Float.parseFloat(source);

            if (Float.isNaN(parsed) || !Float.isFinite(parsed)) {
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