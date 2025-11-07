package tests;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import pages.MainPage;
import pages.OrderPage;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.assertTrue;

@RunWith(Parameterized.class)
public class OrderTest extends BaseTest {

    private MainPage mainPage;
    private OrderPage orderPage;

    // Параметры для теста - два набора данных
    private final String name;
    private final String surname;
    private final String address;
    private final String metro;
    private final String phone;
    private final String date;
    private final String rentalPeriod;
    private final String color;
    private final String comment;
    private final boolean useTopButton;

    public OrderTest(String name, String surname, String address, String metro,
                     String phone, String date, String rentalPeriod, String color,
                     String comment, boolean useTopButton) {
        this.name = name;
        this.surname = surname;
        this.address = address;
        this.metro = metro;
        this.phone = phone;
        this.date = date;
        this.rentalPeriod = rentalPeriod;
        this.color = color;
        this.comment = comment;
        this.useTopButton = useTopButton;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                // Первый набор: верхняя кнопка
                {"Елена", "Грачева", "ул. Победы 26", "Университет",
                        "+79991231213", "22.11.2025", "трое суток", "серая безысходность", "", true},

                // Второй набор: нижняя кнопка
                {"Дмитрий", "Ванин", "ул. Советская 48", "Лубянка",
                        "+79693211312", "17.11.2025", "двое суток", "черный жемчуг", "Осторожно, собака!", false}
        });
    }

    @Before
    public void setUp() {
        super.setUp();
        mainPage = new MainPage(driver);
        orderPage = new OrderPage(driver);

        mainPage.open();
        mainPage.acceptCookies();
    }

    @Test
    public void testOrderScooter() {
        // Выбор точки входа - проверяем обе кнопки заказа
        if (useTopButton) {
            mainPage.clickTopOrderButton();
        } else {
            mainPage.clickBottomOrderButton();
        }

        // Заполнение первой страницы заказа
        orderPage.fillFirstPage(name, surname, address, metro, phone);

        // Заполнение второй страницы заказа
        orderPage.fillSecondPage(date, rentalPeriod, color, comment);
        orderPage.confirmOrder();

        // Проверка успешного оформления заказа
        assertTrue("Заказ не был оформлен успешно", orderPage.isOrderSuccess());
    }
}
