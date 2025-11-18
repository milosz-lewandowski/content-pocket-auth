package pl.mewash.contentpocketauth.utils;

import java.security.SecureRandom;

public class UserFriendlyCodesGenerator {

    private static final String ALPHABET_32 = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateGrouped(int groupLength, int groupCount, char separator) {
        StringBuilder sb = new StringBuilder(groupCount * groupLength + groupCount - 1);
        for (int g = 0; g < groupCount; g++) {
            if (g > 0) sb.append(separator);
            for (int i = 0; i < groupLength; i++) {
                sb.append(ALPHABET_32.charAt(RANDOM.nextInt(ALPHABET_32.length())));
            }
        }
        return sb.toString();
    }
}
