import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import ru.praktikum.qa.scooter.pages.PageMainDropDownList;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import static org.junit.Assert.*;

@RunWith(Parameterized.class)
public class TestPageMainDropDownList {
    private WebDriver driver;
    private PageMainDropDownList pageDropDownList;

    private final int dropDownByNumber;
    private final String expectedTextPart;

    public TestPageMainDropDownList(int dropDownByNumber, String expectedTextPart) {
        this.dropDownByNumber = dropDownByNumber;
        this.expectedTextPart = expectedTextPart;
    }

    @Parameters()
    public static Collection<Object[]> parameters() {
        return Arrays.asList(new Object[][]{
                // Номер 0: Сколько это стоит? И как оплатить?
                {0, "Сутки — 400 рублей. Оплата курьеру — наличными или картой."},
                // Номер 1: Хочу сразу несколько самокатов! Так можно?
                {1, "Пока что у нас так: один заказ — один самокат. Если хотите покататься с друзьями, можете просто сделать несколько заказов — один за другим."},
                // Номер 2: Как рассчитывается время аренды?
                {2, "Допустим, вы оформляете заказ на 8 мая. Мы привозим самокат 8 мая в течение дня. Отсчёт времени аренды начинается с момента, когда вы оплатите заказ курьеру. Если мы привезли самокат 8 мая в 20:30, суточная аренда закончится 9 мая в 20:30."},
                // Номер 3: Можно ли заказать самокат прямо на сегодня?
                {3, "Только начиная с завтрашнего дня. Но скоро станем расторопнее."},
                // Номер 4: Можно ли продлить заказ или вернуть самокат раньше?
                {4, "Пока что нет! Но если что-то срочное — всегда можно позвонить в поддержку по красивому номеру 1010."},
                // Номер 5: Вы привозите зарядку вместе с самокатом?
                {5, "Самокат приезжает к вам с полной зарядкой. Этого хватает на восемь суток — даже если будете кататься без передышек и во сне. Зарядка не понадобится."},
                // Номер 6: Можно ли отменить заказ?
                {6, "Да, пока самокат не привезли. Штрафа не будет, объяснительной записки тоже не попросим. Все же свои."},
                // Номер 7: Я жизу за МКАДом, привезёте?
                {7, "Да, обязательно. Всем самокатов! И Москве, и Московской области."}
        });
    }

    // Настраиваем браузер через системный параметр, по умолчанию chrome +firefox
    private String browser = System.getProperty("browser", "chrome");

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
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("https://qa-scooter.praktikum-services.ru/");
        driver.manage().window().maximize();

        pageDropDownList = new PageMainDropDownList(driver);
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

        // нажали на нужный номер вопроса
        pageDropDownList.clickDropdownByNumber(dropDownByNumber);
        String text = pageDropDownList.getTextOfDropdownByNumber(dropDownByNumber);

        // Проверка текст содержит ожидаемую информацию
        assertTrue("Текст вопроса в списке найден '" + expectedTextPart + "' и совпадает с ' " + text + "'",
                text.contains(expectedTextPart)
        );
    }
}
