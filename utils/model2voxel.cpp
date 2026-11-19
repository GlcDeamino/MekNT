#include <exception>
#include <filesystem>
#include <fstream>
#include <iostream>
#include <ostream>
#include <string>
#include <vector>

#include "json.hpp"


int main(int argc, char* argv[]) {
    if (argc != 3) {
        std::println(std::cerr, "Usage: {} [in.json] [out.java]", argv[0]);
        return 1;
    }

    using path = std::filesystem::path;

    const path in = argv[1];
    const path out = argv[2];

    std::string json = "";

    try {
        std::ifstream ifs(in);
        if (!ifs.is_open()) {
            std::println(std::cerr, "Cannot open \"{}\".", in.string());
            return 1;
        }
        std::string line;
        while (std::getline(ifs, line)) {
            json += line;
        }
    } catch (std::exception e) {
        std::println(std::cerr, "Error reading \"{}\": {}.", in.string(), e.what());
        return 1;
    }

    std::string parse_error = "";

    const json::value model = json::parse(json, parse_error);

    if (!parse_error.empty()) {
        std::println(std::cerr, "\033[91mError parsing model \"{}\": {}.\033[0m", in.string(), parse_error);
        return 1;
    }

    if (model.empty()) {
        std::println(std::cerr, "\033[91mModel \"{}\" is empty.\033[0m", in.string());
        return 1;
    }

    if (!model.has("elements")) {
        std::println(std::cerr, "\033[91mModel \"{}\" has no elements node.\033[0m", in.string());
        return 1;
    }

    const json::value& elements = model["elements"];

    if (elements.type() != json::node_type::array_type) {
        std::println(std::cerr, "\033[91mModel \"{}\" node \"elements\" type mismatch.\033[0m", in.string());
        return 1;
    }

    std::vector<std::array<double, 6>> boxs;

    for (const auto& block : elements.array_items()) {
        if (!block.has("from")) {
            std::println(std::cerr, "\033[93mInvalid block node, skipping. (node \"from\" not found)\033[0m");
            continue;
        }
        if (!block.has("to")) {
            std::println(std::cerr, "\033[93mInvalid block node, skipping. (node \"to\" not found)\033[0m");
            continue;
        }
        const json::value& from = block["from"];
        const json::value& to = block["to"];

        if (from.type() != json::node_type::array_type) {
            std::println(std::cerr, "\033[93mInvalid block node, skipping. (node \"from\" type mismatch)\033[0m");
            continue;
        }

        if (to.type() != json::node_type::array_type) {
            std::println(std::cerr, "\033[93mInvalid block node, skipping. (node \"to\" type mismatch)\033[0m");
            continue;
        }

        std::array<double, 6> arr;

        size_t idx = 0;

        for (const auto& node : from.array_items()) {
            if (node.type() != json::node_type::num_type) {
                std::println(std::cerr, "\033[93mInvalid block node, skipping. (coordinate type mismatch in \"from\" array)\033[0m");
                goto next_loop;
            }
            arr[idx++] = node.as_double();
        }

        for (const auto& node : to.array_items()) {
            if (node.type() != json::node_type::num_type) {
                std::println(std::cerr, "\033[93mInvalid block node, skipping. (coordinate type mismatch in \"to\" array)\033[0m");
                goto next_loop;
            }
            arr[idx++] = node.as_double();
        }

        boxs.emplace_back(arr);

        next_loop:
            continue;
    }

    try {
        std::ofstream ofs(out);
        if (!ofs.is_open()) {
            std::println(std::cerr, "Cannot open \"{}\".", out.string());
            return 1;
        }
        for (auto i : boxs) {
            std::println(ofs, "box({}, {}, {}, {}, {}, {}),", i[0], i[1], i[2], i[3], i[4], i[5]);
        }
    } catch (std::exception e) {
        std::println(std::cerr, "Error writing \"{}\": {}.", out.string(), e.what());
        return 1;
    }

    return 0;
}