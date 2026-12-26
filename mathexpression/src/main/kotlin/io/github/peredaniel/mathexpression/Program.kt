package io.github.peredaniel.mathexpression

import kotlin.math.abs
import kotlin.math.truncate

/**
 * The parsed form of an expression: instructions in postfix order (`(1 + 2) * 3` becomes `1 2 + 3 *`), run on a
 * stack of values.
 *
 * Running a flat list in a loop means evaluation never recurses, however long or deeply nested the expression is.
 */
internal class Program(
    private val instructions: List<Instruction>,
) {
    sealed class Instruction {
        /** Pushes a decimal number literal. */
        class Number(
            val value: Double,
        ) : Instruction()

        /** Negates the top value. */
        object Negate : Instruction()

        /** Pops the right operand and combines it into the new top value. */
        class Apply(
            val operation: Operation,
        ) : Instruction()

        /** Pops one value per [TemplatePart.Value], builds the operand text and pushes the transformation's result. */
        class Transform(
            val parts: List<TemplatePart>,
        ) : Instruction() {
            val valueCount: Int = parts.count { it === TemplatePart.Value }
        }
    }

    enum class Operation { ADD, SUBTRACT, MULTIPLY, DIVIDE }

    sealed class TemplatePart {
        class Text(
            val text: String,
        ) : TemplatePart()

        /** The value of a parenthesized part, spliced into the text. */
        object Value : TemplatePart()
    }

    fun evaluate(transformation: (String) -> Double): Double {
        val stack = DoubleStack()
        for (instruction in instructions) {
            when (instruction) {
                is Instruction.Number -> {
                    stack.push(instruction.value)
                }

                Instruction.Negate -> {
                    stack.top = -stack.top
                }

                is Instruction.Apply -> {
                    val right = stack.pop()
                    stack.top =
                        when (instruction.operation) {
                            Operation.ADD -> stack.top + right
                            Operation.SUBTRACT -> stack.top - right
                            Operation.MULTIPLY -> stack.top * right
                            Operation.DIVIDE -> stack.top / right
                        }
                }

                is Instruction.Transform -> {
                    val firstValue = stack.size - instruction.valueCount
                    var valueIndex = firstValue
                    val text = StringBuilder()
                    for (part in instruction.parts) {
                        when (part) {
                            is TemplatePart.Text -> text.append(part.text)
                            TemplatePart.Value -> text.append(spliceable(stack[valueIndex++]))
                        }
                    }
                    stack.size = firstValue
                    stack.push(transformation(text.toString()))
                }
            }
        }
        return if (stack.size > 0) stack.top else 0.0
    }

    private companion object {
        /**
         * Writes a value so that [String.toDouble] reads it back exactly, independently of the default locale:
         * whole numbers without a fractional part (`3`, not `3.0`), anything else as [Double.toString] writes it
         * (`0.1`, `1.0E-20`, `Infinity`).
         */
        fun spliceable(value: Double): String =
            if (abs(value) < 1e15 && truncate(value) == value) {
                value.toLong().toString()
            } else {
                value.toString()
            }
    }
}

/** A growable stack of unboxed doubles. */
private class DoubleStack {
    private var values = DoubleArray(16)
    var size = 0

    var top: Double
        get() = values[size - 1]
        set(value) {
            values[size - 1] = value
        }

    operator fun get(index: Int): Double = values[index]

    fun push(value: Double) {
        if (size == values.size) values = values.copyOf(size * 2)
        values[size++] = value
    }

    fun pop(): Double = values[--size]
}
