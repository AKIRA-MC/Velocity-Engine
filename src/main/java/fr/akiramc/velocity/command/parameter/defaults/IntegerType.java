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
public class IntegerType implements PType<Integer> {
    private final VelocityEngine velocityEngine;

    @Override
    public Integer transform(CommandSource sender, String source) {
        try {
            return (Integer.parseInt(source));
        } catch (NumberFormatException exception) {
            sender.sendMessage(CC.prefix("§cCe nombre n'est pas valide.", CC.AKIRA_PREFIX));
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return new ArrayList<>();
    }
}
