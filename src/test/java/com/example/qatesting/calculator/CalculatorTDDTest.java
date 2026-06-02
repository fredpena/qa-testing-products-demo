package com.example.qatesting.calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author me@fredpena.dev
 * @created 21/05/2026  - 19:53
 */

@DisplayName("Calculator TDD - Pruebas Unitarias")
public class CalculatorTDDTest {

    private Calculator2 calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator2();
    }

    @Nested
    @DisplayName("Suma")
    class AddTests {
        @Test
        @DisplayName("Debe sumar dos números positivos")
        void shouldAddTwoPositiveNumbers() {
            double result = calculator.add(3, 2);

            assertThat(result).isEqualTo(5);
        }
    }
}
