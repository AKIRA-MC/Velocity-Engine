package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.ModeHandler;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankHandler;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ModeType implements PType<Mode> {
    private final VelocityEngine velocityEngine;

    @Override
    public Mode transform(CommandSource sender, String string) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();

        Mode mode = modeHandler.getMode(string);
        if (mode == null) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "mode_inexistant", string));
            }
            return null;
        }

        return mode;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> toReturn = new ArrayList<>();

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        for (Mode mode : modeHandler.getModes()) {
            if (mode.getId().toLowerCase().startsWith(string.toLowerCase())) {
                toReturn.add(mode.getId());
            }
        }

        return toReturn;
    }
}
