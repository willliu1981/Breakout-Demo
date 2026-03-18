package idv.kuan.studio.game.breakout.demo.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 統一負責收集顯示字元並建立字型，避免新增文字後漏字。
 */
public final class FontSupport {
    private static final String FONT_PATH = "font/SourceHanSansCN-Regular.otf";

    private FontSupport() {
    }

    /**
     * 建立字型前先整合所有可能顯示的字元。
     */
    public static BitmapFont createFont(int size, Color color, String... texts) {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal(FONT_PATH));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = size;
        parameter.characters = collectCharacters(texts);
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        BitmapFont font = generator.generateFont(parameter);
        font.setColor(color);
        generator.dispose();
        return font;
    }

    /**
     * 將所有字串去重後整理成字型生成需要的字元表。
     */
    public static String collectCharacters(String... texts) {
        Set<Character> characters = new LinkedHashSet<>();
        for (char character : FreeTypeFontGenerator.DEFAULT_CHARS.toCharArray()) {
            characters.add(character);
        }
        if (texts != null) {
            for (String text : texts) {
                if (text == null) {
                    continue;
                }
                for (char character : text.toCharArray()) {
                    characters.add(character);
                }
            }
        }

        StringBuilder builder = new StringBuilder(characters.size());
        for (Character character : characters) {
            builder.append(character.charValue());
        }
        return builder.toString();
    }
}
