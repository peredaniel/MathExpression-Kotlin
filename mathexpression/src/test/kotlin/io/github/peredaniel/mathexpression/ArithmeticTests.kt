package io.github.peredaniel.mathexpression

import kotlin.math.pow
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Operands are random 16-bit integers, as in the Swift suites. Results that involve divisions are compared rounded
// to 6 places: differences below that are rounding errors inherent to floating-point arithmetic, not to the parser.

private val random = Random.Default

private fun short(): Int = random.nextShort()

private fun Int.d(): Double = toDouble()

class AbelianAdditiveGroupAxiomsTests {
    @Test
    fun `neutral element`() {
        val a = short()
        val left = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.NEUTRAL_ELEMENT, 0, a))
        val right = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.NEUTRAL_ELEMENT, a, 0))
        assertEquals(left, right)
        assertEquals(a.d(), left)
    }

    @Test
    fun inverse() {
        val a = short()
        assertEquals(-a.d(), evaluate(formula(Formula.AbelianAdditiveGroupAxioms.INVERSE_ELEMENT, a)))
        val left = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.LEFT_INVERSE, a, a))
        val right = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.RIGHT_INVERSE, a, a))
        assertEquals(left, right)
        assertEquals(0.0, left)
    }

    @Test
    fun associativity() {
        val (a, b, c) = List(3) { short() }
        val left = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.LEFT_ASSOCIATIVITY, a, b, c))
        val right = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.RIGHT_ASSOCIATIVITY, a, b, c))
        assertEquals(left, right)
        assertEquals(a.d() + b.d() + c.d(), left)
    }

    @Test
    fun commutativity() {
        val (a, b) = List(2) { short() }
        val first = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.COMMUTATIVITY, a, b))
        val second = evaluate(formula(Formula.AbelianAdditiveGroupAxioms.COMMUTATIVITY, b, a))
        assertEquals(first, second)
        assertEquals(a.d() + b.d(), first)
    }
}

class AdditionTests {
    @Test
    fun `simple addition`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() + b.d(), formula(Formula.Addition.SIMPLE, a, b))
    }

    @Test
    fun `complicated addition`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(a.d() + b.d() + c.d() + d.d(), formula(Formula.Addition.COMPLICATED, a, b, c, d))
    }

    @Test
    fun `simple addition with parentheses`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() + b.d(), formula(Formula.Addition.SIMPLE_WITH_PARENTHESES, a, b))
    }

    @Test
    fun `complicated addition with single parenthesis`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            a.d() + b.d() + c.d() + d.d(),
            formula(Formula.Addition.COMPLICATED_WITH_SINGLE_PARENTHESIS, a, b, c, d),
        )
    }

    @Test
    fun `complicated addition with multiple parenthesis`() {
        val v = List(6) { short() }
        assertEvaluates(
            v.sumOf { it.d() },
            formula(Formula.Addition.COMPLICATED_WITH_MULTIPLE_PARENTHESIS, *v.toTypedArray()),
        )
    }
}

class SubtractionTests {
    @Test
    fun `simple subtraction`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() - b.d(), formula(Formula.Subtraction.SIMPLE, a, b))
    }

    @Test
    fun `simple subtraction with parentheses`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() - b.d(), formula(Formula.Subtraction.SIMPLE_WITH_PARENTHESES, a, b))
    }

    @Test
    fun `simple subtraction with parentheses with initial minus`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(-a.d() + b.d(), formula(Formula.Subtraction.SIMPLE_WITH_PARENTHESES_WITH_INITIAL_MINUS, a, b))
    }

    @Test
    fun `complicated subtraction`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(a.d() - b.d() - c.d(), formula(Formula.Subtraction.COMPLICATED, a, b, c))
    }

    @Test
    fun `negative single number`() {
        val a = short()
        assertEvaluates(-a.d(), formula(Formula.Subtraction.NEGATIVE_SINGLE_NUMBER, a))
    }

    @Test
    fun `negative expression`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            -a.d() - b.d() - c.d(),
            formula(Formula.Subtraction.NEGATIVE_EXPRESSION_WITH_INITIAL_MINUS, a, b, c),
        )
    }
}

