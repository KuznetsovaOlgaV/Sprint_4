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

    public PageMainDropDownList(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // Метод для прокрутки к разделу вопросы о важном
    public void scrollToImportantQuestionsSection() {
        WebElement section = driver.findElement(IMPORTANT_QUESTIONS_SECTION);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", section);
        wait.until(ExpectedConditions.visibilityOf(section)); // Убедимся, что раздел виден
    }

    // Метод для клика по стрелке
    public void clickDropdownByNumber(int number) {
        String locator = "#accordion__heading-" + number;
        By by = By.cssSelector(locator);
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(by));
        button.click();
    }

    public String getTextOfDropdownByNumber(int number) {
        String AccordionPanelLocator = "#accordion__panel-" + number;
        By byPanel = By.cssSelector(AccordionPanelLocator);

        String text = wait.until(driver -> {
            WebElement panel = driver.findElement(byPanel);
            String currentText = panel.getText();
            return (currentText != null && !currentText.trim().isEmpty()) ? currentText : null;
        });

        if (text == null) {
            throw new IllegalStateException(
                    "Не удалось получить текст'" + AccordionPanelLocator + "'"
            );
        }
        return text;
    }
}
