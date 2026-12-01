package com.breno2840.mgbaplay

/** JNI boundary for the native mGBA core. */
internal object NativeBridge {
    init {
        System.loadLibrary("mgbaplay")
    }

    external fun backendDiagnostics(): String
}
