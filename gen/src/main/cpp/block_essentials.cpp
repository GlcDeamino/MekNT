#include <algorithm>
#include <array>
#include <format>
#include <iostream>
#include <fstream>
#include <filesystem>
#include <string>
#include <string_view>
#include "block_essentials.hpp"


constexpr std::string_view LOOT_TABLE = R"({{
    "type": "minecraft:block",
    "pools": [
        {{
            "bonus_rolls": 0.0,
            "conditions": [
                {{
                    "condition": "minecraft:survives_explosion"
                }}
            ],
            "entries": [
                {{
                    "type": "minecraft:item",
                    "name": "meknt:{0}"
                }}
            ],
            "name": "main",
            "rolls": 1.0
        }}
    ],
    "random_sequence": "meknt:blocks/{0}"
}})";

constexpr std::string_view BLOCK_MODEL = R"({{
    "parent": "minecraft:block/cube_all",
    "textures": {{
        "all": "meknt:block/{0}"
    }}
}})";

constexpr std::string_view ITEM_MODEL = R"({{
    "parent": "meknt:block/{0}",
    "display": {{
        "thirdperson": {{
            "rotation": [
                10,
                -45,
                170
            ],
            "translation": [
                0,
                1.5,
                -2.75
            ],
            "scale": [
                0.375,
                0.375,
                0.375
            ]
        }}
    }}
}})";

constexpr auto BLACKLIST = std::to_array<std::string_view>({
    ""
});

namespace fs = std::filesystem;


inline void gen(const fs::path& src, const fs::path& tgt, std::string_view fmt) {
    for (auto f : fs::directory_iterator(src)) {
        std::string block = f.path().filename().replace_extension();
        fs::path dest = tgt / (block + ".json");
        if (fs::exists(dest)) continue;
        if (std::find(BLACKLIST.begin(), BLACKLIST.end(), block) != BLACKLIST.end()) continue;
        std::ofstream out(dest);
        out << std::vformat(fmt, std::make_format_args(block));
        std::cout << std::format("Generated: \"{}\"\n", dest.string());
    }
}


int block_essentials::exec() {
    const fs::path src = fs::path("src/main/resources/assets/meknt/blockstates");

    if (!fs::exists(src)) {
        std::cerr << "src dir not exists: \"" << src << "\"\n";
        return 1;
    }

    const fs::path loot_table = fs::path("src/main/resources/data/meknt/loot_table/blocks");
    const fs::path block_model = fs::path("src/main/resources/assets/meknt/models/block");
    const fs::path item_model = fs::path("src/main/resources/assets/meknt/models/item");
    
    gen(src, loot_table, LOOT_TABLE);
    gen(src, block_model, BLOCK_MODEL);
    gen(src, item_model, ITEM_MODEL);

    return 0;
}