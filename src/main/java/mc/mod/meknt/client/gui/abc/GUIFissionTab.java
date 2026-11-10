package mc.mod.meknt.client.gui.abc;

import mc.mod.meknt.client.gui.abc.GUIFissionTab.FissionTab;
import mc.mod.meknt.net.PkgMekNTTBtnPush;
import mc.mod.meknt.net.PkgMekNTTBtnPush.CliMekNTTBtn;
import mc.mod.meknt.tile.abc.FissionCasing;
import mekanism.api.text.ILangEntry;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.tab.GuiTabElementType;
import mekanism.client.gui.element.tab.TabType;
import mekanism.client.render.lib.ColorAtlas.ColorRegistryObject;
import mekanism.common.MekanismLang;
import mekanism.common.network.PacketUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import mekanism.generators.common.GeneratorsLang;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GUIFissionTab extends GuiTabElementType<FissionCasing<?>, FissionTab> {

    public GUIFissionTab(IGuiWrapper gui, FissionCasing<?> tile, FissionTab type) {
        super(gui, tile, type);
    }

    public enum FissionTab implements TabType<FissionCasing<?>> {
        MAIN("radioactive.png", MekanismLang.MAIN_TAB, CliMekNTTBtn.TAB_MAIN, SpecialColors.TAB_MULTIBLOCK_MAIN),
        STAT("stats.png", GeneratorsLang.STATS_TAB, CliMekNTTBtn.TAB_STATS, SpecialColors.TAB_MULTIBLOCK_STATS);

        private final CliMekNTTBtn button;
        private final ColorRegistryObject colorRO;
        private final ILangEntry description;
        private final String path;

        FissionTab(String path, ILangEntry description, CliMekNTTBtn button, ColorRegistryObject colorRO) {
            this.path = path;
            this.description = description;
            this.button = button;
            this.colorRO = colorRO;
        }

        @Override
        public ResourceLocation getResource() {
            return MekanismUtils.getResource(ResourceType.GUI, path);
        }

        @Override
        public void onClick(FissionCasing<?> tile) {
            PacketUtils.sendToServer(new PkgMekNTTBtnPush(button, tile.getBlockPos()));
        }

        @Override
        public Component getDescription() {
            return description.translate();
        }

        @Override
        public ColorRegistryObject getTabColor() {
            return colorRO;
        }
    }
}