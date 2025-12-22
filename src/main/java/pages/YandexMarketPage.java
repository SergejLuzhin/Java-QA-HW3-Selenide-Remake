package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import context.Context;
import entities.Product;
import helpers.AllureAssert;
import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static org.openqa.selenium.Keys.*;
import static properties.Properties.testProperties;
import static properties.Properties.xpathProperties;


public class YandexMarketPage extends BasePage {

    /**
     * Нажимает кнопку каталога.
     *
     * @return текущий экземпляр страницы {@code YandexMarketPage} для поддержки chain-вызовов
     * @author Сергей Лужин
     */
    @Step("Открываем каталог на Яндекс Маркете")
    public YandexMarketPage openCatalog() {
        $x(xpathProperties.ymCatalogButtonXpath()).click();
        return this;
    }

    /**
     * Наводит курсор на категорию каталога.
     *
     * @param category название категории
     * @return текущий экземпляр страницы {@code YandexMarketPage} для поддержки chain-вызовов
     * @author Сергей Лужин
     */
    @Step("Наводимся на категорию {category} в каталоге")
    public YandexMarketPage chooseCategory(String category) {
        String xpath = xpathProperties.ymCatalogCategoryXpath().replace("*category*", category);
        $x(xpath).hover();
        return this;
    }

    /**
     * Кликает по подкатегории каталога.
     *
     * @param subcategory название подкатегории
     * @author Сергей Лужин
     */
    @Step("Выбираем подктатегорию {subcategory}")
    public YandexMarketPage chooseSubcategory(String subcategory) {
        String xpath = xpathProperties.ymCatalogSubcategoryXpath().replace("*subcategory*", subcategory);
        $x(xpath).click();
        return this;
    }

