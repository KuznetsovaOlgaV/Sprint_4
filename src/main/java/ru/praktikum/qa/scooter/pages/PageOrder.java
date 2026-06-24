package ru.praktikum.qa.scooter.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PageOrder {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Локаторы для формы заказа
    private static final By NAME_FIELD_LOCATOR = By.xpath("//input[@placeholder='* Имя']");
    private static final By SURNAME_FIELD_LOCATOR = By.xpath("//input[@placeholder='* Фамилия']");
    private static final By ADDRESS_FIELD_LOCATOR = By.xpath("//input[@placeholder='* Адрес: куда привезти заказ']");
    private static final By METRO_STATION_INPUT_LOCATOR =
            By.cssSelector("input[placeholder*='Станция метро']");
    private static final By PHONE_FIELD_LOCATOR = By.xpath("//input[@placeholder='* Телефон: на него позвонит курьер']");
    private static final By DATE_FIELD_LOCATOR = By.xpath("//input[@placeholder='* Когда привезти самокат']");
    private static final By RENT_PERIOD_DROPDOWN_BUTTON = By.className("Dropdown-placeholder");
    private static final String RENT_PERIOD = "//div[contains(@class, 'Dropdown-menu')]//div[text()='%s']";
    private static final By COMMENT_FIELD_LOCATOR = By.xpath("//input[@placeholder='Комментарий для курьера']");

    // Локаторы для выбора цвета
    private static final By COLOR_BLACK_CHECKBOX = By.id("black");
    private static final By COLOR_GREY_CHECKBOX = By.id("grey");

    // Локаторы кнопок
    private static final By NEXT_BUTTON_LOCATOR = By.xpath("//button[contains(text(), 'Далее')]");
    private By orderButtonTopLocator = By.cssSelector("div.Header_Nav__AGCXC > button.Button_Button__ra12g");
    private static final By ORDER_BUTTON_BOTTOM_LOCATOR =
            By.cssSelector(".Home_FinishButton__1_cWm button");

    private static final By ORDER_CONFIRMATION_BUTTON =
            By.xpath("//button[contains(@class, 'Button_Middle') and contains(text(), 'Заказать')]");
    private static final By SUBMIT_ORDER_CONFIRMATION_BUTTON =
            By.xpath("//button[contains(@class, 'Button_Middle') and contains(text(), 'Да')]");
    private static final By ORDER_SUCCESS_MESSAGE_LOCATOR = By.xpath("//div[text()='Заказ оформлен']");

    // Методы для заполнения формы
    public void fillName(String name) {
        WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(NAME_FIELD_LOCATOR));
        nameField.sendKeys(name);
    }

    public void fillSurname(String surname) {
        WebElement surnameField = wait.until(ExpectedConditions.visibilityOfElementLocated(SURNAME_FIELD_LOCATOR));
        surnameField.sendKeys(surname);
    }

    public void fillAddress(String address) {
        WebElement addressField = wait.until(ExpectedConditions.visibilityOfElementLocated(ADDRESS_FIELD_LOCATOR));
        addressField.sendKeys(address);
    }

    public void fillAndSelectMetroStation(String stationName) {
        System.out.println("Выбор станции метро: " + stationName);

        // Находим поле ввода и очищаем его
        WebElement metroInput = wait.until(ExpectedConditions.elementToBeClickable(METRO_STATION_INPUT_LOCATOR));
        metroInput.clear();

        // поле очищено
        if (!metroInput.getAttribute("value").isEmpty()) {
            metroInput.sendKeys(Keys.CONTROL + "a");
            metroInput.sendKeys(Keys.DELETE);
        }

        // название станции в поле поиска
        metroInput.sendKeys(stationName);
        System.out.println("Название станции введено в поле поиска: " + stationName);

        // появление списка
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(METRO_STATION_INPUT_LOCATOR));
            System.out.println("Выпадающий список опций появился.");
        } catch (TimeoutException e) {
            throw new RuntimeException("Выпадающий список станций не появился после ввода текста", e);
        }

        // Находим элемент станции в выпадающем списке
        By stationOptionLocator = By.xpath(String.format("//div[contains(text(), '%s')]", stationName));
        WebElement stationElement;
        try {
            stationElement = wait.until(ExpectedConditions.elementToBeClickable(stationOptionLocator));
        } catch (TimeoutException e) {
            List<WebElement> availableOptions = driver.findElements(By.cssSelector(".select-search-option"));
            for (WebElement option : availableOptions) {
            }
            throw new RuntimeException(
                    String.format("Станция '%s' не найдена в списке", stationName), e);
        }

        // Прокручиваем к элементу
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'end', inline: 'start'});",
                stationElement
        );

        // Сдвигаем окно на 20 пикселей вниз (чтобы сместить ниже нижней границы)
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 20)");

        // Кликаем по элементу через JavaScript
        try {
            stationElement.click();
        } catch (Exception clickException) {
            System.out.println("Стандартный клик не сработал, пробуем через JavaScript...");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", stationElement);
        }
    }

    public void fillPhone(String phone) {
        WebElement phoneField = wait.until(ExpectedConditions.visibilityOfElementLocated(PHONE_FIELD_LOCATOR));
        phoneField.sendKeys(phone);
    }

    public void fillDate(String date) {
        WebElement dateField = wait.until(ExpectedConditions.visibilityOfElementLocated(DATE_FIELD_LOCATOR));
        dateField.sendKeys(date);
        // нажимаем Enter, чтобы закрыть календарь, если он открылся
        dateField.sendKeys(Keys.ENTER);
    }

    // Метод для выбора срока аренды
    public void selectRentPeriod(String period) {
        System.out.println("Выбор срока аренды: " + period);

        // Находим и кликаем на список
        WebElement dropdownButton = wait.until(
                (ExpectedConditions.elementToBeClickable(RENT_PERIOD_DROPDOWN_BUTTON)));
        dropdownButton.click();
        System.out.println("Выпадающий список сроков аренды открыт.");

        // появление списка
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(RENT_PERIOD_DROPDOWN_BUTTON));
            System.out.println("Список сроков аренды загружен.");
        } catch (TimeoutException e) {
            throw new RuntimeException("Выпадающий список сроков аренды не появился после клика", e);
        }

        // нужный срок аренды в списке
        By periodOptionLocator = By.xpath(String.format(RENT_PERIOD, period));
        WebElement periodOption;
        try {

            periodOption = wait.until(ExpectedConditions.elementToBeClickable(periodOptionLocator));
        } catch (TimeoutException e) {
            List<WebElement> availableOptions = driver.findElements(By.cssSelector(".rent-period-option"));
            for (WebElement option : availableOptions) {
            }
            throw new RuntimeException(
                    (String.format("Срок аренды '%s' не найден в выпадающем списке", period)), e);
        }

        // Прокручиваем к элементу, выравнивая по центру
        ((JavascriptExecutor) driver).executeScript(
                ("arguments[0].scrollIntoView({block: 'center', inline: 'start'});"),
                periodOption);

        // Кликаем по элементу через JavaScript
        try {
            periodOption.click();
            System.out.println("Срок аренды '" + period + "' выбран из списка.");
        } catch (Exception clickException) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", periodOption);
        }
    }

    public void fillComment(String comment) {
        WebElement commentField = wait.until(ExpectedConditions.visibilityOfElementLocated(COMMENT_FIELD_LOCATOR));
        commentField.sendKeys(comment);
    }

    // Метод для выбора цвета (черный)
    public void chooseBlackColor() {
        WebElement colorCheckbox = wait.until(ExpectedConditions.elementToBeClickable(COLOR_BLACK_CHECKBOX));
        // Проверяем, выбран ли цвет
        if (!colorCheckbox.isSelected()) {
            colorCheckbox.click();
        }
    }

    // Метод для выбора цвета (серый)
    public void chooseGreyColor() {
        WebElement colorCheckbox = wait.until(ExpectedConditions.elementToBeClickable(COLOR_GREY_CHECKBOX));
        // Проверяем, выбран ли цвет
        if (!colorCheckbox.isSelected()) {
            colorCheckbox.click();
        }
    }

    public PageOrder(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    public void clickOrderButtonTop() {
        System.out.println("Кликнуть верхнюю кнопку 'Заказать'");
        try {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(orderButtonTopLocator));
            button.click();
            System.out.println("Верхняя кнопка 'Заказать' нажата.");
        } catch (TimeoutException e) {
            System.err.println("Ошибка: Верхняя кнопка 'Заказать' не найдена или не кликабельна. Локатор: " + orderButtonTopLocator);
            throw e;
        }
    }

    public void scrollToBottomOrderButton() {
        WebElement button = wait.until(
                ExpectedConditions.presenceOfElementLocated(ORDER_BUTTON_BOTTOM_LOCATOR)
        );

        try {
            // Прокручиваем
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                    button
            );

            // ждем элемент
            wait.until(ExpectedConditions.visibilityOf(button));
        } catch (TimeoutException e) {
            System.err.println("Элемент не стал видимым после прокрутки. Возможно, он перекрыт другим слоем.");
            throw e;
        }
    }

    public void clickOrderButtonBottom() {
        System.out.println("Кликнуть нижнюю кнопку 'Заказать'");
        try {
            // Сначала прокручиваем к элементу
            scrollToBottomOrderButton();
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(ORDER_BUTTON_BOTTOM_LOCATOR));
            button.click();
            System.out.println("Нижняя кнопка 'Заказать' нажата.");
        } catch (TimeoutException e) {
            System.err.println("Ошибка: Нижняя кнопка 'Заказать' не найдена или не кликабельна. Локатор: " + ORDER_BUTTON_BOTTOM_LOCATOR);
            throw e;
        }
    }

    public void clickNextButton() {
        System.out.println("нажать кнопку 'Далее'");
        try {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(NEXT_BUTTON_LOCATOR));
            button.click();
        } catch (TimeoutException e) {
            System.err.println("Ошибка: кнопка 'Далее' не найдена или не кликабельна. Локатор: " + NEXT_BUTTON_LOCATOR);
            throw e;
        }
    }

    // Методы заполнения формы
    public void fillOrderForm(String name, String surname, String address, String stationName, String phone, String date, String rentPeriod, String comment, boolean isBlackColorSelected, boolean isGreyColorSelected) {
        fillName(name);
        fillSurname(surname);
        fillAddress(address);
        fillAndSelectMetroStation(stationName);
        fillPhone(phone);
        clickNextButton();
        fillDate(date);
        selectRentPeriod(rentPeriod);
        // выбираем цвет
        if (isBlackColorSelected) {
            chooseBlackColor(); // Кликнет только если передали true
        }

        if (isGreyColorSelected) {
            chooseGreyColor(); // Кликнет только если передали true
        }
        fillComment(comment);
    }

    public void clickConfirmOrderButton() {
        WebElement confirmButton = wait.until(ExpectedConditions.elementToBeClickable(ORDER_CONFIRMATION_BUTTON));
        confirmButton.click();
        WebElement submitConfirmButton = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_ORDER_CONFIRMATION_BUTTON));
        submitConfirmButton.click();
    }

    public boolean isOrderSuccessfullyPlaced() {
        try {
            WebElement successMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(ORDER_SUCCESS_MESSAGE_LOCATOR));
            return successMessage.isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            System.err.println("Сообщение об успешном заказе не найдено: " + e.getMessage());
            return false;
        }
    }
}