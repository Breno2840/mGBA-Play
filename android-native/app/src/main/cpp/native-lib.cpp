#include <jni.h>
#include <android/log.h>
#include <mgba/core/core.h>
#include <sstream>

#define LOG_TAG "mGBA-Play"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C"
JNIEXPORT jstring JNICALL
Java_com_breno2840_mgbaplay_NativeBridge_backendDiagnostics(JNIEnv* env, jobject) {
    std::ostringstream report;
    report << "mGBA-Play — diagnóstico nativo\n";
    report << "ABI: arm64-v8a\n";
    report << "Etapa 1/4: JNI carregado com sucesso.\n";
    LOGI("Diagnóstico iniciado");

    report << "Etapa 2/4: chamando mCoreCreate(mPLATFORM_GBA)...\n";
    LOGI("Chamando mCoreCreate para GBA");
    mCore* core = mCoreCreate(mPLATFORM_GBA);
    if (!core) {
        report << "FALHA: mCoreCreate retornou NULL.\n";
        report << "O núcleo GBA não foi criado. Verifique M_CORE_GBA e os símbolos vinculados.";
        LOGE("mCoreCreate retornou NULL");
        return env->NewStringUTF(report.str().c_str());
    }

    report << "OK: mCoreCreate retornou um núcleo.\n";
    report << "Ponteiro do núcleo: " << static_cast<const void*>(core) << "\n";
    LOGI("mCoreCreate OK: core=%p", static_cast<void*>(core));

    if (!core->init) {
        report << "FALHA: ponteiro core->init é NULL.\n";
        LOGE("core->init e NULL");
        return env->NewStringUTF(report.str().c_str());
    }

    report << "Etapa 3/4: executando core->init(core)...\n";
    LOGI("Executando core->init");
    const bool initialized = core->init(core);
    report << "Resultado de core->init: " << (initialized ? "TRUE" : "FALSE") << "\n";
    LOGI("core->init retornou %s", initialized ? "TRUE" : "FALSE");

    if (initialized) {
        report << "Etapa 4/4: encerrando núcleo para teste...\n";
        if (core->deinit) {
            core->deinit(core);
            report << "OK: core->deinit executado.\n";
            LOGI("core->deinit executado");
        } else {
            report << "AVISO: core->deinit é NULL.\n";
            LOGE("core->deinit e NULL");
        }
        report << "\nRESULTADO: inicialização concluída.";
    } else {
        report << "Etapa 4/4: inicialização recusada pelo próprio núcleo.\n";
        report << "O mGBA não forneceu uma causa detalhada por meio do retorno bool.";
        LOGE("Falha retornada por core->init");
        if (core->deinit) {
            core->deinit(core);
            report << "\nLimpeza: core->deinit executado após falha.";
        }
    }

    return env->NewStringUTF(report.str().c_str());
}
