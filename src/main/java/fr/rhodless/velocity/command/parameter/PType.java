package fr.rhodless.velocity.command.parameter;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import java.util.List;

public interface PType<T> {

    T transform(CommandSource sender, String string);

    List<String> complete(Player sender, String string);

}
