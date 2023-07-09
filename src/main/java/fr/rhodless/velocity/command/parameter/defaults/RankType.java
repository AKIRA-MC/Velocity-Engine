package fr.rhodless.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.shared.rank.RankHandler;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class RankType implements PType<Rank> {
    @Override
    public Rank transform(CommandSource sender, String string) {
        RankHandler rankHandler = VelocityEngine.getInstance().getClient().getRankHandler();

        Rank rank = rankHandler.getRank(string);
        if (rank == null) {
            sender.sendMessage(CC.error("Le grade §4" + string + " §cn'existe pas."));
            return null;
        }

        return rank;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> toReturn = new ArrayList<>();

        RankHandler rankHandler = VelocityEngine.getInstance().getClient().getRankHandler();
        for (Rank rank : rankHandler.getRanks()) {
            if (StringUtils.startsWithIgnoreCase(rank.getId(), string)) {
                toReturn.add(rank.getId());
            }
        }

        return toReturn;
    }
}
