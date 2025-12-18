package helpers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Класс-поставщик тестовых данных для параметризованных тестов.
 * Содержит набор функций, возвращающих поток аргументов для тестов.
 *
 * @author Сергей Лужин
 */
public class DataProvider {
    public static Stream<Arguments> providerYMtestCatalog(){
        return Stream.of(
                Arguments.of(
                        "Электроника",           // String category
                        "Мобильные телефоны",               // String subcategory
                        Arrays.asList("Apple"),             // List<String> brands
                        Arrays.asList("iPhone")             // List<String> subbrands
                )
        );
    }
}
