#pragma once

#include <string>
#include <vector>
#include <utility>
#include <stdexcept>
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <cstddef>

namespace json {

class value;
class parse_error;

enum node_type {
    null_type = 0,
    bool_type,
    num_type,
    str_type,
    array_type,
    object_type
};

class value {
public:
    typedef std::vector<value>                  array_type;
    typedef std::vector<std::pair<std::string, value> > object_type;

    value() : type_(null_type), bool_(false), num_(0.0), int_(0), is_int_(false) {}
    value(std::nullptr_t) : type_(null_type), bool_(false), num_(0.0), int_(0), is_int_(false) {}
    value(bool b) : type_(bool_type), bool_(b), num_(b ? 1.0 : 0.0), int_(b ? 1 : 0), is_int_(true) {}
    value(int n) : type_(num_type), bool_(false), num_(double(n)), int_(n), is_int_(true) {}
    value(long long n) : type_(num_type), bool_(false), num_(double(n)), int_(n), is_int_(true) {}
    value(double d) : type_(num_type), bool_(false), num_(d), int_(0), is_int_(false) {}
    value(const char* s) : type_(str_type), bool_(false), num_(0.0), int_(0), is_int_(false), str_(s ? s : "") {}
    value(const std::string& s) : type_(str_type), bool_(false), num_(0.0), int_(0), is_int_(false), str_(s) {}

    static value make_array() { value v; v.type_ = node_type::array_type; return v; }
    static value make_object() { value v; v.type_ = node_type::object_type; return v; }

    node_type type() const { return type_; }
    bool is_null()   const { return type_ == node_type::null_type; }
    bool is_bool()   const { return type_ == node_type::bool_type; }
    bool is_number() const { return type_ == node_type::num_type; }
    bool is_string() const { return type_ == node_type::str_type; }
    bool is_array()  const { return type_ == node_type::array_type; }
    bool is_object() const { return type_ == node_type::object_type; }

    bool as_bool() const { return type_ == bool_type ? bool_ : (type_ == num_type ? num_ != 0.0 : false); }
    double as_double() const {
        if (type_ == num_type) return num_;
        if (type_ == bool_type)   return bool_ ? 1.0 : 0.0;
        return 0.0;
    }
    long long as_int() const {
        if (type_ == num_type) return is_int_ ? int_ : (long long)num_;
        if (type_ == bool_type)   return bool_ ? 1 : 0;
        return 0;
    }
    const std::string& as_string() const { return str_; }

    size_t size() const { return type_ == node_type::array_type ? arr_.size() : (type_ == node_type::object_type ? obj_.size() : 0); }
    bool empty() const { return size() == 0; }
    void push_back(const value& v) {
        if (type_ != node_type::array_type) { *this = make_array(); }
        arr_.push_back(v);
    }
    const value& operator[](size_t i) const { return at(i); }
    value& operator[](size_t i) {
        if (type_ != node_type::array_type) *this = make_array();
        if (i >= arr_.size()) arr_.resize(i + 1);
        return arr_[i];
    }
    const value& at(size_t i) const {
        static const value nul;
        if (type_ != node_type::array_type || i >= arr_.size()) return nul;
        return arr_[i];
    }
    const array_type& array_items() const { return arr_; }
    array_type& array_items() { if (type_ != node_type::array_type) *this = make_array(); return arr_; }

    bool has(const std::string& key) const {
        if (type_ != node_type::object_type) return false;
        for (size_t i = 0; i < obj_.size(); ++i)
            if (obj_[i].first == key) return true;
        return false;
    }
    const value& operator[](const std::string& key) const { return at(key); }
    const value& at(const std::string& key) const {
        static const value nul;
        if (type_ != node_type::object_type) return nul;
        for (size_t i = 0; i < obj_.size(); ++i)
            if (obj_[i].first == key) return obj_[i].second;
        return nul;
    }
    value& operator[](const std::string& key) {
        if (type_ != node_type::object_type) *this = make_object();
        for (size_t i = 0; i < obj_.size(); ++i)
            if (obj_[i].first == key) return obj_[i].second;
        obj_.push_back(std::make_pair(key, value()));
        return obj_.back().second;
    }
    void set(const std::string& key, const value& v) { (*this)[key] = v; }
    const object_type& object_items() const { return obj_; }
    object_type& object_items() { if (type_ != node_type::object_type) *this = make_object(); return obj_; }

    std::string dump(int indent = -1) const {
        std::string out;
        dump_typeo(out, indent, 0);
        return out;
    }

