package com.rnd.service;

import com.rnd.model.Category;
import com.rnd.model.Shortcut;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DesktopEntryBuilderTest {

    // BASE
    @Test
    void startsWithDesktopEntryHeader() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);

        assertTrue(resultado.startsWith("[Desktop Entry]\n"));
        assertTrue(resultado.contains("Type=Application\n"));
    }

    @Test
    void writesNameAsTyped() {
        Shortcut shortcut = new Shortcut(
                "Meu Jogo (v2)!",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);

        assertTrue(resultado.contains("Name=Meu Jogo (v2)!\n"));
    }

    // ICON

    @Test
    void usesImagePathWhenProvided() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                Path.of("/home/user/icone.png"),
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Icon=/home/user/icone.png\n"));
        assertFalse(resultado.contains("application-x-executable"));
    }

    @Test
    void defaultIconWhenImageIsNull() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Icon=application-x-executable\n"));
    }

    // EXEC

    @Test
    void usingLaunchPrefix() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "game-performance prime-run mangohud",
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=game-performance prime-run mangohud \"/home/user/jogo.AppImage\"\n"));
    }

    @Test
    void usingAppArguments() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/app.AppImage"),
                null,
                Category.UTILITY,
                null,
                "--no-sandbox --ozone-platform=wayland"
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=\"/home/user/app.AppImage\" --no-sandbox --ozone-platform=wayland\n"));
    }

    @Test
    void usingPrefixAndAppArgumentsTogether() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "prime-run mangohud",
                "--fullscreen"
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=prime-run mangohud \"/home/user/jogo.AppImage\" --fullscreen\n"));
    }

    @Test
    void execAutoPrependsEnvWhenPrefixStartsWithEnvVar() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "DXVK_HUD=1 mangohud",
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=env DXVK_HUD=1 mangohud \"/home/user/jogo.AppImage\"\n"));
    }

    @Test
    void execDoesNotDuplicateEnvWhenAlreadyProvided() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "env DXVK_HUD=1",
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=env DXVK_HUD=1 \"/home/user/jogo.AppImage\"\n"));
        assertFalse(resultado.contains("env env"));
    }

    @Test
    void execHasOnlyQuotedPathWhenPrefixAndArgsAreNull() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=\"/home/user/jogo.AppImage\"\n"));
    }

    @Test
    void execIgnoresBlankPrefixAndArguments() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "    ",
                "    "
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=\"/home/user/jogo.AppImage\"\n"));
    }

    @Test
    void execStripsSpacesAroundPrefixAndArguments() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "   prime-run mangohud   ",
                "   --fullscreen   "
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Exec=prime-run mangohud \"/home/user/jogo.AppImage\" --fullscreen\n"));
    }

    @Test
    void execKeepsPathWithSpacesInsideQuotes() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/Meus Jogos/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);

        assertTrue(resultado.contains("Exec=\"/home/user/Meus Jogos/jogo.AppImage\"\n"));
    }

    @Test
    void execUsesAbsolutePathWhenRelativeIsGiven() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);

        assertFalse(resultado.contains("Exec=\"jogo.AppImage\""));
        assertTrue(resultado.contains("/jogo.AppImage\"\n"));
    }

    // CATEGORIES

    @Test
    void categoryEndsWithSemicolon() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("Categories=Game;\n"));
    }

    @Test
    void writesNewFreedesktopCategories() {
        Shortcut audioVideo = new Shortcut(
                "Player",
                Path.of("/home/user/player.AppImage"),
                null,
                Category.AUDIO_VIDEO,
                null,
                null
        );
        Shortcut graphics = new Shortcut(
                "Editor",
                Path.of("/home/user/editor.AppImage"),
                null,
                Category.GRAPHICS,
                null,
                null
        );

        assertTrue(DesktopEntryBuilder.build(audioVideo).contains("Categories=AudioVideo;\n"));
        assertTrue(DesktopEntryBuilder.build(graphics).contains("Categories=Graphics;\n"));
    }

    @Test
    void omitsCategoryWhenNull() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                null,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertFalse(resultado.contains("Categories="));
    }

    // PATH

    @Test
    void pathIsTheProgramFolder() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/Meus Jogos/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        // Path= não usa aspas, mesmo com espaços
        assertTrue(resultado.contains("Path=/home/user/Meus Jogos\n"));
    }

    @Test
    void pathIsNeverNullForRelativeProgram() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertFalse(resultado.contains("Path=null"));
    }

    // RLSC METADATA

    @Test
    void alwaysWritesRlscManagedFlag() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                null,
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("X-RLSC-Managed=true\n"));
    }

    @Test
    void writesRlscPrefixAndArgsWhenProvided() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "  DXVK_HUD=1 mangohud  ",
                "  --no-sandbox  "
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertTrue(resultado.contains("X-RLSC-Prefix=DXVK_HUD=1 mangohud\n"));
        assertTrue(resultado.contains("X-RLSC-Args=--no-sandbox\n"));
    }

    @Test
    void omitsRlscPrefixAndArgsWhenNullOrBlank() {
        Shortcut shortcut = new Shortcut(
                "My shortcut",
                Path.of("/home/user/jogo.AppImage"),
                null,
                Category.GAME,
                "   ",
                null
        );

        String resultado = DesktopEntryBuilder.build(shortcut);
        assertFalse(resultado.contains("X-RLSC-Prefix="));
        assertFalse(resultado.contains("X-RLSC-Args="));
    }
}
