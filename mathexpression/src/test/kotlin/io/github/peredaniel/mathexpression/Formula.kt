package io.github.peredaniel.mathexpression

/** Expression templates shared by the tests, filled in with [formula]. */
internal object Formula {
    object AbelianAdditiveGroupAxioms {
        const val NEUTRAL_ELEMENT = "%d + %d"
        const val INVERSE_ELEMENT = "- %d"
        const val LEFT_INVERSE = "- %d + %d"
        const val RIGHT_INVERSE = "%d + (- %d)"
        const val LEFT_ASSOCIATIVITY = "(%d + %d) + %d"
        const val RIGHT_ASSOCIATIVITY = "%d + (%d + %d)"
        const val COMMUTATIVITY = "%d + %d"
    }

    object AbelianMultiplicativeGroupAxioms {
        const val NEUTRAL_ELEMENT = "%d * %d"
        const val INVERSE_ELEMENT = "1 / %d"
        const val LEFT_INVERSE = "(1 / %d) * %d"
        const val RIGHT_INVERSE = "%d * (1 / %d)"
        const val LEFT_ASSOCIATIVITY = "(%d * %d) * %d"
        const val RIGHT_ASSOCIATIVITY = "%d * (%d * %d)"
        const val COMMUTATIVITY = "%d * %d"
    }

    object AdditionAndSubtraction {
        const val SIMPLE_OPERATION = "%d - %d + %d"
        const val SIMPLE_OPERATION_WITH_PARENTHESES = "%d - (-%d + %d)"
        const val SIMPLE_OPERATION_WITH_PARENTHESES_AND_INITIAL_MINUS = "- (%d - %d) - %d + %d"
    }

    object Addition {
        const val SIMPLE = "%d + %d"
        const val COMPLICATED = "%d + %d + %d + %d"
        const val SIMPLE_WITH_PARENTHESES = "(%d + %d)"
        const val COMPLICATED_WITH_SINGLE_PARENTHESIS = "%d + (%d + %d) + %d"
        const val COMPLICATED_WITH_MULTIPLE_PARENTHESIS = "(%d + %d) + %d + ((%d + %d) + %d)"
    }

    object CombinedOperations {
        const val PRODUCT_OF_ADDITION = "(%d + %d) * (%d + %d)"
        const val PRODUCT_OF_SUBTRACTION = "(%d - %d) * (%d - %d)"
        const val PRODUCT_OF_ADDITION_WITH_SUBTRACTION = "(%d + %d) * (%d - %d)"
        const val DIVISION_OF_ADDITION_WITH_SUBTRACTION = "(%d + %d) / (%d - %d)"
        const val DIVISION_OF_PRODUCT_OF_ADDITIONS_WITH_PRODUCT_OF_SUBTRACTIONS =
            "(%d + %d) * (%d + %d) / ((%d - %d) * (%d - %d))"
        const val DIVISION_OF_CROSSED_PRODUCTS = "(%d + %d) * (%d - %d) / ((%d + %d) * (%d - %d))"
        const val ADDITION_WITH_PRODUCT_NO_PARENTHESES = "%d + %d * %d"
        const val ADDITION_WITH_DIVISION_NO_PARENTHESES = "%d + %d / %d"
        const val SUBTRACTION_WITH_PRODUCT_NO_PARENTHESES = "%d * %d - %d"
        const val SUBTRACTION_WITH_DIVISION_NO_PARENTHESES = "%d - %d / %d"
    }

    object Division {
        const val SIMPLE = "%d / %d"
        const val SIMPLE_WITH_PARENTHESES = "(%d / %d)"
        const val SIMPLE_WITH_PARENTHESES_WITH_INITIAL_DIVISION = "1 / (%d / %d)"
        const val COMPLICATED = "%d / %d / %d"
        const val DIVIDE_SINGLE_NUMBER = "1 / %d"
        const val CONSECUTIVE_WITH_INITIAL_DIVISION = "1 / %d / %d / %d"
    }

    object FieldAxioms {
        const val LEFT_DISTRIBUTIVITY_FACTORED = "%d * (%d + %d)"
        const val RIGHT_DISTRIBUTIVITY_FACTORED = "(%d + %d) * %d"
        const val DISTRIBUTIVITY_EXPANDED = "(%d * %d) + (%d * %d)"
    }

    object ProductAndDivision {
        const val SIMPLE_OPERATION = "%d / %d * %d"
        const val SIMPLE_OPERATION_WITH_PARENTHESES = "%d / (1 / %d * %d)"
        const val SIMPLE_OPERATION_WITH_PARENTHESES_AND_INITIAL_DIVISION = "1 / (%d / %d) / %d * %d"
        const val COMPLICATED_OPERATION_WITH_PARENTHESES = "(1 / %d * (%d / %d) * %d) / (%d * %d)"
    }

    object Product {
        const val SIMPLE = "%d * %d"
        const val COMPLICATED = "%d * %d * %d * %d"
        const val SIMPLE_WITH_PARENTHESES = "(%d * %d)"
        const val COMPLICATED_WITH_SINGLE_PARENTHESIS = "%d * (%d * %d) * %d"
        const val COMPLICATED_WITH_MULTIPLE_PARENTHESIS = "(%d * %d) * (%d * %d)"
    }

