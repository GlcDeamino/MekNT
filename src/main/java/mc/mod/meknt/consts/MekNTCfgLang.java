package mc.mod.meknt.consts;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.MekNT;
import mekanism.common.config.IConfigTranslation;
import net.minecraft.Util;

public enum MekNTCfgLang implements IConfigTranslation {
    RTG_GEN_FACTOR("common.rtg_gen_factor", "RTG Generate Factor", "Settings for RTG energy output.");

    private final String key;
    private final String title;
    private final String tooltip;
    private final @Nullable String button;

    private MekNTCfgLang(@Nonnull String path, String title, String tooltip) {
        this(path, title, tooltip, false);
    }

    private MekNTCfgLang(@Nonnull String path, String title, String tooltip, boolean isSection) {
        this(path, title, tooltip, IConfigTranslation.getSectionTitle(title, isSection));
    }

    private MekNTCfgLang(@Nonnull String path, @Nullable String title, String tooltip, String button) {
        this.key = Util.makeDescriptionId("cfg", MekNT.res(path));
        this.title = title;
        this.tooltip = tooltip;
        this.button = button;
    }

    public @NotNull String getTranslationKey() {
        return this.key;
    }

    public String title() {
        return this.title;
    }

    public String tooltip() {
        return this.tooltip;
    }

    public @Nullable String button() {
        return this.button;
    }
}
