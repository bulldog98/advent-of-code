package year2026.day09

enum class ConnectionPossible {
    YES,
    NO,
    MAYBE;
    operator fun plus(other: ConnectionPossible): String = "$this$other"
    override fun toString(): String = when (this) {
        YES -> "Y"
        NO -> "N"
        MAYBE -> "?"
    }
}