    object Subtraction {
        const val SIMPLE = "%d - %d"
        const val SIMPLE_WITH_PARENTHESES = "(%d - %d)"
        const val SIMPLE_WITH_PARENTHESES_WITH_INITIAL_MINUS = "- (%d - %d)"
        const val COMPLICATED = "%d - %d - %d"
        const val NEGATIVE_SINGLE_NUMBER = "- %d"
        const val NEGATIVE_EXPRESSION_WITH_INITIAL_MINUS = "- %d - %d - %d"
    }

    object Transformation {
        const val PRODUCT_OF_ADDITION = "(%d + %s) * (%d + %s)"
        const val PRODUCT_OF_SUBTRACTION = "(%d - %s) * (%d - %s)"
        const val PRODUCT_OF_ADDITION_WITH_SUBTRACTION = "(%d + %s) * (%d - %s)"
        const val DIVISION_OF_ADDITION_WITH_SUBTRACTION = "(%d + %s) / (%d - %s)"
        const val DIVISION_OF_PRODUCT_OF_ADDITIONS_WITH_PRODUCT_OF_SUBTRACTIONS =
            "(%d + %s) * (%d + %s) / ((%d - %s) * (%d - %s))"
        const val DIVISION_OF_CROSSED_PRODUCTS = "(%d + %s) * (%d - %s) / ((%d + %s) * (%d - %s))"
    }

    object Invalid {
        const val UNEVEN_BRACKET_NUMBER = "(%d + %d) * %d / %d - %d)"
        const val MISPLACED_BRACKETS = ")%d) + %d) * (%d / (%d - %d)"
        const val MISPLACED_SUM_AND_CLOSING_BRACKET = "(%d + %d +) * (%d / (%d - %d))"
        const val MISPLACED_SUBTRACTION_AND_CLOSING_BRACKET = "(%d + %d -) * (%d / (%d - %d))"
        const val MISPLACED_PRODUCT_AND_CLOSING_BRACKET = "(%d + %d *) * (%d / (%d - %d))"
        const val MISPLACED_DIVISION_AND_CLOSING_BRACKET = "(%d + %d /) * (%d / (%d - %d))"
        const val MISPLACED_OPENING_BRACKET_AND_PRODUCT = "(%d + %d) * (%d / (* %d - %d))"
        const val MISPLACED_OPENING_BRACKET_AND_DIVISION = "(%d + %d) * (%d / (/ %d - %d))"
        const val PRODUCT_FOLLOWED_BY_DIVISION = "(%d + %d) * / (%d / (%d - %d))"
        const val DIVISION_FOLLOWED_BY_PRODUCT = "(%d + %d) / * (%d / (%d - %d))"
        const val CONSECUTIVE_PRODUCTS = "(%d + %d) * * (%d / (%d - %d))"
        const val CONSECUTIVE_DIVISIONS = "(%d + %d) / / (%d / (%d - %d))"
        const val SUM_FOLLOWED_BY_PRODUCT = "(%d + %d) + * (%d / (%d - %d))"
        const val SUM_FOLLOWED_BY_DIVISION = "(%d + %d) + / (%d / (%d - %d))"
        const val SUBTRACTION_FOLLOWED_BY_PRODUCT = "(%d + %d) - * (%d / (%d - %d))"
        const val SUBTRACTION_FOLLOWED_BY_DIVISION = "(%d + %d) - / (%d / (%d - %d))"
        const val STARTS_WITH_PRODUCT = "* (%d + %d) / (%d / (%d - %d))"
        const val STARTS_WITH_DIVISION = "/ (%d + %d) * (%d / (%d - %d))"
        const val ENDS_WITH_SUM = "(%d + %d) * (%d / (%d - %d)) +"
        const val ENDS_WITH_SUBTRACTION = "(%d + %d) * (%d / (%d - %d)) -"
        const val ENDS_WITH_PRODUCT = "(%d + %d) * (%d / (%d - %d)) *"
        const val ENDS_WITH_DIVISION = "(%d + %d) * (%d / (%d - %d)) /"

        // The operand next to the bracket is a fixed literal, so the reported pair doesn't depend on random operands.
        const val NUMBER_BEFORE_OPENING_BRACKET = "2(%d + %d)"
        const val NUMBER_AFTER_CLOSING_BRACKET = "(%d + %d)2"
        const val ADJACENT_BRACKETS = "(%d + %d)(%d + %d)"
    }

    object Valid {
        const val GENERIC = "(%d + %d) * (%d / (%d - %d))"
        const val CONSECUTIVE_SUBTRACTIONS = "(%d - - %d) * (%d / (%d - %d))"
        const val CONSECUTIVE_SUMS = "(%d + + %d) * (%d / (%d - %d))"
        const val CONSECUTIVE_SUM_AND_SUBTRACTION = "(%d + %d) * (%d / (%d + - %d))"
        const val CONSECUTIVE_SUBTRACTION_AND_SUM = "(%d + %d) * (%d / (%d - + %d))"
        const val NEGATED_BRACKET = "- (%d + %d)"
        const val NEGATED_BRACKET_PRODUCT = "- (%d + %d) * (%d + %d)"
        const val NUMBER_BEFORE_PARENTHESIZED_PRODUCT = "%d * (%d + %d)"
        const val PARENTHESIZED_PRODUCT_BEFORE_NUMBER = "(%d + %d) * %d"
    }
}
