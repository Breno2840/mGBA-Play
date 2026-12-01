#include <jni.h>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_breno2840_mgbaplay_NativeBridge_backendStatus(JNIEnv* env, jobject /* thiz */) {
    constexpr char status[] =
        "JNI funcionando. Núcleo mGBA ainda não foi ligado nesta etapa.";
    return env->NewStringUTF(status);
}
