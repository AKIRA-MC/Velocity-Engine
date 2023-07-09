package fr.rhodless.velocity.command.parameter.defaults;


import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;

import java.util.ArrayList;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class FloatType implements PType<Float> {

    @Override
    public Float transform(CommandSource sender, String source) {
        if (source.toLowerCase().contains("e")) {
            sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
            return (null);
        }

        try {
            float parsed = Float.parseFloat(source);

            if (Float.isNaN(parsed) || !Float.isFinite(parsed)) {
                sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
                return (null);
            }

            return (parsed);
        } catch (NumberFormatException exception) {
            sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }

}