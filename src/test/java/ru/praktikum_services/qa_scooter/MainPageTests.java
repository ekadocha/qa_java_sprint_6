package ru.praktikum_services.qa_scooter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import ru.praktikum_services.qa_scooter.extension.BrowserExtension;
import ru.praktikum_services.qa_scooter.pom.MainPage;
import ru.praktikum_services.qa_scooter.steps.Steps;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainPageTests {

    @RegisterExtension
    public BrowserExtension browserExtension = new BrowserExtension();

    @Test
    public void testFirstFAQAnswer() {

        MainPage mainPage = new MainPage();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getFirstChevron());

        assertTrue(steps.assertEqualsStrings("Сутки — 400 рублей. Оплата курьеру — наличными или картой.", mainPage.getFirstAnswer()), "Ответом на вопрос FAQ 'Сколько это стоит? И как оплатить?' должен быть 'Сутки — 400 рублей. Оплата курьеру — наличными или картой.'");
    }

    @Test
    public void testScooterLogoRedirectsToMainPage() {

        MainPage mainPage = new MainPage();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getButtonMakeOrderHeader()) // переход на страницу заказа, чтобы не проверять переход на корневую страницу, находясь на корневой странице
                .click(mainPage.getLogoScooter());

        assertTrue(steps.assertEqualsStrings("https://qa-scooter.praktikum-services.ru/", steps.getCurrentUrl()), "Переход произошел на " + steps.getCurrentUrl() + ", а ожидался переход на корневую страницу");
    }

    @Test // тест почему-то нестабильный
    public void testYandexLogoRedirectsToYandexPage() {

        MainPage mainPage = new MainPage();
        Steps steps = new Steps(browserExtension.getWebDriver());

        steps.open(mainPage.getUrl())
                .click(mainPage.getLogoYandex())
                .switchToWindow(1);

        assertTrue(steps.assertEqualsStrings("https://dzen.ru/?yredirect=true", steps.getCurrentUrl()), "Переход произошел на " + steps.getCurrentUrl() + ", а ожидалось на https://dzen.ru/?yredirect=true");
    }
}
