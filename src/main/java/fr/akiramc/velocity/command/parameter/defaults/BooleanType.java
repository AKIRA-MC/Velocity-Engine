package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class BooleanType implements PType<Boolean> {
    private final VelocityEngine velocityEngine;

    private final List<String> possible = List.of("true", "false");

    @Override
    public Boolean transform(CommandSource sender, String string) {
        if (string.equalsIgnoreCase("true")) {
            return true;
        } else if (string.equalsIgnoreCase("false")) {
            return false;
        }
        return null;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();
        for (String value : possible) {
            if (value.toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(value);
            }
        }
        return completions;
    }
}
