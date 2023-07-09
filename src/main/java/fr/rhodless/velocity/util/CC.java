package fr.rhodless.velocity.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/*
 * This file is part of AKIRA.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class CC {
    public static final String PREFIX = "§7§l┃§f ";

    public static Component error(String s) {
        String format = "§4§l┃§c " + s;

        return LegacyComponentSerializer.legacyAmpersand().deserialize(format);
    }

    public static Component prefix(String s) {
        String format = PREFIX + "§f" + s;

        return LegacyComponentSerializer.legacyAmpersand().deserialize(format);
    }

    public static Component translate(String s) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(s);
    }

    public static String translateAlternateColorCodes(String textToTranslate) {
        char[] b = textToTranslate.toCharArray();

        for(int i = 0; i < b.length - 1; ++i) {
            if (b[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(b[i + 1]) > -1) {
                b[i] = 167;
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }
        }

        return new String(b);
    }
}
