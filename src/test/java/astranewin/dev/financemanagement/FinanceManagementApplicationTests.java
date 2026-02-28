package astranewin.dev.financemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FinanceManagementApplicationTests {
    Calculator underTest = new Calculator();

    @Test
    void itShouldAddTwoNumbers() {
        int number1 = 20;
        int number2 = 15;

        int result = underTest.add(number1, number2);

        int expected = 35;
        assertThat(result).isEqualTo(expected);
    }

    class Calculator {
        int add(int a, int b) {
            return a + b;
        }
    }

}
