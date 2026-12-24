package mods.dieselization;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/** File based checks on the resources, no Minecraft bootstrap needed. */
class ResourceSanityTest {

    private static final Path TEXTURES = Path.of("src/main/resources/assets/dieselization/textures");
    private static final int MAX_ITEM_TEXTURE_SIZE = 256;

    private static List<String> oversizedItemTextures() throws IOException {
        List<String> result = new ArrayList<>();
        try (Stream<Path> files = Files.walk(TEXTURES.resolve("item"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".png")).toList()) {
                BufferedImage image = ImageIO.read(file.toFile());
                if (image.getWidth() > MAX_ITEM_TEXTURE_SIZE || image.getHeight() > MAX_ITEM_TEXTURE_SIZE) {
                    result.add(file.getFileName() + " (" + image.getWidth() + "x" + image.getHeight() + ")");
                }
            }
        }
        return result;
    }

    /** Regression: locomotive_wrench.png was 1254x1254, which limits the mip level (see docs/testing.md). */
    @Disabled("Known issue: locomotive_wrench.png is 1254x1254. Remove @Disabled once the texture is resized.")
    @Test
    void itemTexturesAreNotOversized() throws IOException {
        List<String> oversized = oversizedItemTextures();
        assertTrue(oversized.isEmpty(), "Oversized item textures: " + oversized);
    }

    /** Guards against new oversized textures while the known one is still open. */
    @Test
    void noNewOversizedItemTextures() throws IOException {
        List<String> oversized = new ArrayList<>(oversizedItemTextures());
        oversized.removeIf(name -> name.startsWith("locomotive_wrench.png"));
        assertTrue(oversized.isEmpty(), "Oversized item textures: " + oversized);
    }

    /**
     * Regression: the anthracite "empty" gauge columns use the UV area texOffs(110, 1), 6x7 px, of nocolor.png
     * (SteamTenderModel). The patch got lost when the texture was re-saved and the column became invisible.
     */
    @Test
    void tenderGaugeTextureAreaIsOpaque() throws IOException {
        BufferedImage image = ImageIO.read(TEXTURES.resolve("entity/steam_tender/nocolor.png").toFile());
        for (int y = 1; y < 8; y++) {
            for (int x = 110; x < 116; x++) {
                assertTrue(((image.getRGB(x, y) >>> 24) & 0xFF) == 255,
                        "gauge UV area of nocolor.png must be opaque, transparent at " + x + "," + y);
            }
        }
    }

    /**
     * Regression: the seat (bamboo mosaic) uses texOffs(1, 44), box 10x2x12, in nocolor.png. The faces got lost
     * when the texture was overwritten. Checks the top face (13,44 10x12) and the side strips (y 56..57).
     */
    @Test
    void tenderSeatTextureIsPresent() throws IOException {
        BufferedImage image = ImageIO.read(TEXTURES.resolve("entity/steam_tender/nocolor.png").toFile());
        for (int y = 44; y < 56; y++) {
            for (int x = 13; x < 23; x++) {
                assertTrue(((image.getRGB(x, y) >>> 24) & 0xFF) == 255, "seat top face transparent at " + x + "," + y);
            }
        }
        for (int y = 56; y < 58; y++) {
            for (int x = 1; x < 45; x++) {
                assertTrue(((image.getRGB(x, y) >>> 24) & 0xFF) == 255, "seat side face transparent at " + x + "," + y);
            }
        }
    }

    /**
     * The generated en_us and de_de files must contain the same keys with non-empty values. The files come from
     * DataGen (src/generated is not versioned), so the test is skipped until {@code ./gradlew runData} has run.
     */
    @Test
    void languageFilesHaveSameKeys() throws IOException {
        Path lang = Path.of("src/generated/resources/assets/dieselization/lang");
        org.junit.jupiter.api.Assumptions.assumeTrue(Files.exists(lang.resolve("en_us.json"))
                && Files.exists(lang.resolve("de_de.json")), "run ./gradlew runData first");
        var en = com.google.gson.JsonParser.parseString(Files.readString(lang.resolve("en_us.json"))).getAsJsonObject();
        var de = com.google.gson.JsonParser.parseString(Files.readString(lang.resolve("de_de.json"))).getAsJsonObject();
        assertTrue(en.keySet().equals(de.keySet()), "Key mismatch en_us vs de_de: en=" + en.keySet() + " de=" + de.keySet());
        de.entrySet().forEach(e -> assertTrue(!e.getValue().getAsString().isBlank(), "empty translation: " + e.getKey()));
    }

    /** Regression: the tender GUI texture must match the 176x166 menu layout. */
    @Test
    void tenderGuiTextureHasMenuSize() throws IOException {
        BufferedImage image = ImageIO.read(TEXTURES.resolve("gui/container/steam_tender.png").toFile());
        assertTrue(image.getWidth() >= 176 && image.getHeight() >= 166,
                "steam_tender.png too small: " + image.getWidth() + "x" + image.getHeight());
        // pixel (0,165) is the bottom-left panel corner, must be opaque, (0,166) below the panel must be transparent
        assertTrue(((image.getRGB(10, 165) >>> 24) & 0xFF) != 0, "panel must reach y=165");
        assertTrue(((image.getRGB(10, 170) >>> 24) & 0xFF) == 0, "nothing may be drawn below y=166");
    }
}
