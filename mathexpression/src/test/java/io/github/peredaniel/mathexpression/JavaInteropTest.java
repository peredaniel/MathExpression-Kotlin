package io.github.peredaniel.mathexpression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** The library as Java code sees it: constructors, the static parseOrNull, lambdas as transformations. */
class JavaInteropTest {
    @Test
    void evaluatesWithAndWithoutTransformation() {
        assertEquals(63.0, new MathExpression("(3 + 4) * 9").evaluate());
        assertEquals(5.0, new MathExpression("ab + cde", operand -> (double) operand.length()).evaluate());
    }

    @Test
    void parseOrNullIsStatic() {
        assertNull(MathExpression.parseOrNull("1 +"));
        MathExpression expression = MathExpression.parseOrNull("x * 2", operand -> 21.0);
        assertNotNull(expression);
        assertEquals(42.0, expression.evaluate());
    }

    @Test
    void invalidExpressionsThrowAnUncheckedException() {
        String input = "2(3 + 4)";
        InvalidExpressionException exception =
            assertThrows(InvalidExpressionException.class, () -> new MathExpression(input));
        assertEquals("An operator is missing between “2” and “(”.", exception.getMessage());
        assertEquals("2(", input.substring(exception.getRange().getFirst(), exception.getRange().getLast() + 1));
        InvalidExpressionException.Reason.MissingOperator reason =
            assertInstanceOf(InvalidExpressionException.Reason.MissingOperator.class, exception.getReason());
        assertEquals("2(", reason.getCharacters());

        // Unchecked, so callers aren't forced to catch it: it's an IllegalArgumentException.
        IllegalArgumentException empty = assertThrows(IllegalArgumentException.class, () -> new MathExpression(""));
        assertEquals(
            InvalidExpressionException.Reason.EmptyExpression.INSTANCE,
            assertInstanceOf(InvalidExpressionException.class, empty).getReason());
    }
}
