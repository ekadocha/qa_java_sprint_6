package ru.praktikum_services.qa_scooter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import ru.praktikum_services.qa_scooter.extension.BrowserExtension;
import ru.praktikum_services.qa_scooter.pom.MainPage;
import ru.praktikum_services.qa_scooter.pom.OrderForm;
import ru.praktikum_services.qa_scooter.steps.Steps;
import ru.praktikum_services.qa_scooter.utils.Utils;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MakeOrderTests {

    @RegisterExtension
    public BrowserExtension browserExtension = new BrowserExtension();

    @ParameterizedTest
    @MethodSource("formData")
    public void testMakeOrder(By orderButton, String firstName, String secondName, String location, String phoneNumber) {

        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(orderButton)
                // заполнение первой формы заказа
                .inputTextField(orderForm.getFirstName(), firstName)
                .inputTextField(orderForm.getSecondName(), secondName)
                .inputTextField(orderForm.getLocation(), location)
                .click(orderForm.getMetroStation())
                .clickFirstChild(orderForm.getMetroStationList())
                .inputTextField(orderForm.getPhoneNumber(), phoneNumber)
                .click(orderForm.getButtonNext())
                // заполнение второй формы заказа
                .click(orderForm.getOrderDate())
                .click(orderForm.getTodayDateInDatepicker())
                .click(orderForm.getRentInterval())
                .clickFirstChild(orderForm.getIntervalList())
                .click(orderForm.getButtonMakeOrderForm())
                .click(orderForm.getButtonApprove());

        assertTrue(steps.isShown(orderForm.getOrderIsDone()), "Заказ не удалось оформить");

    }

    private static Stream<Arguments> formData() {
        MainPage mainPage = new MainPage();
        return Stream.of(
                Arguments.of(mainPage.getButtonMakeOrderBody(),"Павел", "Астахов", "Москва", Utils.randomPhoneNumber()),
                Arguments.of(mainPage.getButtonMakeOrderHeader(), "Валентина", "Толкунова", "Воронеж", Utils.randomPhoneNumber())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "123", "ABCDE", "э"}) // вторая строка из пробелов находит баг - три пробела считаются валидным именем
    public void testFirstNameValidationText(String firstName) {
        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderBody())
                .inputTextField(orderForm.getFirstName(), firstName)
                .click(orderForm.getSecondName());

        assertTrue(steps.assertEqualsStrings("Введите корректное имя", orderForm.getFirstNameValidationText()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "123", "ABCDE", "э"})
    public void testSecondNameValidationText(String secondName) {
        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderBody())
                .inputTextField(orderForm.getSecondName(), secondName)
                .click(orderForm.getFirstName());

        assertTrue(steps.assertEqualsStrings("Введите корректную фамилию", orderForm.getSecondNameValidationText()));
    }

    @Test // Тест находит баг, т.к. нет валидации на пустое обязательное поле Адреса
    public void testLocationValidationText() {
        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderHeader())
                .inputTextField(orderForm.getFirstName(), Utils.randomRusString())
                .inputTextField(orderForm.getSecondName(), Utils.randomRusString())
                .inputTextField(orderForm.getLocation(), "")
                .click(orderForm.getMetroStation())
                .clickFirstChild(orderForm.getMetroStationList())
                .inputTextField(orderForm.getPhoneNumber(), Utils.randomPhoneNumber())
                .click(orderForm.getButtonNext());

        assertTrue(steps.assertEqualsStrings("Введите корректный адрес", orderForm.getLocationValidationText())); // Текст валидации предположительный, т.к. валидация этого поля не работает
    }

    // тесты на вторую форму заказа пропущены, т.к. у полей нет текста валидации. тесты будут аналогичными тесту выше: первую форму заполнить рандомными значениями, на второй форме оставить пустым тестируемое поле, проверить валидацию при попытке нажать "Заказать"

    @Test
    public void testMetroStationValidationText() {
        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderHeader())
                .inputTextField(orderForm.getFirstName(), Utils.randomRusString())
                .inputTextField(orderForm.getSecondName(), Utils.randomRusString())
                .inputTextField(orderForm.getLocation(), Utils.randomRusString())
                .inputTextField(orderForm.getPhoneNumber(), Utils.randomPhoneNumber())
                .click(orderForm.getButtonNext());

        assertTrue(steps.assertEqualsStrings("Выберите станцию", orderForm.getMetroStationValidationText()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "123", "ээээээээээ", "01231231212", "8901234567", "890123456789", "8-999-999-12-12", "89ABCDEFGHJK"})
    // строка 890123456789 находит баг - в ней 11 цифр, а валидный номер состоит из 10 цифр
    // строка 01231231212 находит баг - нет проверки, какая цифра номера первая. для номеров РФ должны быть допустимыми только 7 и 8
    public void testPhoneNumberValidationText(String phone) {
        MainPage mainPage = new MainPage();
        OrderForm orderForm = new OrderForm();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderBody())
                .inputTextField(orderForm.getPhoneNumber(), phone)
                .click(orderForm.getFirstName());

        assertTrue(steps.assertEqualsStrings("Введите корректный номер", orderForm.getPhoneNumberValidationText()));
    }
}
