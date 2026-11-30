package mc.mod.meknt.consts;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class MekNTTag {

    private MekNTTag() {}

    public static class Blocks {

        private Blocks() {}

        public static final TagKey<Block> THORIUM_ORES = commonTag("ores/thorium");
        public static final TagKey<Block> THORIUM_STORAGE_BLOCKS = commonTag("storage_blocks/thorium");
        public static final TagKey<Block> RAW_THORIUM_STORAGE_BLOCKS = commonTag("storage_blocks/raw_thorium");

        @SuppressWarnings("null")
        private static TagKey<Block> commonTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }

    public static class Items {

        private Items() {}

        public static final TagKey<Item> THORIUM_ORES = commonTag("ores/thorium");
        public static final TagKey<Item> SILVER_ORES = commonTag("ores/silver");

        @SuppressWarnings("null")
        private static TagKey<Item> commonTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }
}