    /**
     * Устанавливает фильтры брендов, кликая по каждому бренду в списке.
     *
     * @param brands список брендов для фильтрации
     * @return текущий экземпляр страницы {@code YandexMarketPage} для поддержки chain-вызовов
     * @author Сергей Лужин
     */
    @Step("Выбираем бренды {brands} в фильтрах")
    public YandexMarketPage setFilterBrands(List<String> brands) {
        WebDriver driver = context.get(Context.DRIVER);
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(testProperties.defaultTimeout()))
                .ignoring(StaleElementReferenceException.class);
        for (String brand : brands) {
            String xpath = xpathProperties.ymFilterBrandXpath().replace("*brand*", brand);

            List<WebElement> oldProductElements =
                    driver.findElements(By.xpath(xpathProperties.ymCardsOnAllPagesXpath()));

            $x(xpath).click();

            fluentWait.until(ExpectedConditions.stalenessOf(oldProductElements.get(0)));
        }
        return this;
    }

    /**
     * Последовательно прокручивает страницу вниз и собирает все товары,
     * добавляя их в список {@code productsOnPage}, пока не будет достигнут конец страницы.
     * @return текущий экземпляр страницы {@code YandexMarketPage} для поддержки chain-вызовов
     * @author Сергей Лужин
     */
    @Step("Получаем все товары на странице")
    public YandexMarketPage getProductsOnPage() {
        int currentIndex;
        WebDriver driver = context.get(Context.DRIVER);
        context.put(Context.PRODUCTS_ON_PAGE, new ArrayList<Product>());
        while (true) {
            ElementsCollection loadedProductElements = $$x(xpathProperties.ymCardsOnAllPagesXpath());
            currentIndex = context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE).size();
            for (int i = currentIndex; i < loadedProductElements.size(); i++) {
                SelenideElement currentElement = loadedProductElements.get(i);
                currentElement.scrollTo();

                context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE).add(
                        new Product(getProductCardTitle(currentElement), getProductCardPrice(currentElement)));

                currentIndex = context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE).size();
            }
            boolean pageWasUpdated = false;
            for (int i = 0; i < 10; i++) {
                new Actions(driver)
                        .sendKeys(PAGE_DOWN)
                        .perform();

                loadedProductElements = $$x(xpathProperties.ymCardsOnAllPagesXpath());

                if (loadedProductElements.size() > currentIndex) {
                    pageWasUpdated = true;
                    break;
                }

                sleep(testProperties.defaultTimeoutBeetweenUpdatesMs());
            }
            if (!pageWasUpdated) {
                return this;
            }
        }
    }

    /**
     * Возвращает текст заголовка карточки товара.
     *
     * @param element веб-элемент карточки товара
     * @return название товара
     * @author Сергей Лужин
     */
    private String getProductCardTitle(SelenideElement element) {
        String title = "ДЕФЕКТНАЯ КАРТОЧКА ТОВАРА";

        SelenideElement hrefElement = element.$x(xpathProperties.ymCardHrefAddonXpath());

        if (hrefElement.getAttribute("href").isEmpty()) {
            return title;
        }

        SelenideElement titleElement = element.$x(xpathProperties.ymCardTitleAddonXpath());
        title = titleElement.getText().trim();
        return title;
    }

    /**
     * Возвращает числовое значение цены товара из карточки.
     * Очищает текст от пробелов и нецифровых символов перед преобразованием.
     *
     * @param element веб-элемент карточки товара
     * @return цена товара в виде целого числа
     * @author Сергей Лужин
     */
    private int getProductCardPrice(SelenideElement element) {
        int price = 0;

        SelenideElement hrefElement = element.$x(xpathProperties.ymCardHrefAddonXpath());

        if (hrefElement.getAttribute("href").isEmpty()) {
            return price;
        }

        SelenideElement priceElement = element.$x(xpathProperties.ymCardPriceAddonXpath());
        price = Integer.parseInt(priceElement.getText().trim()
                .replaceAll("[\\s\\u00A0\\u2006\\u2007\\u2008\\u2009\\u200A]", "")
                .replaceAll("\\D", ""));

        return price;
    }

    /**
     * Проверяет, что все товары, сохранённые в контексте, соответствуют заданным брендам и моделям.
     * <p>
     * Метод объединяет списки {@code brands} и {@code subbrands} в один список допустимых значений,
     * после чего проходит по коллекции товаров из контекста {@link Context#PRODUCTS_ON_PAGE} и проверяет,
     * что заголовок каждого товара содержит хотя бы одно из допустимых значений (без учёта регистра).
     * <p>
     * Если находятся товары, не соответствующие фильтрам, их названия добавляются в список {@code wrongTitles}.
     * В конце выполняется проверка через {@code AllureAssert.assertTrue} с выводом подробного сообщения
     * об ошибке в Allure.
     *
     * @param brands список основных брендов, которые должны присутствовать в названии товара
     * @param subbrands список дополнительных моделей/подбрендов, которые также допускаются в названии товара
     * @return текущий экземпляр страницы {@code YandexMarketPage} для поддержки chain-вызовов
     *
     * @author Сергей Лужин
     */
    @Step("Проверяем, что найденные товары соответсвуют фильтрам товаров {brands} и {subbrands}")
    public YandexMarketPage checkThatProductsOnPageBelongTo(List<String> brands, List<String> subbrands) {
        List<String> wrongTitles = new ArrayList<>();
        List<String> combinedBrandsAndSubbrands = new ArrayList<>(brands);
        combinedBrandsAndSubbrands.addAll(subbrands);
        System.out.println(combinedBrandsAndSubbrands);

        for (Product product: context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE)) {
            boolean containsBrand = combinedBrandsAndSubbrands.stream()
                    .map(String::toLowerCase)
                    .anyMatch(brand -> product.getTitle().toLowerCase().contains(brand));

            if (!containsBrand) {
                wrongTitles.add(product.getTitle());
            }
        }

        AllureAssert.assertTrue(wrongTitles.isEmpty(), "Были найдены товары не соответствующие заданным брендам: " + wrongTitles);

        return this;
    }
}