class AdditionAndSubtractionTests {
    @Test
    fun `simple operation`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(a.d() - b.d() + c.d(), formula(Formula.AdditionAndSubtraction.SIMPLE_OPERATION, a, b, c))
    }

    @Test
    fun `simple operation with parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() + b.d() - c.d(),
            formula(Formula.AdditionAndSubtraction.SIMPLE_OPERATION_WITH_PARENTHESES, a, b, c),
        )
    }

    @Test
    fun `simple operation with parentheses and initial minus`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            -(a.d() - b.d()) - c.d() + d.d(),
            formula(Formula.AdditionAndSubtraction.SIMPLE_OPERATION_WITH_PARENTHESES_AND_INITIAL_MINUS, a, b, c, d),
        )
    }
}

class AbelianMultiplicativeGroupAxiomsTests {
    @Test
    fun `neutral element`() {
        val a = short()
        val left = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.NEUTRAL_ELEMENT, 1, a))
        val right = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.NEUTRAL_ELEMENT, a, 1))
        assertEquals(left, right)
        assertEquals(a.d(), left)
    }

    @Test
    fun inverse() {
        val a = random.nextShortExcluding(0)
        assertEquals(1.0 / a.d(), evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.INVERSE_ELEMENT, a)))
        val left = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.LEFT_INVERSE, a, a))
        val right = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.RIGHT_INVERSE, a, a))
        assertEquals(left, right)
        // Off by at most 10^-6, as in 0.99999999999953: a rounding error, not the parser's.
        assertEquals(1.0, left.roundedToPlaces(0))
    }

    @Test
    fun associativity() {
        val (a, b, c) = List(3) { short() }
        val left = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.LEFT_ASSOCIATIVITY, a, b, c))
        val right = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.RIGHT_ASSOCIATIVITY, a, b, c))
        assertEquals(left, right)
        assertEquals(a.d() * b.d() * c.d(), left)
    }

    @Test
    fun commutativity() {
        val (a, b) = List(2) { short() }
        val first = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.COMMUTATIVITY, a, b))
        val second = evaluate(formula(Formula.AbelianMultiplicativeGroupAxioms.COMMUTATIVITY, b, a))
        assertEquals(first, second)
        assertEquals(a.d() * b.d(), first)
    }
}

class ProductTests {
    @Test
    fun `simple product`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() * b.d(), formula(Formula.Product.SIMPLE, a, b))
    }

    @Test
    fun `complicated product`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(a.d() * b.d() * c.d() * d.d(), formula(Formula.Product.COMPLICATED, a, b, c, d))
    }

    @Test
    fun `simple product with parentheses`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() * b.d(), formula(Formula.Product.SIMPLE_WITH_PARENTHESES, a, b))
    }

    @Test
    fun `complicated product with single parenthesis`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            a.d() * b.d() * c.d() * d.d(),
            formula(Formula.Product.COMPLICATED_WITH_SINGLE_PARENTHESIS, a, b, c, d),
        )
    }

    @Test
    fun `complicated product with multiple parenthesis`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            a.d() * b.d() * c.d() * d.d(),
            formula(Formula.Product.COMPLICATED_WITH_MULTIPLE_PARENTHESIS, a, b, c, d),
        )
    }
}

class DivisionTests {
    @Test
    fun `simple division`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() / b.d(), formula(Formula.Division.SIMPLE, a, b), places = 6)
    }

    @Test
    fun `simple division with parentheses`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(a.d() / b.d(), formula(Formula.Division.SIMPLE_WITH_PARENTHESES, a, b), places = 6)
    }

    @Test
    fun `simple division with parentheses with initial division`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(
            1.0 / (a.d() / b.d()),
            formula(Formula.Division.SIMPLE_WITH_PARENTHESES_WITH_INITIAL_DIVISION, a, b),
            places = 6,
        )
    }

    @Test
    fun `complicated division`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(a.d() / b.d() / c.d(), formula(Formula.Division.COMPLICATED, a, b, c), places = 6)
    }

    @Test
    fun `divide single number`() {
        val a = short()
        assertEvaluates(1.0 / a.d(), formula(Formula.Division.DIVIDE_SINGLE_NUMBER, a), places = 6)
    }

    @Test
    fun `consecutive division with initial division`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            1.0 / a.d() / b.d() / c.d(),
            formula(Formula.Division.CONSECUTIVE_WITH_INITIAL_DIVISION, a, b, c),
            places = 6,
        )
    }
}

class ProductAndDivisionTests {
    @Test
    fun `simple operation`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(a.d() / b.d() * c.d(), formula(Formula.ProductAndDivision.SIMPLE_OPERATION, a, b, c))
    }

    @Test
    fun `simple operation with parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() / (c.d() / b.d()),
            formula(Formula.ProductAndDivision.SIMPLE_OPERATION_WITH_PARENTHESES, a, b, c),
            places = 6,
        )
    }

    @Test
    fun `simple operation with parentheses and initial division`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            1.0 / (a.d() / b.d()) / c.d() * d.d(),
            formula(Formula.ProductAndDivision.SIMPLE_OPERATION_WITH_PARENTHESES_AND_INITIAL_DIVISION, a, b, c, d),
            places = 6,
        )
    }

    @Test
    fun `complicated operation with parentheses`() {
        val (a, b, c, d, e) = List(5) { short() }
        val f = short()
        assertEvaluates(
            (1.0 / a.d() * (b.d() / c.d()) * d.d()) / (e.d() * f.d()),
            formula(Formula.ProductAndDivision.COMPLICATED_OPERATION_WITH_PARENTHESES, a, b, c, d, e, f),
            places = 6,
        )
    }
}