    template <typename T> T get() const;

    std::string type_name() const {
        switch (type_) {
        case node_type::null_type:   return "null";
        case node_type::bool_type:   return "bool";
        case node_type::num_type: return "number";
        case node_type::str_type: return "string";
        case node_type::array_type:  return "array";
        case node_type::object_type: return "object";
        }
        return "unknown";
    }

private:
    node_type         type_;
    bool         bool_;
    double       num_;
    long long    int_;
    bool         is_int_;
    std::string  str_;
    array_type    arr_;
    object_type   obj_;

    void dump_typeo(std::string& out, int indent, int depth) const;
    static std::string escape(const std::string& s);
    static void write_number(std::string& out, double d, long long i, bool is_int);

    friend class parser;
    friend value parse(const std::string& text);
    friend value parse(const std::string& text, std::string& error);
};

template <> inline bool               value::get<bool>()               const { return as_bool(); }
template <> inline long long          value::get<long long>()          const { return as_int(); }
template <> inline int                value::get<int>()                const { return (int)as_int(); }
template <> inline double             value::get<double>()             const { return as_double(); }
template <> inline float              value::get<float>()              const { return (float)as_double(); }
template <> inline std::string        value::get<std::string>()        const { return str_; }

class parse_error : public std::runtime_error {
public:
    parse_error(const std::string& msg, int line, int col)
        : std::runtime_error(msg), line_(line), col_(col) {}
    int line() const { return line_; }
    int col()  const { return col_; }
private:
    int line_, col_;
};

class parser {
public:
    explicit parser(const std::string& text) : s_(text), p_(0), line_(1), col_(1) {}

    value parse_document() {
        skip_ws();
        value v = parse_value(0);
        skip_ws();
        if (p_ != s_.size()) fail("多余的内容（文档结束后仍有非空白字符）");
        return v;
    }

    int line() const { return line_; }
    int col()  const { return col_; }
    const std::string& error() const { return err_; }

private:
    static const int kMaxDepth = 512;

    const std::string& s_;
    size_t p_;
    int line_, col_;
    std::string err_;

    bool eof() const { return p_ >= s_.size(); }
    char peek() const { return p_ < s_.size() ? s_[p_] : '\0'; }

    void advance() {
        if (p_ < s_.size()) {
            if (s_[p_] == '\n') { ++line_; col_ = 1; }
            else { ++col_; }
            ++p_;
        }
    }

    void fail(const std::string& msg) {
        if (err_.empty()) {
            char buf[64];
            std::snprintf(buf, sizeof(buf), "第 %d 行第 %d 列: ", line_, col_);
            err_ = std::string(buf) + msg;
        }
        throw parse_error(err_, line_, col_);
    }

    void skip_ws() {
        while (!eof()) {
            char c = peek();
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') advance();
            else break;
        }
    }

    bool consume(char c) {
        if (peek() == c) { advance(); return true; }
        return false;
    }

    value parse_value(int depth) {
        if (depth > kMaxDepth) fail("嵌套层级过深");
        skip_ws();
        if (eof()) fail("内容意外结束，期望一个值");
        char c = peek();
        switch (c) {
        case '{': return parse_object(depth);
        case '[': return parse_array(depth);
        case '"': return parse_string_value();
        case 't': return parse_literal("true",  value(true));
        case 'f': return parse_literal("false", value(false));
        case 'n': return parse_literal("null",  value());
        default:
            if (c == '-' || (c >= '0' && c <= '9')) return parse_number();
            fail(std::string("非法的字符 '") + c + "'，期望一个值");
        }
        return value(); // 不可达
    }

    value parse_literal(const char* lit, const value& v) {
        size_t n = std::strlen(lit);
        for (size_t i = 0; i < n; ++i) {
            if (eof() || peek() != lit[i]) fail(std::string("期望 \"") + lit + "\"");
            advance();
        }
        return v;
    }

    value parse_object(int depth) {
        value v = value::make_object();
        advance(); // '{'
        skip_ws();
        if (consume('}')) return v;
        for (;;) {
            skip_ws();
            if (peek() != '"') fail("对象的键必须是双引号包裹的字符串");
            std::string key = parse_string();
            skip_ws();
            if (!consume(':')) fail("键之后期望 ':'");
            value item = parse_value(depth + 1);
            v.object_items().push_back(std::make_pair(key, item));
            skip_ws();
            if (consume(',')) continue;
            if (consume('}')) break;
            fail("对象中期望 ',' 或 '}'");
        }
        return v;
    }

