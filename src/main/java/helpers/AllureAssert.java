package helpers;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.Assertions;

public class AllureAssert {

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            Allure.step("ОШИБКА: " + message);
        }
        Assertions.assertTrue(condition);
    }
}
