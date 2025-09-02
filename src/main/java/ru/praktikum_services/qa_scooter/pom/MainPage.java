package ru.praktikum_services.qa_scooter.pom;

import org.openqa.selenium.By;

public class MainPage {

    private final String url = "https://qa-scooter.praktikum-services.ru/";

    // Первая стрелка в разделе "Вопросы о важном"
    private final By firstChevron = By.id("accordion__heading-0");
    // Первый ответ в разделе "Вопросы о важном"
    private final By firstAnswer = By.id("accordion__panel-0");

    // Первая кнопка "Заказать" - в шапке сайта
    private final By buttonMakeOrderHeader = By.xpath(".//div[@class='Header_Nav__AGCXC']/button[text()='Заказать']");
    // Вторая кнопка "Заказать" - после "Как это работает"
    private final By buttonMakeOrderBody = By.xpath(".//div[@class='Home_FinishButton__1_cWm']/button[text()='Заказать']");

    // Лого Самоката
    private final By logoScooter = By.xpath(".//img[@alt='Scooter']/parent::a");
    // Лого Яндекса на странице Самоката
    private final By logoYandex = By.xpath(".//img[@alt='Yandex']/parent::a");

    public String getUrl() {
        return url;
    }

    public By getFirstChevron() {
        return firstChevron;
    }

    public By getFirstAnswer() {
        return firstAnswer;
    }

    public By getButtonMakeOrderHeader() {
        return buttonMakeOrderHeader;
    }

    public By getButtonMakeOrderBody() {
        return buttonMakeOrderBody;
    }

    public By getLogoScooter() {
        return logoScooter;
    }

    public By getLogoYandex() {
        return logoYandex;
    }
}