package com.example.demo;

import com.example.demo.core.CalculatorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class CalculatorServiceTest {

    @Autowired
    private CalculatorService calculatorService;

    @Test
    void testAdd() {
        assertEquals(15.0, calculatorService.add(10.0, 5.0));
    }

    @Test
    void testDivide() {
        assertEquals(5.0, calculatorService.divide(10.0, 2.0));
    }

    @Test
    void testDivideByZero() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> calculatorService.divide(10.0, 0.0)
        );
        assertEquals("Деление на ноль невозможно", e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 12, 20, -100})
    void isEven_ShouldReturnTrueForEven(int number){
        assertTrue(calculatorService.isEven(number));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5, 71, -131})
    void isEven_ShouldReturnFalseForOdd(int number){
        assertFalse(calculatorService.isEven(number));
    }

    @ParameterizedTest
    @ValueSource(ints = {7, 13, 89, 111, -149})
    void isOdd_ShouldReturnTrueForOdd(int number){
        assertTrue(calculatorService.isOdd(number));
    }

    @ParameterizedTest
    @ValueSource(ints = {20, 42, 120, 200, -1000})
    void isOdd_ShouldReturnFalseForEven(int number){
        assertFalse(calculatorService.isOdd(number));
    }

}
