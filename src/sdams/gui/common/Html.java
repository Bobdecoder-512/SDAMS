package sdams.gui.common;

/** Tiny helper for labels that must wrap: plain text in, safe HTML out. */
public final class Html {

    private Html() {
    }

    /** Escapes &, < and > and turns line breaks into <br>. */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '\n':
                    out.append("<br>");
                    break;
                case '\r':
                    break;
                default:
                    out.append(c);
            }
        }
        return out.toString();
    }

    /** Text for a JLabel that wraps at the given pixel width. */
    public static String paragraph(String text, int widthPx) {
        return "<html><body style='width: " + widthPx + "px'>" + escape(text) + "</body></html>";
    }
}
