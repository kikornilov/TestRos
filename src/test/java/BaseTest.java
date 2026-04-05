import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.ex.ElementNotFound;
import com.codeborne.selenide.ex.ElementShould;
import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import java.net.URL;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.remote.DesiredCapabilities;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;


/*
Базовый класс в который выделил подключение к мобилке и методы для VkTest
и AlchemyTest

closeAd() - требует более эффективного решения
 */

public class BaseTest {

    protected AndroidDriver driver;
    protected String getAppPackage() {
        return null;
    }
    protected String getAppActivity() {
        return null;
    }

    @BeforeEach
    void setUp() throws Exception {
        startDriver(getAppPackage(), getAppActivity());
    }

    protected void startDriver(String appPackage, String appActivity) throws Exception {
        DesiredCapabilities caps = new DesiredCapabilities();

        caps.setCapability("platformName", "Android");
        caps.setCapability("deviceName", "RZ8NB10P8BF");
        caps.setCapability("automationName", "UiAutomator2");
        caps.setCapability("appPackage", appPackage);
        caps.setCapability("appActivity", appActivity);
        caps.setCapability("appWaitActivity", "*");
        caps.setCapability("noReset", true);

        driver = new AndroidDriver(
                new URL("http://127.0.0.1:4723"),
                caps
        );
        WebDriverRunner.setWebDriver(driver);
    }

    public void skipAuthorizationIfPresent() {
        try {
            // Ждём до 15 секунд появления кнопки
            SelenideElement skipButton = $(By.xpath("//*[@text='Skip']"))
                    .shouldBe(visible, Duration.ofSeconds(15));
            if (skipButton.isDisplayed()) {
                skipButton.click();
                System.out.println("Кнопка Skip нажата");
            }
        } catch (com.codeborne.selenide.ex.ElementNotFound e) {
            // Кнопка не появилась → пропускаем
            System.out.println("Кнопка Skip не найдена, возможно пользователь уже авторизован");
        }
    }

    // Метод закрытия рекламы
    public void closeAd() {
        System.out.println("Пробуем закрыть рекламу...");

        boolean adFound = true; // флаг, есть ли реклама
        while (adFound) {
            adFound = false; // по умолчанию считаем, что рекламы нет
            boolean flagSkipButton = false;
            // Попробуем кнопку "Skip"
            try {
                SelenideElement skipButton = $x("//*[contains(translate(@text,'SKIP','skip'),'skip')" +
                        "or contains(translate(@resource-id,'SKIP','skip'),'skip')" +
                        "or contains(translate(@content-desc,'SKIP','skip'),'skip')]");
                skipButton.shouldBe(visible, Duration.ofSeconds(40));
                skipButton.click();
                System.out.println("Реклама скипнута кнопкой 'Skip'.");
                adFound = true; // реклама была, цикл повторится
                flagSkipButton = true;
            } catch (ElementNotFound | ElementShould e) {
                // Skip не найден — ничего не делаем
                System.out.println("Кнопка 'Skip' не найдена.");
            }

            for (int pageIndex = 1; pageIndex <= 3; pageIndex++) {
                try {
                    // Формируем универсальный XPath для кнопки "X" на разных страницах
                    String xpath = String.format(
                            "//android.widget.RelativeLayout[@content-desc='pageIndex: %d']/android.widget.FrameLayout/android.widget.FrameLayout/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[1]/android.view.ViewGroup[2]/android.view.ViewGroup[2]/android.widget.ImageView",
                            pageIndex
                    );
                    SelenideElement closeButton = $x(xpath);
                    closeButton.shouldBe(visible, Duration.ofSeconds(5));
                    closeButton.click();
                    System.out.println("Реклама закрыта 'X' на странице " + pageIndex + ".");
                    adFound = true; // реклама была, цикл повторится
                } catch (ElementNotFound | ElementShould e) {
                    // Кнопка 'X' не найдена на текущей странице, продолжаем искать на других
                    System.out.println("Кнопка 'Х' не найдена на странице " + pageIndex + ".");
                }
            }

            try {
                SelenideElement skipButton = $x("//android.widget.RelativeLayout[@content-desc='pageIndex: 3']/android.widget.FrameLayout/android.widget.FrameLayout/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]/android.widget.ImageView");
                skipButton.shouldBe(visible, Duration.ofSeconds(5));
                skipButton.click();
                System.out.println("Реклама закрыта 'X'.");
                adFound = true; // реклама была, цикл повторится
            } catch (ElementNotFound | ElementShould e) {
                // Х не найден — ничего не делаем
                System.out.println("Кнопка 'Х' не найдена.");
            }

            // Попробуем еще раз найти кнопку "Skip"
            if (!flagSkipButton){
                try {
                    SelenideElement skipButton = $x("//*[contains(translate(@text,'SKIP','skip'),'skip')" +
                            "or contains(translate(@resource-id,'SKIP','skip'),'skip')" +
                            "or contains(translate(@content-desc,'SKIP','skip'),'skip')]");
                    skipButton.shouldBe(visible, Duration.ofSeconds(7))
                            .shouldBe(Condition.enabled, Duration.ofSeconds(7))
                            .shouldBe(Condition.clickable, Duration.ofSeconds(7))
                            .click();
                    System.out.println("Реклама скипнута кнопкой 'Skip'.");
                    adFound = true; // реклама была, цикл повторится
                    flagSkipButton = true;
                } catch (ElementNotFound | ElementShould e) {
                    // Skip не найден — ничего не делаем
                    System.out.println("Кнопка 'Skip' не найдена.");
                }
            }

            // Попробуем кнопку "X"
            boolean xFlagButton = false;
            try {
                SelenideElement closeTextButton = $x("//*[contains(translate(@resource-id,'CLOSE','close'),'close')" +
                        "or contains(translate(@content-desc,'CLOSE','close'),'close')]");
                closeTextButton.shouldBe(visible, Duration.ofSeconds(5));
                closeTextButton.click();
                System.out.println("Реклама закрыта кнопкой 'X'.");
                xFlagButton = true;
                adFound = true; // реклама была, цикл повторится
            } catch (ElementNotFound | ElementShould e) {
                // X не найден — ничего не делаем
                System.out.println("Кнопка 'Х' не найдена.");
            }
            if (xFlagButton){
                try {
                    SelenideElement closeTextButton = $x("//*[contains(translate(@resource-id,'CLOSE','close'),'close')" +
                            "or contains(translate(@content-desc,'CLOSE','close'),'close')]");
                    closeTextButton.shouldBe(visible, Duration.ofSeconds(5));
                    closeTextButton.click();
                    System.out.println("Реклама закрыта кнопкой 'X'.");
                } catch (ElementNotFound | ElementShould e) {
                    // X не найден — ничего не делаем
                    System.out.println("Кнопка 'Х' не найдена.");
                }
            }
        }
        System.out.println("Рекламы больше нет, продолжаем тест.");
    }

    // Метод подсчета подсказок
    public String counterHints() {
        SelenideElement numberElement = $x(
                "//android.widget.TextView[@text='Ваши подсказки']/following-sibling::android.view.View/android.widget.TextView"
        ).shouldBe(visible, Duration.ofSeconds(10));
        return numberElement.getText();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}