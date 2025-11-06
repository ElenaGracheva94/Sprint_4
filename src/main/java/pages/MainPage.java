package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class MainPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Главное окно - кнопка принятия куки
    private final By cookieButton = By.id("rcc-confirm-button");

    // Верхняя кнопка заказа
    private final By topOrderButton = By.xpath(".//button[text()='Заказать' and contains(@class, 'Button_Button__ra12g')]");

    // Блок вопросов - шаблоны локаторов
    private final String questionLocator = "accordion__heading-%d";
    private final String answerLocator = "accordion__panel-%d";

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open() {
        driver.get("https://qa-scooter.praktikum-services.ru/");
        wait.until(ExpectedConditions.urlContains("qa-scooter"));
    }

    public void acceptCookies() {
        try {
            WebElement cookieBtn = wait.until(ExpectedConditions.elementToBeClickable(cookieButton));
            cookieBtn.click();
        } catch (Exception e) {
            // Если кнопки куки нет, просто продолжаем
        }
    }

    public void clickTopOrderButton() {
        WebElement topBtn = wait.until(ExpectedConditions.elementToBeClickable(topOrderButton));
        scrollAndClick(topBtn);
    }

    public void clickBottomOrderButton() {
        // Скроллим вниз страницы
        ((JavascriptExecutor)driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");

        // Ждем после скролла
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Находим нижнюю кнопку заказа
        WebElement bottomBtn = findBottomOrderButton();

        if (bottomBtn == null) {
            throw new RuntimeException("Нижняя кнопка заказа не найдена");
        }

        // Дополнительный скролл к кнопке
        ((JavascriptExecutor)driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", bottomBtn);

        // Ждем после скролла
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Клик через JavaScript
        ((JavascriptExecutor)driver).executeScript("arguments[0].click();", bottomBtn);
    }

    private WebElement findBottomOrderButton() {
        // Список возможных локаторов для нижней кнопки заказа
        By[] possibleLocators = {
                // Основной локатор для нижней кнопки
                By.xpath("//div[contains(@class, 'Home_FinishButton')]//button[text()='Заказать']"),
                // Альтернативный локатор через другой контейнер
                By.xpath("//div[contains(@class, 'Home_ThirdPart')]//button[text()='Заказать']"),
                // Локатор для второй кнопки на странице
                By.xpath("(//button[text()='Заказать'])[2]"),
                // Резервный локатор - любая кнопка "Заказать"
                By.xpath("//button[text()='Заказать']")
        };

        // Пробуем каждый локатор
        for (By locator : possibleLocators) {
            try {
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
                return element;
            } catch (Exception e) {
                continue;
            }
        }

        // Резервный поиск среди всех кнопок
        try {
            List<WebElement> allOrderButtons = driver.findElements(By.xpath("//button[text()='Заказать']"));
            if (allOrderButtons.size() >= 2) {
                return allOrderButtons.get(1); // Вторая кнопка - нижняя
            } else if (allOrderButtons.size() == 1) {
                return allOrderButtons.get(0); // Если только одна кнопка
            }
        } catch (Exception e) {
            // Продолжаем выполнение
        }

        return null;
    }

    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor)driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", element);

        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        element.click();
    }

    public void clickQuestion(int questionIndex) {
        By question = By.id(String.format(questionLocator, questionIndex));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(question));
        scrollAndClick(element);
    }

    public String getAnswerText(int questionIndex) {
        By answer = By.id(String.format(answerLocator, questionIndex));
        WebElement answerElement = wait.until(ExpectedConditions.visibilityOfElementLocated(answer));
        return answerElement.getText();
    }

    public boolean isAnswerDisplayed(int questionIndex) {
        By answer = By.id(String.format(answerLocator, questionIndex));
        try {
            WebElement answerElement = wait.until(ExpectedConditions.visibilityOfElementLocated(answer));
            return answerElement.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}