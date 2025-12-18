package pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import context.Context;
import entities.Product;
import helpers.AllureAssert;
import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static org.openqa.selenium.Keys.*;
import static properties.Properties.testProperties;
import static properties.Properties.xpathProperties;


public class YandexMarketPage extends BasePage {

    /**
     * Коллекция товаров, отображённых на текущей странице.
     * Заполняется на основе найденных карточек товаров.
     */
    public List<Product> productsOnPage;

    /**
     * Нажимает кнопку каталога.
     *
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
     * @author Сергей Лужин
     */
    @Step("Выбираем бренды {brands} в фильтрах")
    public YandexMarketPage setFilterBrands(List<String> brands) {
        for (String brand : brands) {
            //SelenideElement oldElement = $$x(xpathProperties.ymCardsOnAllPagesXpath()).get(0);
            String xpath = xpathProperties.ymFilterBrandXpath().replace("*brand*", brand);
            $x(xpath).click();
            //oldElement.shouldNotBe(Condition.visible);
        }
        return this;
    }

    /**
     * Последовательно прокручивает страницу вниз и собирает все товары,
     * добавляя их в список {@code productsOnPage}, пока не будет достигнут конец страницы.
     *
     * @author Сергей Лужин
     */
    @Step("Получаем все товары на странице")
    public YandexMarketPage scrollToBottomAndCollectAllProducts() {
        int currentIndex;
        context.put(Context.PRODUCTS_ON_PAGE, new ArrayList<Product>());

        while (true) {
            currentIndex = context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE).size();

            ElementsCollection loadedProductElements = $$x(xpathProperties.ymCardsOnAllPagesXpath());

            if (currentIndex < loadedProductElements.size()) {
                SelenideElement targetElement = loadedProductElements.get(currentIndex);
                if (!targetElement.$x(xpathProperties.ymCardHrefAddonXpath()).getAttribute("href").isEmpty() &&
                        targetElement.isEnabled() &&
                        targetElement.isDisplayed()) {
                    /*new Actions(driver)
                            .sendKeys(DOWN)
                            .moveToElement(loadedProductElements.get(currentIndex).findElement(By.xpath(xpathProperties.ymCardCartButtonAddonXpath())))
                            .perform();*/
                   // targetElement.sendKeys(DOWN);
                    targetElement.scrollTo();
                }

                //Product.saveProductFromElement(targetElement, this);
                context.<ArrayList<Product>>get(Context.PRODUCTS_ON_PAGE).add(
                        new Product(getProductCardTitle(targetElement), getProductCardPrice(targetElement)));
            } else {
                boolean pageWasUpdated = false;
                for (int i = 0; i < 5; i++) {
                    new Actions(getWebDriver())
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

        long end = System.currentTimeMillis() + testProperties.defaultTimeout();

        while (System.currentTimeMillis() < end) {
            /*fluentWait.until(d ->
                    ExpectedConditions.visibilityOf(titleElement)
            );*/

            titleElement.shouldBe(Condition.visible);

            String text = titleElement.getText().trim();

            if (!text.isEmpty()) {
                title = text;
                break;
            }

            sleep(testProperties.defaultTimeoutBeetweenUpdatesMs());
        }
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

        long end = System.currentTimeMillis() + testProperties.defaultTimeout();

        while (System.currentTimeMillis() < end) {
            /*fluentWait.until(d ->
                    ExpectedConditions.visibilityOf(priceElement)
            );*/

            priceElement.shouldBe(Condition.visible);

            String text = priceElement.getText().trim();

            if (!text.isEmpty()) {
                price = Integer.parseInt(text
                        .replaceAll("[\\s\\u00A0\\u2006\\u2007\\u2008\\u2009\\u200A]", "")
                        .replaceAll("\\D", ""));
                break;
            }

            sleep(testProperties.defaultTimeoutBeetweenUpdatesMs());
        }
        return price;
    }

    @Step("Проверяем, что найденные товары соответсвуют фильтрам товаров {brands} и {subbrands}")
    public YandexMarketPage checkThatProductsOnPageBelongTo(List<String> brands, List<String> subbrands) {
        //List<String> productTitlesOnPage = getAllProductTitles();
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

