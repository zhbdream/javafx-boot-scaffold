package io.javafxboot.ssh.util;

import java.util.regex.Pattern;

/**
 * 将 SSH 终端原始输出转为 TextArea 可读的纯文本（剥离 ANSI 控制序列）。
 */
public final class TerminalTextUtil {

    /** CSI / OSC / 其他 ESC 序列 */
    private static final Pattern ANSI_ESCAPE = Pattern.compile(
            "\u001B\\[[0-9?;]*[0-9A-Za-z]"
                    + "|\u001B\\][^\u0007]*(?:\u0007|\u001B\\\\)?"
                    + "|\u001B[=>]"
                    + "|\u001B[()][AB012]"
                    + "|\u001B[6789]"
    );

    /** 保留换行与 Tab，去掉其余不可见控制字符 */
    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]");

    private TerminalTextUtil() {
    }

    public static String sanitize(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String text = ANSI_ESCAPE.matcher(raw).replaceAll("");
        text = CONTROL_CHARS.matcher(text).replaceAll("");
        // 终端常用 \r 覆写当前行，TextArea 无法模拟，直接去掉
        text = text.replace("\r", "");
        return text;
    }
}
