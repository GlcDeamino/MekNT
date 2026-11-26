#include "block_essentials.hpp"
#include "compile_info.hpp"
#include <iostream>


int main(int argc, char* argv[]) {
    if (argc < 4) return 1;
    int result = 0;
    result = compile_info::exec(argv[2], argv[3]);
    if (result != 0) {
        std::cerr << "Failed to generatr MekNTCompInfo.java" << std::endl;
        return result;
    }
    result = block_essentials::exec();
    if (result != 0) {
        std::cerr << "Failed to generate block data" << std::endl;
        return result;
    }
    return 0;
}