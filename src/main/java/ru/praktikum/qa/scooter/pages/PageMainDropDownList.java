package ru.praktikum.qa.scooter.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PageMainDropDownList {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Локаторы для раздела Вопросы о важном
    private static final By IMPORTANT_QUESTIONS_SECTION =
            By.xpath("//div[contains(@class, 'accordion') or contains(@class, 'faq')]");
    // Локатор для кнопки (стрелки) первой
    private static final By FIRST_DROPDOWN_BUTTON = By.xpath("//div[@id='accordion__heading-0']");
    // Локатор для текста первого вопроса
    private static final By FIRST_DROPDOWN_TEXT = By.xpath("//div[@id='accordion__panel-0']");

    public PageMainDropDownList(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Метод для прокрутки к разделу вопросы о важном
    public void scrollToImportantQuestionsSection() {
        WebElement section = driver.findElement(IMPORTANT_QUESTIONS_SECTION);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", section);
        wait.until(ExpectedConditions.visibilityOf(section)); // Убедимся, что раздел виден
    }

    // Метод для клика по первой стрелке
    public void clickFirstDropdownArrow() {
        WebElement dropdownButton = wait.until(ExpectedConditions.elementToBeClickable(FIRST_DROPDOWN_BUTTON));
        dropdownButton.click();
    }

    // Метод для проверки видимости текста первого вопроса
    public boolean isFirstDropdownTextVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_DROPDOWN_TEXT));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Метод для получения текста первого вопроса
    public String getFirstDropdownTextContent() {
        WebElement textElement = wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_DROPDOWN_TEXT));
        return textElement.getText();
    }
}