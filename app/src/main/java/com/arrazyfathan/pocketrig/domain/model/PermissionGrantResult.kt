package com.arrazyfathan.pocketrig.domain.model

enum class PermissionGrantResult(val isGranted: Boolean) {
    ALREADY_GRANTED(true),
    GRANTED_VIA_ROOT(true),
    GRANTED_VIA_SHELL(true),
    SHIZUKU_DETECTED(false),
    ROOT_UNAVAILABLE(false)
}
