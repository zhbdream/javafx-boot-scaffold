package io.javafxboot.toolbox.util;

import java.util.HashMap;
import java.util.Map;

public final class MorseCodeUtil {

    private static final Map<Character, String> ENCODE = new HashMap<>();
    private static final Map<String, Character> DECODE = new HashMap<>();

    static {
        put('.', "-");
        put(',', "--");
        put('?', "..--");
        put('\'', ".----");
        put('!', "-.-.--");
        put('/', "-..-.");
        put('(', "-.--.");
        put(')', "-.--.-");
        put('&', ".-...");
        put(':', "---...");
        put(';', "-.-.-.");
        put('=', "-...-");
        put('+', ".-.-.");
        put('-', "-....-");
        put('_', "..--.-");
        put('"', ".-..-.");
        put('$', "...-..-");
        put('@', ".--.-.");
        put('0', "-----");
        put('1', ".----");
        put('2', "..---");
        put('3', "...--");
        put('4', "....-");
        put('5', ".....");
        put('6', "-....");
        put('7', "--...");
        put('8', "---..");
        put('9', "----.");
        put('A', ".-");
        put('B', "-...");
        put('C', "-.-.");
        put('D', "-..");
        put('E', ".");
        put('F', "..-.");
        put('G', "--.");
        put('H', "....");
        put('I', "..");
        put('J', ".---");
        put('K', "-.-");
        put('L', ".-..");
        put('M', "--");
        put('N', "-.");
        put('O', "---");
        put('P', ".--.");
        put('Q', "--.-");
        put('R', ".-.");
        put('S', "...");
        put('T', "-");
        put('U', "..-");
        put('V', "...-");
        put('W', ".--");
        put('X', "-..-");
        put('Y', "-.--");
        put('Z', "--..");
    }

    private MorseCodeUtil() {
    }

    private static void put(char c, String code) {
        ENCODE.put(c, code);
        DECODE.put(code, c);
    }

    public static String encode(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toUpperCase(text.charAt(i));
            if (c == ' ') {
                sb.append(" / ");
            } else {
                String code = ENCODE.get(c);
                if (code != null) {
                    if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                        sb.append(' ');
                    }
                    sb.append(code);
                }
            }
        }
        return sb.toString();
    }

    public static String decode(String morse) {
        if (morse == null || morse.trim().isEmpty()) {
            return "";
        }
        String[] words = morse.trim().split("\\s+/\\s+");
        StringBuilder result = new StringBuilder();
        for (int w = 0; w < words.length; w++) {
            if (w > 0) {
                result.append(' ');
            }
            String[] codes = words[w].trim().split("\\s+");
            for (String code : codes) {
                Character c = DECODE.get(code);
                if (c != null) {
                    result.append(c);
                }
            }
        }
        return result.toString();
    }
}
