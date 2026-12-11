package aoc2026.day_05

sealed interface MicrowaveOperation {
    data class Input(val value: Int): MicrowaveOperation
    data class Multiply(val multiplicative: Int): MicrowaveOperation
    data class Divide(val divider: Int): MicrowaveOperation
    data class Replace(val old: Int, val new: Int): MicrowaveOperation
    data object Oct: MicrowaveOperation
    data object Backspace: MicrowaveOperation

    fun compute(displayValue: Int): Int =
        when (this) {
            Backspace -> displayValue / 10
            is Divide -> displayValue / divider
            is Input -> (displayValue * 10) + value
            is Multiply -> displayValue * multiplicative
            Oct -> displayValue.toString(8).toInt()
            is Replace -> displayValue.toString().replace(old.digitToChar(), new.digitToChar()).toInt()
        }
}