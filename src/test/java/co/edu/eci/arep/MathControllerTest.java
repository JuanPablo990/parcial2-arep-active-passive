package co.edu.eci.arep;

import co.edu.eci.arep.controller.MathController;
import co.edu.eci.arep.model.MathResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MathControllerTest {

    private final MathController controller = new MathController();

    @Test
    public void testSin() {
        MathResult result = controller.sin(0.0);
        assertEquals("sin", result.operation());
        assertEquals("0.0", result.input());
        assertEquals("0.0", result.output());
    }

    @Test
    public void testCos() {
        MathResult result = controller.cos(0.0);
        assertEquals("cos", result.operation());
        assertEquals("0.0", result.input());
        assertEquals("1.0", result.output());
    }

    @Test
    public void testFactorial() {
        MathResult result = controller.factorial(5);
        assertEquals("factorial", result.operation());
        assertEquals("5", result.input());
        assertEquals("120", result.output());
    }

    @Test
    public void testFactorialNegative() {
        MathResult result = controller.factorial(-1);
        assertTrue(result.output().contains("Error"));
    }

    @Test
    public void testFibonacci() {
        MathResult result = controller.fibonacci(10);
        assertEquals("fibonacci", result.operation());
        assertEquals("10", result.input());
        assertEquals("55", result.output());
    }

    @Test
    public void testFibonacciNegative() {
        MathResult result = controller.fibonacci(-5);
        assertTrue(result.output().contains("Error"));
    }
}
