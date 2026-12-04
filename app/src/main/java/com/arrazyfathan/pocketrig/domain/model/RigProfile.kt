package com.arrazyfathan.pocketrig.domain.model

enum class RigProfile(
    val title: String,
    val shortLabel: String,
    val badgeText: String,
) {
    POCKET_SAFE(
        title = "Pocket Safe",
        shortLabel = "Pocket",
        badgeText = "DAILY DRIVER • BANKING READY",
    ),
    DESK_RIG(
        title = "Desk Rig",
        shortLabel = "Desk",
        badgeText = "WORKSTATION • ADB & STAY AWAKE",
    ),
    QA_INSPECTOR(
        title = "QA Inspector",
        shortLabel = "QA",
        badgeText = "UI, TOUCH & SLOW-MO QA",
    ),
    ;

    fun nextInCycle(): RigProfile =
        when (this) {
            POCKET_SAFE -> DESK_RIG
            DESK_RIG -> QA_INSPECTOR
            QA_INSPECTOR -> POCKET_SAFE
        }
}
