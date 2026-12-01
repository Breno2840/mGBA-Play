package com.breno2840.mgbaplay

/** Small JNI boundary; Android framework types stay outside the native core. */
internal object NativeBridge {
    init {
        System.loadLibrary("mgbaplay")
    }

    external fun backendStatus(): String
}
