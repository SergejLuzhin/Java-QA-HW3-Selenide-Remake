package ru.yandexmarket;

import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pages.YandexMarketPage;

import java.util.List;

import static com.codeborne.selenide.Selenide.open;
import static properties.Properties.testProperties;

/**
 * Класс автотестов для проверки каталога Яндекс Маркета с использованием Selenide.
 * <p>
 * Тесты проверяют корректность работы каталога:
 * переход по категориям и подкатегориям,
 * применение фильтров по брендам
 * и валидацию отображаемых товаров.
 * <p>
 * Реализован подход с использованием Page Object Selenide,
 * что позволяет выстраивать сценарий теста в виде цепочки вызовов.
 *
 * @author Сергей Лужин
 */
public class Tests extends BaseTests{


    /**
     * Проверяет работу каталога Яндекс Маркета по заданным параметрам.
     * <p>
     * Алгоритм теста:
     * открытие главной страницы Яндекс Маркета,
     * переход в каталог,
     * выбор категории и подкатегории,
     * установка фильтров по брендам,
     * сбор товаров на странице
     * и проверка, что все найденные товары соответствуют заданным брендам и моделям.
     *
     * @param category    категория каталога
     * @param subcategory подкатегория каталога
     * @param brands      список основных брендов для фильтрации
     * @param subbrands   список дополнительных моделей (подбрендов), допустимых в названии товаров
     *
     * @author Сергей Лужин
     */
    @Feature("Проверка каталога яндекс маркета")
    @DisplayName("Проверка каталога по заданным параметрам: ")
    @ParameterizedTest(name = "{displayName}: {arguments}")
    @MethodSource("helpers.DataProvider#providerYMtestCatalog")
    public void checkYandexMarketCatalogSearch(String category, String subcategory, List<String> brands, List<String> subbrands) {
        open(testProperties.yandexMarketUrl(), YandexMarketPage.class)
                .openCatalog()
                .chooseCategory(category)
                .chooseSubcategory(subcategory)
                .setFilterBrands(brands)
                .getProductsOnPage()
                .checkThatProductsOnPageBelongTo(brands, subbrands);
    }
}
