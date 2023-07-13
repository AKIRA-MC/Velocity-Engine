package fr.rhodless.velocity.command.impl;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.SubCommand;

@MainCommand(names = {"a", "ami", "amis", "friend", "f", "friends"}, displayName = "Amis", helpCommand = "help")
public class FriendCommand {
    @SubCommand(names = "list", description = "Liste de vos amis")
    public void friendList(Player player) {

    }
}
