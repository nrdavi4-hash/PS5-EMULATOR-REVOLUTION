#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_revolution_ps4_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    std::string syscall = "Syscall 11: sys_write initialized.";
    return env->NewStringUTF(syscall.c_str());
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_revolution_ps4_emulator_EmulatorCore_loadGame(
        JNIEnv *env,
        jobject thiz,
        jstring file_path) {
    // Lógica para carregar o arquivo .pkg será implementada aqui
    return JNI_TRUE;
}
