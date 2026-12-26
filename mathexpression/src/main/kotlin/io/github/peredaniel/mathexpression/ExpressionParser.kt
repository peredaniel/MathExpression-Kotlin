package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import io.github.peredaniel.mathexpression.Program.Instruction
import io.github.peredaniel.mathexpression.Program.Operation
import io.github.peredaniel.mathexpression.Program.TemplatePart

/**
 * Compiles a string into a [Program] in a single left-to-right pass, validating it along the way.
 *
 * Grammar, after whitespace is removed:
 *
 * ```
 * expression := term (("+" | "-") term)*
 * term       := factor (("*" | "/") factor)*
 * factor     := ("+" | "-")* operand
 * operand    := (word | "(" expression ")")+
 * ```
 *
 * A `word` is a run of characters other than operators and brackets. A word that is a decimal literal (`12`, `0.5`,
 * `1e-5`) is a number; any other operand goes to the transformation.
 *
 * Instead of recursing into parenthesized parts, the parser keeps one [Frame] per open bracket, so the depth of
 * nesting is not limited by the call stack.
 *
 * The input is read as Unicode code points, and errors are reported as ranges of UTF-16 indices into it, the way
 * Kotlin strings are indexed.
 */
internal class ExpressionParser private constructor(
    input: String,
) {
    /** The code points of the input, without whitespace. */
    private val characters: IntArray

    /** Where each of [characters] starts in the input. */
    private val positions: IntArray

    private var index = 0
    private val instructions = ArrayList<Instruction>()
    private val frames = ArrayList<Frame>().apply { add(Frame()) }

    init {
        val characters = ArrayList<Int>(input.length)
        val positions = ArrayList<Int>(input.length)
        var position = 0
        while (position < input.length) {
            val character = input.codePointAt(position)
            if (!isWhitespace(character)) {
                characters.add(character)
                positions.add(position)
            }
            position += Character.charCount(character)
        }
        this.characters = characters.toIntArray()
        this.positions = positions.toIntArray()
    }

    companion object {
        fun parse(input: String): Program {
            val parser = ExpressionParser(input)
            if (parser.characters.isEmpty()) {
                throw InvalidExpressionException(Reason.EmptyExpression, input.indices)
            }
            parser.validateBrackets()
            parser.compile()
            return Program(parser.instructions)
        }

        private const val NONE = -1
    }

    /** The state of the expression between one pair of brackets, or of the whole expression. */
    private class Frame {
        /** The sum or subtraction whose left side has been emitted, waiting for its right side. */
        var pendingAdditive: Operation? = null

        /** The product or division whose left side has been emitted, waiting for its right side. */
        var pendingMultiplicative: Operation? = null

        /** Whether the operand being read has an odd number of `-` signs in front of it. */
        var isNegated = false

        /** The parts of the operand being read. Values of parenthesized parts are already on the stack. */
        var parts = ArrayList<TemplatePart>()

        /** The last character of the operand being read, `)` if it ends with a parenthesized part, or [NONE]. */
        var lastCharacter = NONE
    }

    private val frame: Frame get() = frames[frames.size - 1]

    private val current: Int get() = if (index < characters.size) characters[index] else NONE

    // Validation

    /** Checks that every bracket has a partner before parsing, so the parser can rely on it. */
    private fun validateBrackets() {
        val unmatchedOpenings = ArrayList<Int>()
        var firstUnmatchedClosing = NONE
        for ((offset, character) in characters.withIndex()) {
            if (character == '('.code) {
                unmatchedOpenings.add(offset)
            } else if (character == ')'.code) {
                if (unmatchedOpenings.isEmpty()) {
                    if (firstUnmatchedClosing == NONE) firstUnmatchedClosing = offset
                } else {
                    unmatchedOpenings.removeAt(unmatchedOpenings.size - 1)
                }
            }
        }

        if (firstUnmatchedClosing != NONE) {
            val reason =
                if (unmatchedOpenings.isEmpty()) Reason.UnevenOpeningClosingBracketNumber else Reason.MisplacedBrackets
            throw error(reason, firstUnmatchedClosing)
        }
        if (unmatchedOpenings.isNotEmpty()) {
            throw error(Reason.UnevenOpeningClosingBracketNumber, unmatchedOpenings[0])
        }
    }

    /** An error spanning the characters from offset [first] through offset [last], as a range of the input. */
    private fun error(
        reason: Reason,
        first: Int,
        last: Int = first,
    ): InvalidExpressionException = InvalidExpressionException(reason, positions[first] until endOf(last))

    /** Where the character at [offset] ends in the input. */
    private fun endOf(offset: Int): Int = positions[offset] + Character.charCount(characters[offset])

    // Parsing

    private fun compile() {
        startFactor(previousOperator = NONE)
        while (index < characters.size) {
            when (val next = current) {
                '('.code -> {
                    validateNoImplicitMultiplication(next)
                    index++
                    frames.add(Frame())
                    startFactor(previousOperator = NONE)
                }

                ')'.code -> {
                    index++
                    closeFrame()
                    frame.parts.add(TemplatePart.Value)
                    frame.lastCharacter = ')'.code
                }

                '+'.code, '-'.code -> {
                    index++
                    finishFactor()
                    emitPendingAdditive()
                    frame.pendingAdditive = if (next == '+'.code) Operation.ADD else Operation.SUBTRACT
                    startFactor(previousOperator = next)
                }

                '*'.code, '/'.code -> {
                    index++
                    finishFactor()
                    frame.pendingMultiplicative = if (next == '*'.code) Operation.MULTIPLY else Operation.DIVIDE
                    startFactor(previousOperator = next)
                }

                else -> {
                    validateNoImplicitMultiplication(next)
                    val word = scanWord()
                    frame.parts.add(TemplatePart.Text(word))
                    frame.lastCharacter = word.codePointBefore(word.length)
                }
            }
        }
        closeFrame() // `validateBrackets()` guarantees that only the outermost frame is left.
    }

    /**
     * Reads the signs in front of an operand and checks that an operand follows. [previousOperator] is the
     * operator just consumed, or [NONE] at the start of an expression or a parenthesized part.
     */
    private fun startFactor(previousOperator: Int) {
        var lastOperator = previousOperator
        var lastOperatorOffset = if (previousOperator == NONE) NONE else index - 1
        var isNegated = false
        while (current == '+'.code || current == '-'.code) {
            if (current == '-'.code) isNegated = !isNegated
            lastOperator = current
            lastOperatorOffset = index
            index++
        }

        val next = current
        if (next == NONE || next == ')'.code) {
            if (lastOperator != NONE) {
                throw error(Reason.EndsWithOperator(lastOperator.asString()), lastOperatorOffset)
            }
            // Only an empty pair of parentheses gets here: the opening bracket was just consumed.
            throw error(Reason.EmptyExpression, index - 1, index)
        }
        if (next == '*'.code || next == '/'.code) {
            if (lastOperator != NONE) {
                val operators = lastOperator.asString() + next.asString()
                throw error(Reason.InvalidConsecutiveOperators(operators), lastOperatorOffset, index)
            }
            throw error(Reason.StartsWithNonSumOrSubtractionOperator(next.asString()), index)
        }

        frame.isNegated = isNegated
        frame.parts = ArrayList()
        frame.lastCharacter = NONE
    }

    /** Emits the operand just read, its sign and the product or division waiting for it. */
    private fun finishFactor() {
        val frame = frame
        val parts = frame.parts
        val single = parts.singleOrNull()
        // A lone parenthesized part needs nothing: its value is already on the stack.
        if (single !== TemplatePart.Value) {
            val instruction =
                if (single is TemplatePart.Text && isDecimalLiteral(single.text)) {
                    Instruction.Number(single.text.toDouble())
                } else {
                    Instruction.Transform(parts)
                }
            instructions.add(instruction)
        }

        if (frame.isNegated) {
            instructions.add(Instruction.Negate)
        }
        frame.pendingMultiplicative?.let {
            instructions.add(Instruction.Apply(it))
            frame.pendingMultiplicative = null
        }
    }

    private fun emitPendingAdditive() {
        frame.pendingAdditive?.let {
            instructions.add(Instruction.Apply(it))
            frame.pendingAdditive = null
        }
    }

    /** Emits what is left of the innermost frame and leaves its value on the stack. */
    private fun closeFrame() {
        finishFactor()
        emitPendingAdditive()
        if (frames.size > 1) {
            frames.removeAt(frames.size - 1)
        }
    }

    /**
     * Rejects `2(`, `.(`, `)(` and `)2`, where a bracket would otherwise multiply implicitly. Other text is allowed
     * next to a bracket, because a transformation may give it a meaning, as in `2^(1 + 2)`.
     */
    private fun validateNoImplicitMultiplication(next: Int) {
        val previous = frame.lastCharacter
        if (previous == NONE) return
        val touches =
            if (next == '('.code) {
                previous == ')'.code || isNumberCharacter(previous)
            } else {
                previous == ')'.code && isNumberCharacter(next)
            }
        if (touches) {
            throw error(Reason.MissingOperator(previous.asString() + next.asString()), index - 1, index)
        }
    }

    /**
     * Reads characters up to the next operator or bracket. A sign right after the exponent marker of a number, as
     * in `1e-5`, is part of the number rather than an operator.
     *
     * Whitespace inside a word is dropped, so `unit price` reads as `unitprice`, but two numbers separated only by
     * whitespace, as in `1 2`, are rejected: they are almost always a missing operator, not `12`.
     */
    private fun scanWord(): String {
        val start = index
        val word = StringBuilder()
        while (index < characters.size) {
            val next = characters[index]
            if (next == '('.code || next == ')'.code || next == '*'.code || next == '/'.code) break
            if (next == '+'.code || next == '-'.code) {
                val followedByDigit = index + 1 < characters.size && isAsciiDigit(characters[index + 1])
                if (!followedByDigit || !isMantissaWithExponentMarker(start, index)) break
            }
            if (index > start &&
                isNumberCharacter(characters[index - 1]) &&
                isNumberCharacter(next) &&
                endOf(index - 1) != positions[index]
            ) {
                val pair = characters[index - 1].asString() + next.asString()
                throw error(Reason.MissingOperator(pair), index - 1, index)
            }
            word.appendCodePoint(next)
            index++
        }
        return word.toString()
    }

    // Character classes

    /** Whether the characters from [start] until [end] are a mantissa followed by an exponent marker, as in `2.5e`. */
    private fun isMantissaWithExponentMarker(
        start: Int,
        end: Int,
    ): Boolean {
        if (end <= start) return false
        val last = characters[end - 1]
        if (last != 'e'.code && last != 'E'.code) return false
        return isMantissa(characters, start, end - 1)
    }
}

