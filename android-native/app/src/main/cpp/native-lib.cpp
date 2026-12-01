#include <jni.h>
#include <mgba/core/core.h>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_breno2840_mgbaplay_NativeBridge_backendStatus(JNIEnv* env, jobject /* thiz */) {
    mCore* core = mCoreCreate(mPLATFORM_GBA);
    if (!core) {
        return env->NewStringUTF("Falha: mGBA não conseguiu criar o núcleo GBA.");
    }

    const bool initialized = core->init && core->init(core);
    if (initialized && core->deinit) {
        core->deinit(core);
    }

    return env->NewStringUTF(
        initialized
            ? "Núcleo mGBA GBA compilado e inicializado via JNI."
            : "Núcleo mGBA encontrado, mas a inicialização falhou."
    );
}