class FieldAxiomTests {
    // Distributivity of products over sums: the other field axioms are covered by the group axiom tests.

    @Test
    fun `left distributivity of product over addition`() {
        val (a, b, c) = List(3) { short() }
        val factored = evaluate(formula(Formula.FieldAxioms.LEFT_DISTRIBUTIVITY_FACTORED, a, b, c))
        val expanded = evaluate(formula(Formula.FieldAxioms.DISTRIBUTIVITY_EXPANDED, a, b, a, c))
        assertEquals(factored, expanded)
        assertEquals(a.d() * b.d() + a.d() * c.d(), factored)
    }

    @Test
    fun `right distributivity of product over addition`() {
        val (a, b, c) = List(3) { short() }
        val factored = evaluate(formula(Formula.FieldAxioms.RIGHT_DISTRIBUTIVITY_FACTORED, a, b, c))
        val expanded = evaluate(formula(Formula.FieldAxioms.DISTRIBUTIVITY_EXPANDED, a, c, b, c))
        assertEquals(factored, expanded)
        assertEquals(a.d() * c.d() + b.d() * c.d(), factored)
    }
}

class CombinedOperationsTests {
    @Test
    fun `product of addition`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            (a.d() + b.d()) * (c.d() + d.d()),
            formula(Formula.CombinedOperations.PRODUCT_OF_ADDITION, a, b, c, d),
        )
    }

    @Test
    fun `square of addition`() {
        val (a, b) = List(2) { short() }
        assertEvaluates((a.d() + b.d()).pow(2), formula(Formula.CombinedOperations.PRODUCT_OF_ADDITION, a, b, a, b))
    }

    @Test
    fun `product of subtraction`() {
        val (a, b, c, d) = List(4) { short() }
        assertEvaluates(
            (a.d() - b.d()) * (c.d() - d.d()),
            formula(Formula.CombinedOperations.PRODUCT_OF_SUBTRACTION, a, b, c, d),
        )
    }

    @Test
    fun `square of subtraction`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(
            (a.d() - b.d()).pow(2),
            formula(Formula.CombinedOperations.PRODUCT_OF_SUBTRACTION, a, b, a, b),
        )
    }

    @Test
    fun `product of addition with subtraction`() {
        val (a, b, c) = List(3) { short() }
        val d = random.nextShortExcluding(c)
        assertEvaluates(
            (a.d() + b.d()) * (c.d() - d.d()),
            formula(Formula.CombinedOperations.PRODUCT_OF_ADDITION_WITH_SUBTRACTION, a, b, c, d),
        )
    }

    @Test
    fun `product of addition with subtraction identity`() {
        val (a, b) = List(2) { short() }
        assertEvaluates(
            a.d().pow(2) - b.d().pow(2),
            formula(Formula.CombinedOperations.PRODUCT_OF_ADDITION_WITH_SUBTRACTION, a, b, a, b),
        )
    }

    @Test
    fun `division of addition with subtraction`() {
        val (a, b, c) = List(3) { short() }
        val d = random.nextShortExcluding(c)
        assertEvaluates(
            (a.d() + b.d()) / (c.d() - d.d()),
            formula(Formula.CombinedOperations.DIVISION_OF_ADDITION_WITH_SUBTRACTION, a, b, c, d),
        )
    }

    @Test
    fun `division of product of additions with product of subtractions`() {
        val (a, b, c, d, e) = List(5) { short() }
        val f = random.nextShortExcluding(e)
        val g = short()
        val h = random.nextShortExcluding(g)
        assertEvaluates(
            (a.d() + b.d()) * (c.d() + d.d()) / ((e.d() - f.d()) * (g.d() - h.d())),
            formula(
                Formula.CombinedOperations.DIVISION_OF_PRODUCT_OF_ADDITIONS_WITH_PRODUCT_OF_SUBTRACTIONS,
                a,
                b,
                c,
                d,
                e,
                f,
                g,
                h,
            ),
            places = 6,
        )
    }

    @Test
    fun `division of crossed products`() {
        val (a, b, c, d, e) = List(5) { short() }
        val f = short()
        val g = short()
        val h = random.nextShortExcluding(g)
        assertEvaluates(
            (a.d() + b.d()) * (c.d() - d.d()) / ((e.d() + f.d()) * (g.d() - h.d())),
            formula(Formula.CombinedOperations.DIVISION_OF_CROSSED_PRODUCTS, a, b, c, d, e, f, g, h),
            places = 6,
        )
    }

    @Test
    fun `addition with product without parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() + b.d() * c.d(),
            formula(Formula.CombinedOperations.ADDITION_WITH_PRODUCT_NO_PARENTHESES, a, b, c),
        )
    }

    @Test
    fun `addition with division without parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() + b.d() / c.d(),
            formula(Formula.CombinedOperations.ADDITION_WITH_DIVISION_NO_PARENTHESES, a, b, c),
            places = 6,
        )
    }

    @Test
    fun `subtraction with product without parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() * b.d() - c.d(),
            formula(Formula.CombinedOperations.SUBTRACTION_WITH_PRODUCT_NO_PARENTHESES, a, b, c),
        )
    }

    @Test
    fun `subtraction with division without parentheses`() {
        val (a, b, c) = List(3) { short() }
        assertEvaluates(
            a.d() - b.d() / c.d(),
            formula(Formula.CombinedOperations.SUBTRACTION_WITH_DIVISION_NO_PARENTHESES, a, b, c),
            places = 6,
        )
    }

    @Test
    fun `evaluating twice gives the same result`() {
        val expression = MathExpression("(1 + 2) * 3 - 4 / 5")
        assertTrue(expression.evaluate() == expression.evaluate())
    }
}