    value parse_array(int depth) {
        value v = value::make_array();
        advance(); // '['
        skip_ws();
        if (consume(']')) return v;
        for (;;) {
            v.array_items().push_back(parse_value(depth + 1));
            skip_ws();
            if (consume(',')) continue;
            if (consume(']')) break;
            fail("数组中期望 ',' 或 ']'");
        }
        return v;
    }

    value parse_string_value() {
        return value(parse_string());
    }

    // 解析双引号字符串，返回内容（已处理转义）
    std::string parse_string() {
        std::string out;
        advance(); // 开头的 '"'
        for (;;) {
            if (eof()) fail("字符串未闭合（缺少 '\"'）");
            char c = peek();
            if (c == '"') { advance(); return out; }
            if (c == '\\') {
                advance();
                if (eof()) fail("字符串在转义符后意外结束");
                char e = peek();
                switch (e) {
                case '"':  out += '"';  advance(); break;
                case '\\': out += '\\'; advance(); break;
                case '/':  out += '/';  advance(); break;
                case 'b':  out += '\b'; advance(); break;
                case 'f':  out += '\f'; advance(); break;
                case 'n':  out += '\n'; advance(); break;
                case 'r':  out += '\r'; advance(); break;
                case 't':  out += '\t'; advance(); break;
                case 'u': {
                    advance();
                    unsigned cp = parse_hex4();
                    // 代理对处理
                    if (cp >= 0xD800 && cp <= 0xDBFF) {
                        if (!(peek() == '\\' && p_ + 1 < s_.size() && s_[p_ + 1] == 'u'))
                            fail("代理对不完整");
                        advance(); advance(); // 跳过 \u
                        unsigned lo = parse_hex4();
                        if (lo < 0xDC00 || lo > 0xDFFF) fail("代理对无效");
                        cp = 0x10000 + ((cp - 0xD800) << 10) + (lo - 0xDC00);
                    } else if (cp >= 0xDC00 && cp <= 0xDFFF) {
                        fail("孤立的低代理项");
                    }
                    append_utf8(out, cp);
                    break;
                }
                default: fail(std::string("非法转义字符 '") + e + "'");
                }
            } else if ((unsigned char)c < 0x20) {
                fail("字符串中出现未转义的控制字符");
            } else {
                out += c;
                advance();
            }
        }
    }

    unsigned parse_hex4() {
        unsigned v = 0;
        for (int i = 0; i < 4; ++i) {
            if (eof()) fail("\\u 转义缺少 4 位十六进制数字");
            char c = peek();
            unsigned d;
            if (c >= '0' && c <= '9') d = unsigned(c - '0');
            else if (c >= 'a' && c <= 'f') d = unsigned(c - 'a' + 10);
            else if (c >= 'A' && c <= 'F') d = unsigned(c - 'A' + 10);
            else fail("\\u 之后期望 4 位十六进制数字");
            v = (v << 4) | d;
            advance();
        }
        return v;
    }

    static void append_utf8(std::string& out, unsigned cp) {
        if (cp < 0x80) {
            out += char(cp);
        } else if (cp < 0x800) {
            out += char(0xC0 | (cp >> 6));
            out += char(0x80 | (cp & 0x3F));
        } else if (cp < 0x10000) {
            out += char(0xE0 | (cp >> 12));
            out += char(0x80 | ((cp >> 6) & 0x3F));
            out += char(0x80 | (cp & 0x3F));
        } else {
            out += char(0xF0 | (cp >> 18));
            out += char(0x80 | ((cp >> 12) & 0x3F));
            out += char(0x80 | ((cp >> 6) & 0x3F));
            out += char(0x80 | (cp & 0x3F));
        }
    }

