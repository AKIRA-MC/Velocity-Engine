package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class BooleanType implements PType<Boolean> {
    private final VelocityEngine velocityEngine;

    private static final Map<String, Boolean> BOOLEAN_MAP = Map.of(
            "true", true,
            "false", false
    );

    @Override
    public Boolean transform(CommandSource sender, String string) {
        if (!BOOLEAN_MAP.containsKey(string.toLowerCase())) {
            sender.sendMessage(CC.prefix("§cLa valeur §4" + string + "§c n'est pas un boolean.", CC.AKIRA_PREFIX));
            return null;
        }

        return BOOLEAN_MAP.get(string.toLowerCase());
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return BOOLEAN_MAP.keySet().stream().toList();
    }
}
