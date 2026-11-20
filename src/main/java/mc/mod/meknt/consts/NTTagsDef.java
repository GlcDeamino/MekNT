package mc.mod.meknt.consts;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class NTTagsDef {

    private NTTagsDef() {}

    public static class Blocks {

        private Blocks() {}

        public static final TagKey<Block> THORIUM_ORES = commonTag("ores/th");
        public static final TagKey<Block> THORIUM_STORAGE_BLOCKS = commonTag("storage_blocks/th");
        public static final TagKey<Block> RAW_THORIUM_STORAGE_BLOCKS = commonTag("storage_blocks/raw_th");

        @SuppressWarnings("null")
        private static TagKey<Block> commonTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }

    public static class Items {

        private Items() {}

        public static final TagKey<Item> THORIUM_ORES = commonTag("ores/th");
        public static final TagKey<Item> SILVER_ORES = commonTag("ores/ag");

        @SuppressWarnings("null")
        private static TagKey<Item> commonTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }
}
