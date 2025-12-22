package pages;

import context.Context;
import context.TestContext;

import static com.codeborne.selenide.WebDriverRunner.getWebDriver;


/**
 * Базовый класс для Page Object в проекте на Selenide.
 * <p>
 * Инициализирует общий {@link TestContext} и сохраняет текущий экземпляр WebDriver
 * (полученный из Selenide через {@link com.codeborne.selenide.WebDriverRunner#getWebDriver()})
 * в контекст по ключу {@link Context#DRIVER}.
 * <p>
 * Предназначен для наследования всеми страницами проекта, чтобы унифицировать доступ
 * к контексту и драйверу.
 *
 * @author Сергей Лужин
 */
public class BasePage {

    public TestContext context;

    public BasePage() {
        this.context = TestContext.getInstance();
        context.put(Context.DRIVER, getWebDriver());
    }
}
