package co.edu.eci.arep.controller;

import co.edu.eci.arep.model.MathResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;

@RestController
@RequestMapping("/math")
public class MathController {

    @GetMapping("/sin")
    public MathResult sin(@RequestParam("value") double value) {
        double result = Math.sin(value);
        return new MathResult("sin", String.valueOf(value), String.valueOf(result));
    }

    @GetMapping("/cos")
    public MathResult cos(@RequestParam("value") double value) {
        double result = Math.cos(value);
        return new MathResult("cos", String.valueOf(value), String.valueOf(result));
    }

    @GetMapping("/factorial")
    public MathResult factorial(@RequestParam("value") int value) {
        if (value < 0) {
            return new MathResult("factorial", String.valueOf(value), "Error: Value must be non-negative");
        }
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= value; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return new MathResult("factorial", String.valueOf(value), result.toString());
    }

    @GetMapping("/fibonacci")
    public MathResult fibonacci(@RequestParam("value") int value) {
        if (value < 0) {
            return new MathResult("fibonacci", String.valueOf(value), "Error: Value must be non-negative");
        }
        if (value == 0) {
            return new MathResult("fibonacci", "0", "0");
        }
        if (value == 1) {
            return new MathResult("fibonacci", "1", "1");
        }
        BigInteger a = BigInteger.ZERO;
        BigInteger b = BigInteger.ONE;
        for (int i = 2; i <= value; i++) {
            BigInteger temp = a.add(b);
            a = b;
            b = temp;
        }
        return new MathResult("fibonacci", String.valueOf(value), b.toString());
    }
}
