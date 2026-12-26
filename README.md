# MathExpression for Kotlin

[![CI](https://github.com/peredaniel/MathExpression-Kotlin/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/peredaniel/MathExpression-Kotlin/actions/workflows/ci.yml)
[![Coverage Status](https://coveralls.io/repos/github/peredaniel/MathExpression-Kotlin/badge.svg?branch=main)](https://coveralls.io/github/peredaniel/MathExpression-Kotlin?branch=main)
[![License](https://img.shields.io/github/license/peredaniel/MathExpression-Kotlin)](LICENSE)

MathExpression is a Kotlin library that parses and evaluates arithmetic expressions given as a `String`, such as `(3 + 4) * 9`. It tells you exactly why and where an expression is invalid. Operands that aren't numbers are handed to a *transformation* you provide, so expressions can contain variables, units or functions of your own.

It runs on Android and on any JVM, and is a port of [MathExpression for Swift](https://github.com/peredaniel/MathExpression): both versions accept the same expressions and give the same results.

> **Work in progress:** version 1.0.0 is not on Maven Central yet.

## Requirements

* Java 8 or later, or any Android version.
* Kotlin 2.2 or later, when used from Kotlin. Java code can use it too.

The library has no dependencies besides the Kotlin standard library.

## Installation

Add the dependency to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.peredaniel:mathexpression:1.0.0")
}
```

## Getting started

```kotlin
import io.github.peredaniel.mathexpression.MathExpression

val expression = MathExpression("(3 + 4) * 9")
expression.evaluate() // 63.0
```

The expression is parsed and validated once, when you create it. `evaluate()` reuses the parsed form, so evaluating it again is cheap. A `MathExpression` is immutable, so you can share it between threads as long as its transformation can be shared too.

### Syntax

* **Operators:** `+`, `-`, `*` and `/`, with the usual precedence: products and divisions come before sums and subtractions. Operators of the same precedence are evaluated from left to right, so `8 / 2 / 2` is `2.0`.
* **Signs:** `+` and `-` also work as signs in front of any operand: `-3`, `2 * -3`, `6 / +3` and `-(1 + 2)` are all valid.
* **Parentheses:** `(` and `)` group parts of an expression.
* **Numbers:** decimal literals such as `12`, `0.5`, `.5`, `5.`, and exponent notation such as `1e5` or `2.5E-3`.
* **Whitespace** is ignored, Unicode spaces included. The exception is two numbers separated only by whitespace, such as `1 2`: that is an error, since an operator is almost certainly missing.
* **Anything else**, such as `x`, `inf` or `2^3`, is an operand for the [transformation](#transformations).

Arithmetic follows IEEE 754, like Kotlin's `Double`: dividing by zero gives an infinity, and `0 / 0` gives `NaN`.

### Validation

If the string isn't a valid expression, the constructor throws an `InvalidExpressionException`, which is an `IllegalArgumentException`. It tells you:

* **Why:** `reason`, a sealed class you can check with `when`.
* **Where:** `range`, the part of the input that causes the problem. `input.substring(e.range)` is the text to highlight.
* **A message** for users: `message`, in English.

```kotlin
import io.github.peredaniel.mathexpression.InvalidExpressionException
import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason

val input = "2(3 + 4)"
try {
    MathExpression(input)
} catch (e: InvalidExpressionException) {
    println(e.message)                // An operator is missing between “2” and “(”.
    println(input.substring(e.range)) // 2(

    when (val reason = e.reason) {
        is Reason.MissingOperator -> println("Missing an operator in ${reason.characters}")
        else -> println("Invalid expression")
    }
}
```

If you'd rather get `null` than an exception, use `MathExpression.parseOrNull(input)`.

The reasons are:

| Reason | Example | Range |
|:--|:--|:--|
| `EmptyExpression` | `""`, `1 + ()` | The empty parentheses, or the whole input |
| `UnevenOpeningClosingBracketNumber` | `(a + b`, `(a + b))` | The first bracket without a partner |
| `MisplacedBrackets` | `) x + (y * 3` | The first closing bracket without a partner |
| `InvalidConsecutiveOperators` | `2 * / 3`, `2 + * 3` | Both operators |
| `StartsWithNonSumOrSubtractionOperator` | `* 2`, `(/ x)` | The operator |
| `EndsWithOperator` | `2 +`, `(a + b -)` | The operator |
| `MissingOperator` | `2(3 + 4)`, `(1)(2)`, `1 2` | The two characters |

Brackets are checked first. Otherwise, the expression is read from left to right and the first problem found is reported.

New reasons may be added in minor releases, for example when new syntax is supported. Include an `else` branch when you use `when` over a reason as an expression, so your code keeps compiling when that happens.

### Transformations

A transformation turns each operand that isn't a number into a number. It receives the operand without whitespace:

```kotlin
val prices = mapOf("apple" to 0.5, "pear" to 0.75)
val total = MathExpression("3 * apple + 2 * pear") { prices[it] ?: 0.0 }
total.evaluate() // 3.0
```

A parenthesized part next to an operand is replaced by its value before the transformation sees it, which is enough to define functions of your own:

```kotlin
import kotlin.math.pow

val power = MathExpression("2^(1 + 2)") { operand ->
    val (base, exponent) = operand.split("^").map { it.toDouble() }
    base.pow(exponent)
}
power.evaluate() // 8.0: the transformation receives "2^3"
```

Values are written the way `String.toDouble()` reads them back: whole numbers without a fractional part (`3`), anything else as `Double.toString()` writes it (`0.25`, `1.0E-20`, `Infinity`).

Without a transformation, operands are converted with `String.toDoubleOrNull()`, and anything that isn't a number becomes `0.0`.

### Differences from the Swift version

The two versions accept the same expressions and give the same results. The API follows each language's conventions:

* Swift's `MathExpression.ValidationError` is `InvalidExpressionException` here, and its `Reason` is a sealed class instead of an enum.
* Ranges are UTF-16 indices (`IntRange`), the way Kotlin strings are indexed, instead of `String.Index`es.
* The input is read as Unicode code points, while Swift reads characters (grapheme clusters). This only matters for operators or brackets with combining marks attached, which no expression should have.
* Without a transformation, operands go through `String.toDoubleOrNull()` instead of Swift's `Double(_:)`, which read a few non-decimal spellings differently: `Infinity` is a number here, `inf` is one in Swift.

## Sample app

The [`sample`](sample) folder holds an Android app with two screens built on MathExpression: a calculator, and an evaluator that evaluates what you type, applies a choice of transformations, and highlights the part of an invalid expression that causes the problem. It builds the library from source.

Open the `sample` folder in Android Studio and run the `app` configuration, or install it from the command line with a device or emulator connected:

```sh
./gradlew -p sample :app:installDebug
```

Every CI run also uploads the app's APK as an artifact.

## License

MathExpression is available under the MIT license. See the [LICENSE](LICENSE) file for more information.
