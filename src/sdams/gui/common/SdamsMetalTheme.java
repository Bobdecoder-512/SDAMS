package sdams.gui.common;

import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;

/**
 * Recolours the standard Swing controls (combo boxes, check boxes, tabs...) so
 * that a control nobody restyled still sits comfortably in the SDAMS palette.
 * Our own components do not depend on this; it is only a safety net.
 */
final class SdamsMetalTheme extends DefaultMetalTheme {

    private static final ColorUIResource PRIMARY1 = new ColorUIResource(0x8B93A1);
    private static final ColorUIResource PRIMARY2 = new ColorUIResource(0xF0C8C8);
    private static final ColorUIResource PRIMARY3 = new ColorUIResource(0xFBEAEA);
    private static final ColorUIResource SECONDARY1 = new ColorUIResource(0xCBD0D8);
    private static final ColorUIResource SECONDARY2 = new ColorUIResource(0x9AA1AE);
    private static final ColorUIResource SECONDARY3 = new ColorUIResource(0xF4F5F7);
    private static final ColorUIResource WHITE = new ColorUIResource(0xFFFFFF);
    private static final ColorUIResource BLACK = new ColorUIResource(0x1F2430);

    @Override
    public String getName() {
        return "SDAMS";
    }

    @Override
    protected ColorUIResource getPrimary1() {
        return PRIMARY1;
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return PRIMARY2;
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return PRIMARY3;
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return SECONDARY1;
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return SECONDARY2;
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return SECONDARY3;
    }

    @Override
    protected ColorUIResource getWhite() {
        return WHITE;
    }

    @Override
    protected ColorUIResource getBlack() {
        return BLACK;
    }
}
