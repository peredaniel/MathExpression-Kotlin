### 1.1.0 (unreleased)

### 1.0.0

First release: a Kotlin port of [MathExpression 2.0 for Swift](https://github.com/peredaniel/MathExpression), with the same syntax, validation and results.

* `MathExpression` parses and validates an expression once, when it is created, and `evaluate()` computes its value.
* Invalid expressions throw `InvalidExpressionException`, an `IllegalArgumentException` with the `reason`, the `range` of the input that causes it, and a user-facing `message`. `MathExpression.parseOrNull` returns `null` instead.
* Operands that are not numbers go to a transformation, with the values of parenthesized parts next to them spliced in, as in `2^(1 + 2)`.
* Runs on Java 8 or later and any Android version. Usable from Kotlin 2.2 or later, and from Java.