/**
 * Whitespace as Unicode defines it (the White_Space property): space separators, line and paragraph separators,
 * the ASCII controls from tab to carriage return, and next line (U+0085).
 */
private fun isWhitespace(character: Int): Boolean =
    Character.isSpaceChar(character) || character in 0x09..0x0D || character == 0x85

/**
 * Whether the character is part of a number: a digit, any other numeric character such as `½`, or a decimal point.
 * Such a character can't touch a bracket, or another number across whitespace, without an operator in between.
 */
private fun isNumberCharacter(character: Int): Boolean =
    character == '.'.code ||
        when (Character.getType(character).toByte()) {
            Character.DECIMAL_DIGIT_NUMBER, Character.LETTER_NUMBER, Character.OTHER_NUMBER -> true
            else -> false
        }

private fun isAsciiDigit(character: Int): Boolean = character in '0'.code..'9'.code

/** `12`, `0.5`, `.5`, `5.`, optionally followed by an exponent: `1e5`, `2.5E-3`. */
private fun isDecimalLiteral(word: String): Boolean {
    val characters = word.codePoints().toArray()
    val marker = characters.indexOfFirst { it == 'e'.code || it == 'E'.code }
    if (marker == -1) return isMantissa(characters, 0, characters.size)

    var exponentStart = marker + 1
    if (exponentStart < characters.size &&
        (characters[exponentStart] == '+'.code || characters[exponentStart] == '-'.code)
    ) {
        exponentStart++
    }
    return isMantissa(characters, 0, marker) &&
        exponentStart < characters.size &&
        (exponentStart until characters.size).all { isAsciiDigit(characters[it]) }
}

/** Whether the [characters] from [start] until [end] are ASCII digits with at most one decimal point. */
private fun isMantissa(
    characters: IntArray,
    start: Int,
    end: Int,
): Boolean {
    var digits = 0
    var points = 0
    for (i in start until end) {
        when {
            isAsciiDigit(characters[i]) -> digits++
            characters[i] == '.'.code -> points++
            else -> return false
        }
    }
    return digits > 0 && points <= 1
}

private fun Int.asString(): String = String(Character.toChars(this))
