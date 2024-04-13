package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;

import java.util.List;
import java.util.Map;

public class BooleanType implements PType<Boolean> {

    private static final Map<String, Boolean> BOOLEAN_MAP = Map.of(
            "true", true,
            "false", false
    );

    @Override
    public Boolean transform(CommandSource sender, String string) {
        if (!BOOLEAN_MAP.containsKey(string.toLowerCase())) {
            sender.sendMessage(CC.error("Ce boolean n'est pas valide."));
            return null;
        }

        return BOOLEAN_MAP.get(string.toLowerCase());
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return BOOLEAN_MAP.keySet().stream().toList();
    }
}
