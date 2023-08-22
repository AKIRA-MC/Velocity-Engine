package fr.rhodless.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;

import java.util.ArrayList;
import java.util.List;

public class IntegerType implements PType<Integer> {

    @Override
    public Integer transform(CommandSource sender, String source) {
        try {
            return (Integer.parseInt(source));
        } catch (NumberFormatException exception) {
            sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return new ArrayList<>();
    }
}
