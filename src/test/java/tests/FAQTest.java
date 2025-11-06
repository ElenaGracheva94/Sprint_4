package tests;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import pages.MainPage;
import static org.junit.Assert.assertTrue;

public class FAQTest {

    private WebDriver driver;
    private MainPage mainPage;

    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        mainPage = new MainPage(driver);
        mainPage.open();
        mainPage.acceptCookies();

        // Пауза для полной загрузки страницы
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void testFAQAccordionFunctionality() {
        // Ожидаемые ответы на вопросы
        String[] expectedAnswers = {
                "Сутки — 400 рублей. Оплата курьеру — наличными или картой.",
                "Пока что у нас так: один заказ — один самокат.",
                "Допустим, вы оформляете заказ на 8 мая.",
                "Только начиная с завтрашнего дня.",
                "Пока что нет! Но если что-то срочное — всегда можно позвонить в поддержку по красивому номеру 1010.",
                "Самокат приезжает к вам с полной зарядкой.",
                "Да, пока самокат не привезли.",
                "Да, обязательно. Всем самокатов!"
        };

        // Проверка всех вопросов
        for (int i = 0; i < 8; i++) {
            mainPage.clickQuestion(i);
            assertTrue("Ответ для вопроса " + (i + 1) + " не отображается после клика",
                    mainPage.isAnswerDisplayed(i));

            String actualAnswer = mainPage.getAnswerText(i);
            assertTrue("Ответ для вопроса " + (i + 1) + " не содержит ожидаемый текст",
                    actualAnswer.contains(expectedAnswers[i]));
        }
    }

    @After
    public void tearDown() {
        driver.quit();
    }
}
