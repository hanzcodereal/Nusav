#include <jni.h>
#include <string>
#include <sstream>
#include <algorithm>
#include <cctype>
#include <android/log.h>

#define LOG_TAG "DevToolsNative"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

namespace {

std::string toLower(const std::string& input) {
    std::string out = input;
    std::transform(out.begin(), out.end(), out.begin(),
                   [](unsigned char c) { return static_cast<char>(std::tolower(c)); });
    return out;
}

bool containsIgnoreCase(const std::string& haystack, const std::string& needle) {
    return toLower(haystack).find(toLower(needle)) != std::string::npos;
}

}

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_hanzdev_nusav_NativeBridge_getNativeEngineInfo(JNIEnv* env, jobject ) {
    std::ostringstream ss;
    ss << "DevTools Native C++17 Engine";
#if defined(__aarch64__)
    ss << " | ABI: arm64-v8a";
#elif defined(__arm__)
    ss << " | ABI: armeabi-v7a";
#elif defined(__x86_64__)
    ss << " | ABI: x86_64";
#elif defined(__i386__)
    ss << " | ABI: x86";
#endif
    ss << " | Clang " << __clang_major__ << "." << __clang_minor__;
    LOGI("Native engine info queried: %s", ss.str().c_str());
    return env->NewStringUTF(ss.str().c_str());
}

JNIEXPORT jstring JNICALL
Java_com_hanzdev_nusav_NativeBridge_detectOAuthStateNative(JNIEnv* env, jobject , jstring jUrl) {
    if (jUrl == nullptr) {
        return env->NewStringUTF("NONE");
    }
    const char* rawUrl = env->GetStringUTFChars(jUrl, nullptr);
    std::string url = rawUrl ? rawUrl : "";
    env->ReleaseStringUTFChars(jUrl, rawUrl);

    if (url.empty()) {
        return env->NewStringUTF("NONE");
    }

    std::string lower = toLower(url);

    if ((lower.find("accounts.google.com") != std::string::npos ||
         lower.find("oauth") != std::string::npos) &&
        (lower.find("error=") != std::string::npos ||
         lower.find("access_denied") != std::string::npos ||
         lower.find("disallowed_useragent") != std::string::npos)) {
        return env->NewStringUTF("ERROR");
    }

    if ((lower.find("code=") != std::string::npos ||
         lower.find("access_token=") != std::string::npos ||
         lower.find("id_token=") != std::string::npos) &&
        (lower.find("state=") != std::string::npos ||
         lower.find("scope=") != std::string::npos ||
         lower.find("authuser=") != std::string::npos ||
         lower.find("callback") != std::string::npos)) {
        return env->NewStringUTF("AUTHORIZED");
    }

    if (lower.find("accounts.google.com") != std::string::npos ||
        lower.find("accounts.youtube.com/accounts") != std::string::npos ||
        lower.find("/o/oauth2/") != std::string::npos ||
        lower.find("oauth2/v2/auth") != std::string::npos) {
        return env->NewStringUTF("IN_PROGRESS");
    }

    return env->NewStringUTF("NONE");
}

JNIEXPORT jstring JNICALL
Java_com_hanzdev_nusav_NativeBridge_escapeJsStringNative(JNIEnv* env, jobject , jstring jInput) {
    if (jInput == nullptr) {
        return env->NewStringUTF("");
    }
    const char* raw = env->GetStringUTFChars(jInput, nullptr);
    std::string input = raw ? raw : "";
    env->ReleaseStringUTFChars(jInput, raw);

    std::string escaped;
    escaped.reserve(input.size() + 8);
    for (char c : input) {
        switch (c) {
            case '\\': escaped += "\\\\"; break;
            case '\'': escaped += "\\'"; break;
            case '"':  escaped += "\\\""; break;
            case '\n': escaped += "\\n"; break;
            case '\r': escaped += "\\r"; break;
            default:   escaped += c; break;
        }
    }
    return env->NewStringUTF(escaped.c_str());
}

}
