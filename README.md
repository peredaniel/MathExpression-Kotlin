# MathExpression for Kotlin

[![CI](https://github.com/peredaniel/MathExpression-Kotlin/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/peredaniel/MathExpression-Kotlin/actions/workflows/ci.yml)
[![Coverage Status](https://coveralls.io/repos/github/peredaniel/MathExpression-Kotlin/badge.svg?branch=main)](https://coveralls.io/github/peredaniel/MathExpression-Kotlin?branch=main)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.peredaniel/mathexpression)](https://central.sonatype.com/artifact/io.github.peredaniel/mathexpression)
[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20JVM%208%2B-lightgrey.svg?style=flat)](#requirements)
[![Language: Kotlin 2.2+](https://img.shields.io/badge/Kotlin-2.2%2B-7F52FF.svg)](https://kotlinlang.org/)
[![License](https://img.shields.io/github/license/peredaniel/MathExpression-Kotlin)](LICENSE)

MathExpression is a Kotlin library that parses and evaluates arithmetic expressions given as a `String`, such as `(3 + 4) * 9`. It tells you exactly why and where an expression is invalid. Operands that aren't numbers are handed to a *transformation* you provide, a function from `String` to `Double`, so expressions can contain variables, units or functions of your own.

It runs on Android and on any JVM, can be used from Kotlin and Java, and is a port of [MathExpression for Swift](https://github.com/peredaniel/MathExpression): both versions accept the same expressions and give the same results.

> **Work in progress:** version 1.0.0 is not on Maven Central yet.

## Documentation

This README covers the syntax, validation and transformations. The API reference is on [javadoc.io](https://javadoc.io/doc/io.github.peredaniel/mathexpression), built with [Dokka](https://github.com/Kotlin/dokka) from the KDoc comments in the source. To build it locally, run `./gradlew :mathexpression:dokkaGeneratePublicationHtml` and open `mathexpression/build/dokka/html/index.html`.

## Requirements

* Java 8 or later, or any Android version.
* Kotlin 2.2 or later, when used from Kotlin. Java code needs no Kotlin setup: Gradle and Maven add the Kotlin standard library as a dependency.

The library has no other dependencies.

## Installation

The library is on Maven Central, which Gradle and Maven projects usually include already.

### Gradle

In your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.peredaniel:mathexpression:1.0.0")
}
```

Or, with a [version catalog](https://docs.gradle.org/current/userguide/version_catalogs.html), in `gradle/libs.versions.toml`:

```toml
[libraries]
mathexpression = { module = "io.github.peredaniel:mathexpression", version = "1.0.0" }
```

and `implementation(libs.mathexpression)` in your module's dependencies. With the Groovy DSL, in `build.gradle`:

```groovy
dependencies {
    implementation 'io.github.peredaniel:mathexpression:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>io.github.peredaniel</groupId>
    <artifactId>mathexpression</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Android

There's nothing else to set up. The library doesn't use reflection, so R8 and ProGuard need no keep rules for it.

### Snapshots

Every change merged to `main` is published as a snapshot of the next version, such as `1.0.0-SNAPSHOT`. To try one, add the snapshot repository and use that version:

```kotlin
repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}
```

Snapshots can change at any time: use them to test, not to ship.

## Getting started

```kotlin
import io.github.peredaniel.mathexpression.MathExpression

val expression = MathExpression("(3 + 4) * 9")
expression.evaluate() // 63.0
```

The expression is parsed and validated once, when you create it. `evaluate()` reuses the parsed form, so evaluating it again is cheap. A `MathExpression` is immutable, so you can share it between threads as long as its transformation can be shared too.

### Syntax

* **Operators:** `+`, `-`, `*` and `/`. Together with `(` and `)`, these are the only characters with a meaning of their own.
* **Signs:** `+` and `-` also work as signs in front of any operand: `-3`, `2 * -3`, `6 / +3` and `-(1 + 2)` are all valid.
* **Parentheses:** `(` and `)` group parts of an expression.
* **Numbers:** decimal literals such as `12`, `0.5`, `.5`, `5.`, and exponent notation such as `1e5` or `2.5E-3`.
* **Whitespace** is ignored, Unicode spaces included. The exception is two numbers separated only by whitespace, such as `1 2`: that is an error, since an operator is almost certainly missing. Whitespace inside a name is dropped: `unit price` reaches the transformation as `unitprice`.
* **Anything else**, such as `x`, `inf` or `2^3`, is an operand for the [transformation](#transformations).

### Order of operations

Expressions follow the usual arithmetic rules:

1. Parenthesized parts are evaluated first.
2. Signs apply to the operand right after them, so `-2 * 3` is `(-2) * 3` and `2 * -3` is `2 * (-3)`.
3. Products and divisions are evaluated before sums and subtractions.
4. Operators with the same precedence are evaluated from left to right: `8 / 2 / 2` is `2.0` and `10 - 3 - 2` is `5.0`.

Arithmetic follows IEEE 754, like Kotlin's `Double`: dividing by zero gives an infinity, and `0 / 0` gives `NaN`.

### Validation

If the string isn't a valid expression, the constructor throws an `InvalidExpressionException`. It is an `IllegalArgumentException`, so it's unchecked in Java too. It tells you:

* **Why:** `reason`, a sealed class you can check with `when`.
* **Where:** `range`, the part of the input that causes the problem. `input.substring(e.range)` is the text to highlight, as the [sample app](#sample-app)'s evaluator does.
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

If you'd rather get `null` than an exception, for example to check user input as it's typed, use `MathExpression.parseOrNull(input)`.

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

In more detail:

* **Empty expression:** the string is empty or only contains whitespace, or a pair of parentheses contains nothing.
* **Uneven brackets:** there are more opening brackets than closing ones, or the other way round.
* **Misplaced brackets:** there is both a closing bracket without an opening one before it, and an opening bracket without a closing one after it.
* **Consecutive operators:** `* *`, `* /`, `/ *`, `/ /`, `+ *`, `+ /`, `- *` and `- /` don't make sense. Any other pair is valid, because the second operator is a sign: `2 * -3` and `2 - -3` are fine.
* **Starts with `*` or `/`:** the expression, or a parenthesized part of it, starts with an operator that can't be a sign.
* **Ends with an operator:** the expression, or a parenthesized part of it, ends with an operator.
* **Missing operator:** a number next to a bracket, two brackets next to each other, or two numbers separated only by whitespace. Implicit multiplication isn't supported, to avoid guessing what was meant: write `2 * (3 + 4)`, `(1) * (2)` and `1 * 2` instead.

Brackets are checked first. Otherwise, the expression is read from left to right and the first problem found is reported.

New reasons may be added in minor releases, for example when new syntax is supported. Include an `else` branch when you use `when` over a reason as an expression, so your code keeps compiling when that happens.

### Transformations

A transformation is a function of type `(String) -> Double`, passed as the constructor's second argument. It turns each operand that isn't a decimal number into a number:

```kotlin
val prices = mapOf("apple" to 0.5, "pear" to 0.75)
val total = MathExpression("3 * apple + 2 * pear") { prices[it] ?: 0.0 }
total.evaluate() // 3.0
```

Without a transformation, operands are converted with `String.toDoubleOrNull()`, and anything that isn't a number becomes `0.0`.

The transformation is called once per operand that isn't a decimal number, each time the expression is evaluated, so the same expression can give a different result when the values behind its names change. It receives:

* **The operand without whitespace and without the signs in front of it:** in `-abc * 2`, it receives `abc`, and the sign is applied to the value it returns.
* **Parenthesized parts next to other text replaced by their value:** in `2^(1 + 2)`, it receives `2^3`. Values are written the way `String.toDouble()` reads them back, whatever the user's locale: whole numbers without a fractional part (`3`, `-2`), anything else as `Double.toString()` writes it (`0.25`, `1.0E-20`, `Infinity`).

Some things to keep in mind:

* **Operators come first:** an operand ends at the first operator or bracket that isn't part of it. In `x^-1`, the operands are `x^` and `1`, subtracted.
* **Return a number for any input.** For an operand you don't recognize, return a default such as `0.0` or `Double.NaN`. An exception thrown by the transformation propagates out of `evaluate()`.
* **Keep it quick:** `evaluate()` calls it synchronously. It isn't designed for transformations that block, such as fetching values over the network: fetch them first and look them up in the transformation.

#### Example: exponentiation

This transformation reads `^` as a power:

```kotlin
import kotlin.math.pow

val power: (String) -> Double = { operand ->
    val parts = operand.split("^").mapNotNull { it.toDoubleOrNull() }
    if (parts.size == 2) parts[0].pow(parts[1]) else Double.NaN
}

MathExpression("2^(1 + 2)", power).evaluate() // 8.0: the transformation receives "2^3"
```

Since operators and signs come before the transformation:

* Signs bind more loosely than `^`: `-2^2` is `-(2^2) = -4.0`, as in standard mathematical notation. Write `(-2)^2` to get `4.0`.
* A negative exponent must be parenthesized: `2^(-3)` is `0.125`, while `2^-3` is read as `2^` minus `3`, which this transformation turns into `NaN`.

### Using it from Java

The constructor and `parseOrNull` have overloads with and without a transformation, and a Java lambda works as one:

```java
import io.github.peredaniel.mathexpression.InvalidExpressionException;
import io.github.peredaniel.mathexpression.MathExpression;
import kotlin.ranges.IntRange;

double value = new MathExpression("(3 + 4) * 9").evaluate(); // 63.0
double count = new MathExpression("ab + cde", operand -> (double) operand.length()).evaluate(); // 5.0

String input = "2(3 + 4)";
try {
    new MathExpression(input);
} catch (InvalidExpressionException e) {
    System.out.println(e.getMessage()); // An operator is missing between “2” and “(”.
    IntRange range = e.getRange();
    System.out.println(input.substring(range.getFirst(), range.getLast() + 1)); // 2(
    if (e.getReason() instanceof InvalidExpressionException.Reason.MissingOperator) {
        System.out.println("Missing an operator");
    }
}

MathExpression maybe = MathExpression.parseOrNull("1 +"); // null
```

Reasons without details, such as `EmptyExpression`, are singletons: compare them with `Reason.EmptyExpression.INSTANCE`.

### Performance

The constructor reads the expression once, from left to right, and compiles it into a list of instructions in postfix order. Both validation and evaluation take time proportional to the length of the expression, not counting the time spent in the transformation. Nothing is recursive, so neither the length nor the nesting depth of an expression is limited by the call stack: the tests evaluate expressions nested 10,000 brackets deep. Each call to `evaluate()` runs the instructions again, without parsing the string.

### Differences from the Swift version

The two versions accept the same expressions and give the same results. The API follows each language's conventions:

* Swift's `MathExpression.ValidationError` is `InvalidExpressionException` here, and its `Reason` is a sealed class instead of an enum.
* Ranges are UTF-16 indices (`IntRange`), the way Kotlin strings are indexed, instead of `String.Index`es.
* The input is read as Unicode code points, while Swift reads characters (grapheme clusters). This only matters for operators or brackets with combining marks attached, which no expression should have.
* Without a transformation, operands go through `String.toDoubleOrNull()` instead of Swift's `Double(_:)`, which read a few non-decimal spellings differently: `Infinity` is a number here, `inf` is one in Swift.

## Sample app

The [`sample`](sample) folder holds an Android app (Jetpack Compose, Android 8.0+) with two uses of the library. It builds the library from source, so it always shows the code in this repository.

Open the `sample` folder in Android Studio and run the `app` configuration, or install it from the command line with a device or emulator connected:

```sh
./gradlew -p sample :app:installDebug
```

Every CI run also uploads the app's APK as an artifact, so you can try it without building it.

### Calculator

A calculator like the one on your phone, with the four operators, parentheses and a sign key. It shows the whole expression above the current number, and validation errors below it. It behaves the way phone calculators do: an operator after `=` continues from the result, a second operator replaces the first, and `=` right after an operator repeats the number on screen. MathExpression doesn't accept implicit multiplication, so the calculator adds the `*` itself when you type a number or bracket right after `)`, or `(` right after a number.

### Evaluator

Evaluates any expression as you type. If the expression is invalid, it shows the message and highlights the part of the expression the error's `range` points at. You can choose one of these transformations:

* **Number or zero:** the default transformation: anything that isn't a number counts as `0`.
* **String count:** every word counts as its number of characters, so `abc` is `3`.
* **Factorial:** operands of the form `n!` are the factorial of `n`, which must be a non-negative integer: `4!` is `24`. Anything else counts as `0`. The factorial grows very fast, so large values of `n` give an infinity.

A list of examples shows each transformation and some validation errors.

## Contributing

If you have an idea to improve the library, or find an expression it gets wrong, please [open an issue](https://github.com/peredaniel/MathExpression-Kotlin/issues) to discuss it, or a pull request. Both versions should keep accepting the same expressions, so changes to the syntax or the validation need to be made in the [Swift version](https://github.com/peredaniel/MathExpression) too.

### Building and testing

You need JDK 17 or later to build. The library itself is compiled for Java 8.

```sh
./gradlew check
```

runs everything CI runs on JDK 17, 21 and 25:

* **Unit tests**, ported from the Swift version, so that both versions are checked against the same cases. They include tests of the examples in this README and of the API as Java code sees it.
* **Property tests**, which generate thousands of random expressions from fixed seeds and check each against a value computed independently of the parser, and check that arbitrary input never crashes.
* **Coverage**, measured with [Kover](https://github.com/Kotlin/kotlinx-kover): the build fails below 95% of lines. Run `./gradlew :mathexpression:koverHtmlReport` to see what isn't covered.
* **Formatting**, checked with [ktlint](https://github.com/pinterest/ktlint).
* **The public API**, compared with the snapshot in `mathexpression/api/mathexpression.api`, so that it never changes by accident.

### Code style

The code follows the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html), enforced by ktlint with the `ktlint_official` style and lines of up to 120 characters, as configured in `.editorconfig`. To fix formatting automatically, run:

```sh
./gradlew ktlintFormat
```

The library uses Kotlin's [explicit API mode](https://kotlinlang.org/docs/api-guidelines-simplicity.html#use-explicit-api-mode), so public declarations need an explicit visibility modifier, and the compiler treats warnings as errors.

### Changing the public API

If a change adds to the public API on purpose, update the snapshot and commit it with the change:

```sh
./gradlew updateKotlinAbi
```

Removing or changing anything in the public API is a breaking change, which needs a new major version.

### Releasing

[RELEASING.md](RELEASING.md) describes how snapshots and releases are published to Maven Central.

## Similar libraries

If MathExpression doesn't suit your needs, these JVM libraries are actively maintained:

* [exp4j](https://github.com/fasseg/exp4j): mathematical expressions in Java, with real or complex numbers, in `double` or with as many digits as you like.
* [EvalEx](https://github.com/ezylang/EvalEx): numerical, boolean, string and date expressions for Java, with `BigDecimal` arithmetic and functions and operators of your own.
* [mXparser](https://github.com/mariuszgromada/MathParser.org-mXparser): an expression parser for Java, Kotlin, Android, C# and C++, with a large built-in collection of functions, constants and operators.
* [Keval](https://github.com/notKamui/Keval): a small Kotlin Multiplatform library.

## License

MathExpression is available under the MIT license. See the [LICENSE](LICENSE) file for more information.
