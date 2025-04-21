package fr.akiramc.velocity.util;

public class StringUtil {
    public static String centerText(String text, int centerPx) {
        boolean isBold = text.contains("§l");

        String cleanText = text.replaceAll("§[0-9a-fk-or]", "");

        int messagePxSize = 0;
        boolean previousCode = false;

        for (char c : text.toCharArray()) {
            if (c == '§') {
                previousCode = true;
                continue;
            }

            if (previousCode) {
                previousCode = false;
                continue;
            }

            if (c == 'i' || c == 'l' || c == '\'') {
                messagePxSize += 2;
            } else if (c == '.') {
                messagePxSize += 1;
            } else {
                messagePxSize += 6;
            }

            if (isBold) messagePxSize += 1;
        }

        int halvedMessageSize = messagePxSize / 2;
        int toCompensate = centerPx - halvedMessageSize;
        int spaceLength = 4;
        int spaces = toCompensate / spaceLength;

        StringBuilder centeredText = new StringBuilder();
        for (int i = 0; i < spaces; i++) {
            centeredText.append(" ");
        }
        centeredText.append(text);

        return centeredText.toString();
    }


    public static String defaultCenter(String text) {
        return centerText(text, 154);
    }
}
