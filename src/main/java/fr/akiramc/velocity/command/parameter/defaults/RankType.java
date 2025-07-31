package fr.akiramc.velocity.command.parameter.defaults;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankHandler;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RankType implements PType<Rank> {
    private final VelocityEngine velocityEngine;

    @Override
    public Rank transform(CommandSource sender, String string) {
        RankHandler rankHandler = velocityEngine.getClientAPI().getRankHandler();

        Rank rank = rankHandler.getRank(string);
        if (rank == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_rank", string));
            }
            return null;
        }

        return rank;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> toReturn = new ArrayList<>();

        RankHandler rankHandler = velocityEngine.getClientAPI().getRankHandler();
        for (Rank rank : rankHandler.getRanks()) {
            if (rank.getId().toLowerCase().startsWith(string.toLowerCase())) {
                toReturn.add(rank.getId());
            }
        }

        return toReturn;
    }
}
