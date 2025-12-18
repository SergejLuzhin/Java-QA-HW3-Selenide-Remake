package ru.yandexmarket;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import helpers.CustomAllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static properties.Properties.testProperties;

public class BaseTests {
    @BeforeAll
    public static void setup(){
        SelenideLogger.addListener("AllureSelenide",new CustomAllureSelenide().screenshots(true).savePageSource(true));
    }

    @BeforeEach
    public void option(){
        Configuration.timeout = testProperties.defaultTimeout();
        Configuration.browser = "chrome";
        Configuration.browserSize = "1600x900";
        Configuration.pageLoadStrategy = "normal";
    }
}
