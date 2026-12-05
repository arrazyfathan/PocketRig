package com.arrazyfathan.pocketrig.domain.model

enum class RigProfile {
    POCKET_SAFE,
    DESK_RIG,
    QA_INSPECTOR
    ;

    fun nextInCycle(): RigProfile = when (this) {
        POCKET_SAFE -> DESK_RIG
        DESK_RIG -> QA_INSPECTOR
        QA_INSPECTOR -> POCKET_SAFE
    }
}