    value parse_number() {
        size_t start = p_;
        bool neg = consume('-');
        // 整数部分
        if (eof()) fail("数字不完整");
        if (peek() == '0') {
            advance();
            if (!eof() && peek() >= '0' && peek() <= '9') fail("数字不能有多余的前导 0");
        } else if (peek() >= '1' && peek() <= '9') {
            while (!eof() && peek() >= '0' && peek() <= '9') advance();
        } else {
            fail("负号之后期望数字");
        }
        bool is_int = true;
        // 小数部分
        if (!eof() && peek() == '.') {
            is_int = false;
            advance();
            if (eof() || !(peek() >= '0' && peek() <= '9')) fail("小数点之后期望数字");
            while (!eof() && peek() >= '0' && peek() <= '9') advance();
        }
        // 指数部分
        if (!eof() && (peek() == 'e' || peek() == 'E')) {
            is_int = false;
            advance();
            if (!eof() && (peek() == '+' || peek() == '-')) advance();
            if (eof() || !(peek() >= '0' && peek() <= '9')) fail("指数部分期望数字");
            while (!eof() && peek() >= '0' && peek() <= '9') advance();
        }

        std::string tok = s_.substr(start, p_ - start);
        value v;
        v.type_ = num_type;
        v.num_  = std::strtod(tok.c_str(), nullptr);
        if (is_int) {
            // 尝试保留精确整数
            char* endp = nullptr;
            long long iv = std::strtoll(tok.c_str(), &endp, 10);
            if (endp && *endp == '\0') {
                v.int_ = iv; v.is_int_ = true;
            } else {
                v.is_int_ = false; // 溢出，退回 double
            }
        } else {
            v.is_int_ = false;
        }
        (void)neg;
        return v;
    }
};

inline std::string value::escape(const std::string& s) {
    std::string out;
    out.reserve(s.size() + 2);
    for (size_t i = 0; i < s.size(); ++i) {
        unsigned char c = (unsigned char)s[i];
        switch (c) {
        case '"':  out += "\\\""; break;
        case '\\': out += "\\\\"; break;
        case '\b': out += "\\b";  break;
        case '\f': out += "\\f";  break;
        case '\n': out += "\\n";  break;
        case '\r': out += "\\r";  break;
        case '\t': out += "\\t";  break;
        default:
            if (c < 0x20) {
                char buf[8];
                std::snprintf(buf, sizeof(buf), "\\u%04x", c);
                out += buf;
            } else {
                out += char(c);
            }
        }
    }
    return out;
}

inline void value::write_number(std::string& out, double d, long long i, bool is_int) {
    if (is_int) {
        char buf[32];
        std::snprintf(buf, sizeof(buf), "%lld", i);
        out += buf;
        return;
    }
    if (std::isnan(d) || std::isinf(d)) { out += "null"; return; } // 非 JSON 数字
    // 整数值的 double 输出为整数形式，避免 1 -> 1.000000
    char buf[64];
    if (d == (double)(long long)d && std::fabs(d) < 1e15) {
        std::snprintf(buf, sizeof(buf), "%lld", (long long)d);
    } else {
        std::snprintf(buf, sizeof(buf), "%.17g", d);
    }
    out += buf;
}

inline void value::dump_typeo(std::string& out, int indent, int depth) const {
    std::string pad, pad_in;
    if (indent >= 0) {
        pad.assign(size_t(indent * depth), ' ');
        pad_in.assign(size_t(indent * (depth + 1)), ' ');
    }
    const bool pretty = indent >= 0;

    switch (type_) {
    case node_type::null_type:   out += "null"; break;
    case node_type::bool_type:   out += bool_ ? "true" : "false"; break;
    case node_type::num_type: write_number(out, num_, int_, is_int_); break;
    case node_type::str_type: out += '"'; out += escape(str_); out += '"'; break;
    case node_type::array_type: {
        if (arr_.empty()) { out += "[]"; break; }
        out += '[';
        for (size_t i = 0; i < arr_.size(); ++i) {
            if (i) out += ',';
            if (pretty) { out += '\n'; out += pad_in; }
            arr_[i].dump_typeo(out, indent, depth + 1);
        }
        if (pretty) { out += '\n'; out += pad; }
        out += ']';
        break;
    }
    case node_type::object_type: {
        if (obj_.empty()) { out += "{}"; break; }
        out += '{';
        for (size_t i = 0; i < obj_.size(); ++i) {
            if (i) out += ',';
            if (pretty) { out += '\n'; out += pad_in; }
            out += '"'; out += escape(obj_[i].first); out += '"';
            out += pretty ? ": " : ":";
            obj_[i].second.dump_typeo(out, indent, depth + 1);
        }
        if (pretty) { out += '\n'; out += pad; }
        out += '}';
        break;
    }
    }
}

inline value parse(const std::string& text) {
    parser p(text);
    return p.parse_document();
}

inline value parse(const std::string& text, std::string& error) {
    parser p(text);
    try {
        value v = p.parse_document();
        error.clear();
        return v;
    } catch (const parse_error& e) {
        error = e.what();
        return value();
    }
}

} // namespace json
