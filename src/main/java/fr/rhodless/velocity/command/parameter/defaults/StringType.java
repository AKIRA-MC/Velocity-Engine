package fr.rhodless.velocity.command.parameter.defaults;


import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.command.parameter.PType;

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
public class StringType implements PType<String> {

    public String transform(CommandSource sender, String source) {
        return source;
    }

    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }

}