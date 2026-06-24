import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import ru.praktikum.qa.scooter.pages.PageMainDropDownList;
import ru.praktikum.qa.scooter.pages.PageOrder;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collection;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class Tests {
    private WebDriver driver;
    private PageMainDropDownList pageDropDownList;
    private PageOrder pageOrder;

    // Тестовые данные для параметризации
    private final String name;
    private final String surname;
    private final String address;
    private final String stationName;
    private final String phone;
    private final String date;
    private final String rentPeriod;
    private final String comment;
    private final boolean isBlackColorSelected;
    private final boolean isGreyColorSelected;

    // Настраиваем браузер через системный параметр, по умолчанию chrome +Firefox
    private String browser = System.getProperty("browser", "chrome");

    public Tests(String name, String surname, String address, String stationName,
                 String phone, String date, String rentPeriod, String comment,
                 boolean isBlackColorSelected, boolean isGreyColorSelected) {
        this.name = name;
        this.surname = surname;
        this.address = address;
        this.stationName = stationName;
        this.phone = phone;
        this.date = date;
        this.rentPeriod = rentPeriod;
        this.comment = comment;
        this.isBlackColorSelected = isBlackColorSelected;
        this.isGreyColorSelected = isGreyColorSelected;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                // Набор данных 1
                {"Анна", "Сахно", "Бульвар Рокоссовского, 15", "Сокольники",
                        "+79981212357", "29.06.2026", "сутки", "Оставить у двери", true, false},
                // Набор данных 2
                {"Мария", "Апачи", "Парк культуры, 51", "Парк культуры",
                        "+79981212356", "28.06.2026", "пятеро суток", "Позвонить", false, true}
        });
    }

    @Before
    public void setUp() {
        System.out.println("Запуск браузера: " + browser);
        if (browser.equalsIgnoreCase("chrome")) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else if (browser.equalsIgnoreCase("firefox")) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else {
            throw new IllegalArgumentException("Неподдерживаемый браузер: " + browser);
        }

        driver.get("https://qa-scooter.praktikum-services.ru/");
        driver.manage().window().maximize();

        pageDropDownList = new PageMainDropDownList(driver);
        pageOrder = new PageOrder(driver);
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Тест для выпадающего списка
    @Test
    public void testDropdownInteraction() {

        // Прокрутка к разделу Вопросы о важном
        pageDropDownList.scrollToImportantQuestionsSection();

        // Нажатие на первую стрелочку выпадающего списка
        pageDropDownList.clickFirstDropdownArrow();

        // пауза
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Проверка видимости текста после нажатия
        assertTrue("Текст первого выпадающего списка не отображается после нажатия на стрелочку.",
                pageDropDownList.isFirstDropdownTextVisible());

        // Проверка, что текст не пустой
        String text = pageDropDownList.getFirstDropdownTextContent();
        assertFalse("Текст первого выпадающего списка пуст.", text.isEmpty());

        // Проверка текст содержит ожидаемую информацию
        assertTrue("Текст первого выпадающего списка пуст или не отображается.",
                !text.trim().isEmpty());
    }

    // Тест заказа через верхнюю кнопку с текущим набором данных
    @Test
    public void testOrderTopButton() {
        System.out.println("Начало теста заказа через верхнюю кнопку");
        System.out.println("Используемые данные: " + name + " " + surname);

        // Нажатие кнопки «Заказать» вверху страницы
        pageOrder.clickOrderButtonTop();

        // Заполнение формы заказа
        pageOrder.fillOrderForm(
                name, surname, address, stationName, phone, date, rentPeriod, comment,
                isBlackColorSelected, isGreyColorSelected
        );

        // Подтверждение заказа
        pageOrder.clickConfirmOrderButton();

        // Проверка успешного создания заказа
        boolean isSuccess = pageOrder.isOrderSuccessfullyPlaced();
        assertTrue(
                String.format("Заказ не был успешно создан через верхнюю кнопку. Браузер: %s", browser),
                isSuccess
        );
        System.out.println("Заказ успешно оформлен через верхнюю кнопку");
    }

    // Тест заказа через нижнюю кнопку с текущим набором данных
    @Test
    public void testOrderBottomButton() {
        System.out.println("Начало теста заказа через нижнюю кнопку");
        System.out.println("Используемые данные: " + name + " " + surname);

        // Прокрутить вниз страницы и нажать кнопку Заказать
        pageOrder.scrollToBottomOrderButton();
        pageOrder.clickOrderButtonBottom();

        // Заполнение формы заказа
        pageOrder.fillOrderForm(
                name, surname, address, stationName, phone, date, rentPeriod, comment,
                isBlackColorSelected, isGreyColorSelected
        );

        // Подтверждение заказа
        pageOrder.clickConfirmOrderButton();

        // Проверка успешного создания заказа
        boolean isSuccess = pageOrder.isOrderSuccessfullyPlaced();
        assertTrue(
                String.format("Заказ не был успешно создан через верхнюю кнопку. Браузер: %s", browser),
                isSuccess
        );
        System.out.println("Заказ успешно оформлен через верхнюю кнопку");
    }
}