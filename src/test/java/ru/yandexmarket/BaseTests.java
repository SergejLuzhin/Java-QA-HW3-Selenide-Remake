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
        System.setProperty("webdriver.chrome.driver",
                "/Users/sergeyluzhin/Documents/Intellij IDEA/Java QA/WebDrivers/chromedriver_114");
        Configuration.browser = "chrome";
        //Configuration.browserBinary = testProperties.driverChrome();
        Configuration.browserSize = "1600x900";
        Configuration.pageLoadStrategy = "normal";
    }
}
