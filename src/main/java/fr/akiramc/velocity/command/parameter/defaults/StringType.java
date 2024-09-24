package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class StringType implements PType<String> {
    private final VelocityEngine velocityEngine;

    public String transform(CommandSource sender, String source) {
        return source;
    }

    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }

}