package com.Zawsuvo2.Lantol.domain.model

enum class MissionKind {
    SORT_CRATES,
    REACH_COMBO,
    FILL_CARDS,
    NO_STRIKE_DAY,
    SORT_FLOWERS,
    EARN_TAKINGS
}

data class Mission(
    val kind: MissionKind,
    val target: Int,
    val progress: Int = 0,
    val claimed: Boolean = false
) {
    val complete: Boolean get() = progress >= target
}
