#include <iostream>
#include <fstream>
#include <string>
#include <filesystem>
#include <vector>
#include <algorithm>

namespace fs = std::filesystem;

// 替换字符串中所有的 old_key 为 new_key
std::string replaceAll(const std::string& str, const std::string& old_key, const std::string& new_key) {
    std::string result = str;
    size_t pos = 0;
    while ((pos = result.find(old_key, pos)) != std::string::npos) {
        result.replace(pos, old_key.length(), new_key);
        pos += new_key.length();
    }
    return result;
}

// 替换文件内容
void replaceInContent(const fs::path& filepath, const std::string& old_key, const std::string& new_key) {
    std::ifstream ifs(filepath, std::ios::binary);
    if (!ifs.is_open()) return;

    std::string content((std::istreambuf_iterator<char>(ifs)), std::istreambuf_iterator<char>());
    ifs.close();

    if (content.find(old_key) == std::string::npos) return;

    std::string new_content = replaceAll(content, old_key, new_key);

    std::ofstream ofs(filepath, std::ios::binary | std::ios::trunc);
    if (ofs.is_open()) {
        ofs.write(new_content.c_str(), new_content.size());
        ofs.close();
        std::cout << "内容替换: " << filepath.string() << std::endl;
    }
}

// 替换路径中的文件名/文件夹名
void replaceInName(fs::path& p, const std::string& old_key, const std::string& new_key) {
    std::string filename = p.filename().string();
    std::string new_filename = replaceAll(filename, old_key, new_key);

    if (new_filename != filename) {
        fs::path new_path = p.parent_path() / new_filename;
        try {
            fs::rename(p, new_path);
            std::cout << "重命名: " << filename << " -> " << new_filename << std::endl;
            p = new_path; // 更新路径引用
        } catch (const std::exception& e) {
            std::cerr << "重命名失败: " << p.string() << " 错误: " << e.what() << std::endl;
        }
    }
}

int main(int argc, char* argv[]) {
    if (argc != 4) {
        std::cerr << "用法: " << argv[0] << " <目录路径> <旧键> <新键>" << std::endl;
        return 1;
    }

    std::string root_dir = argv[1];
    std::string old_key = argv[2];
    std::string new_key = argv[3];

    if (!fs::exists(root_dir) || !fs::is_directory(root_dir)) {
        std::cerr << "错误: '" << root_dir << "' 不是有效的目录" << std::endl;
        return 1;
    }

    std::cout << "目录: " << root_dir << std::endl;
    std::cout << "将 '" << old_key << "' 替换为 '" << new_key << "'" << std::endl;
    std::cout << "----------------------------------------" << std::endl;

    // 1. 收集所有路径（使用 recursive_directory_iterator）
    std::vector<fs::path> all_paths;
    for (const auto& entry : fs::recursive_directory_iterator(root_dir)) {
        all_paths.push_back(entry.path());
    }

    // 2. 先替换所有文件的内容
    for (const auto& p : all_paths) {
        if (fs::is_regular_file(p)) {
            replaceInContent(p, old_key, new_key);
        }
    }

    // 3. 重命名文件和文件夹（按路径长度降序，从深层到浅层处理）
    std::sort(all_paths.begin(), all_paths.end(), [](const fs::path& a, const fs::path& b) {
        return a.string().length() > b.string().length();
    });

    for (auto& p : all_paths) {
        if (fs::exists(p)) {
            replaceInName(p, old_key, new_key);
        }
    }

    std::cout << "----------------------------------------" << std::endl;
    std::cout << "完成！" << std::endl;
    return 0;
}