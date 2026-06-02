package com.example.qatesting.calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@DisplayName("Calculator - Pruebas Unitarias")
class CalculatorTest {

    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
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

        @Test
        @DisplayName("Debe sumar un número positivo y uno negativo")
        void shouldAddPositiveAndNegativeNumber() {
            double result = calculator.add(10, -4);

            assertThat(result).isEqualTo(6);
        }

        @Test
        @DisplayName("Debe sumar dos números negativos")
        void shouldAddTwoNegativeNumbers() {
            double result = calculator.add(-3, -7);

            assertThat(result).isEqualTo(-10);
        }

        @Test
        @DisplayName("Debe retornar el mismo número al sumar cero")
        void shouldReturnSameNumberWhenAddingZero() {
            double result = calculator.add(5, 0);

            assertThat(result).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("Resta")
    class SubtractTests {

        @Test
        @DisplayName("Debe restar dos números positivos")
        void shouldSubtractTwoPositiveNumbers() {
            double result = calculator.subtract(10, 4);

            assertThat(result).isEqualTo(6);
        }

        @Test
        @DisplayName("Debe retornar cero al restar el mismo número")
        void shouldReturnZeroWhenSubtractingSameNumber() {
            double result = calculator.subtract(7, 7);

            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Debe retornar un número negativo si el sustraendo es mayor")
        void shouldReturnNegativeWhenSubtrahendIsGreater() {
            double result = calculator.subtract(3, 8);

            assertThat(result).isEqualTo(-5);
        }
    }

    @Nested
    @DisplayName("Multiplicación")
    class MultiplyTests {

        @Test
        @DisplayName("Debe multiplicar dos números positivos")
        void shouldMultiplyTwoPositiveNumbers() {
            double result = calculator.multiply(4, 3);

            assertThat(result).isEqualTo(12);
        }

        @Test
        @DisplayName("Debe retornar cero al multiplicar por cero")
        void shouldReturnZeroWhenMultiplyingByZero() {
            double result = calculator.multiply(99, 0);

            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Debe retornar un número negativo al multiplicar por -1")
        void shouldReturnNegativeWhenMultiplyingByNegativeOne() {
            double result = calculator.multiply(5, -1);

            assertThat(result).isEqualTo(-5);
        }

        @Test
        @DisplayName("Debe retornar positivo al multiplicar dos negativos")
        void shouldReturnPositiveWhenMultiplyingTwoNegatives() {
            double result = calculator.multiply(-3, -4);

            assertThat(result).isEqualTo(12);
        }
    }

    @Nested
    @DisplayName("División")
    class DivideTests {

        @Test
        @DisplayName("Debe dividir dos números positivos")
        void shouldDivideTwoPositiveNumbers() {
            double result = calculator.divide(10, 2);

            assertThat(result).isEqualTo(5);
        }

        @Test
        @DisplayName("Debe retornar un decimal al dividir con resultado no entero")
        void shouldReturnDecimalWhenResultIsNotInteger() {
            double result = calculator.divide(1, 4);

            assertThat(result).isEqualTo(0.25);
        }

        @Test
        @DisplayName("Debe retornar 1 al dividir un número entre sí mismo")
        void shouldReturnOneWhenDividingBySelf() {
            double result = calculator.divide(7, 7);

            assertThat(result).isEqualTo(1);
        }

        @Test
        @DisplayName("Debe lanzar ArithmeticException al dividir entre cero")
        void shouldThrowArithmeticExceptionWhenDividingByZero() {
            assertThatThrownBy(() -> calculator.divide(10, 0))
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("No se puede dividir entre cero");
        }
    }
}
