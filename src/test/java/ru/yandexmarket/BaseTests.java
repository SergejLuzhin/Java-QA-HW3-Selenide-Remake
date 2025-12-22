package ru.yandexmarket;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import helpers.CustomAllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static properties.Properties.testProperties;

/**
 * Базовый класс для UI-тестов на Selenide.
 * <p>
 * Содержит общую конфигурацию тестового окружения:
 * подключение слушателя Allure для логирования шагов и автоскриншотов,
 * а также настройку параметров Selenide перед каждым тестом
 * (таймауты, браузер, размеры окна, стратегия загрузки страниц).
 *
 * @author Сергей Лужин
 */
public class BaseTests {
    /**
     * Глобальная инициализация для всех тестов.
     * <p>
     * Подключает слушатель Allure для Selenide, который:
     * сохраняет скриншоты при шагах/ошибках и прикладывает исходный код страницы.
     *
     * @author Сергей Лужин
     */
    @BeforeAll
    public static void setup(){
        SelenideLogger.addListener("AllureSelenide",new CustomAllureSelenide().screenshots(true).savePageSource(true));
    }


    /**
     * Настройка Selenide перед каждым тестом.
     * <p>
     * Устанавливает базовые параметры запуска браузера и ожиданий:
     * таймаут операций, путь к ChromeDriver, используемый браузер,
     * размер окна и стратегию загрузки страницы.
     *
     * @author Сергей Лужин
     */
    @BeforeEach
    public void option(){
        Configuration.timeout = testProperties.defaultTimeout();
        System.setProperty("webdriver.chrome.driver", testProperties.driverChromeOld());
        Configuration.browser = "chrome";
        Configuration.browserSize = "1600x900";
        Configuration.pageLoadStrategy = "normal";
    }
}
