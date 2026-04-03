import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import java.net.URL;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.remote.DesiredCapabilities;
import static com.codeborne.selenide.Selenide.*;


/*
Базовый класс в который выделил подключение к мобилке и методы для VkTest
и AlchemyTest

closeAdByCenter() вызвала много трудностей, пробовал разные методы поиска кнопки
у рекламы в приложении Alchemy.. Решил оставить в таком виде. Требует доработки.

Настройка среды для написания тестов съела много времени. Не оформил аннотацию.
Но постарался выолнить весь функционал.
 */

public class BaseTest {

    protected AndroidDriver driver;
    protected void startDriver(String appPackage, String appActivity) throws Exception {
        DesiredCapabilities caps = new DesiredCapabilities();

        caps.setCapability("platformName", "Android");
        caps.setCapability("deviceName", "Test");
        caps.setCapability("automationName", "UiAutomator2");

        caps.setCapability("appPackage", appPackage);
        caps.setCapability("appActivity", appActivity);

        caps.setCapability("appWaitActivity", "*");
        caps.setCapability("noReset", true);


        driver = new AndroidDriver(
                new URL("http://127.0.0.1:4723/wd/hub"),
                caps
        );

        WebDriverRunner.setWebDriver(driver);
    }

    public void skipAuthorizationIfPresent() {
        try {
            // Ждём до 15 секунд появления кнопки
            SelenideElement skipButton = $(By.xpath("//*[@text='Skip']"))
                    .shouldBe(Condition.visible, Duration.ofSeconds(15));

            if (skipButton.isDisplayed()) {
                skipButton.click();
                System.out.println("Кнопка Skip нажата");
            }
        } catch (com.codeborne.selenide.ex.ElementNotFound e) {
            // Кнопка не появилась → пропускаем
            System.out.println("Кнопка Skip не найдена, возможно пользователь уже авторизован");
        }
    }

    public void closeAdByCenter() throws InterruptedException {
        long start = System.currentTimeMillis();
        long timeout = 30000; // максимум 30 секунд на рекламу

        AndroidDriver driver = (AndroidDriver) WebDriverRunner.getWebDriver();

        while (System.currentTimeMillis() - start < timeout) {
            try {
                // Ищем все ImageView и View
                SelenideElement closeButton = $$(AppiumBy.className("android.widget.ImageView"))
                        .stream()
                        .filter(e -> e.isDisplayed())
                        .findFirst()
                        .orElse(null);

                if (closeButton == null) {
                    closeButton = $$(AppiumBy.className("android.view.View"))
                            .stream()
                            .filter(e -> e.isDisplayed())
                            .findFirst()
                            .orElse(null);
                }

                if (closeButton != null) {
                    // Берем координаты и размеры
                    int x = closeButton.getLocation().getX();
                    int y = closeButton.getLocation().getY();
                    int width = closeButton.getSize().getWidth();
                    int height = closeButton.getSize().getHeight();

                    // Считаем центр
                    int centerX = x + width / 2;
                    int centerY = y + height / 2;

                    // Кликаем по центру через TouchAction
                    actions()
                            .moveByOffset(centerX, centerY)
                            .click()
                            .perform();

                    System.out.println("Кликнули по центру кнопки закрытия рекламы!");
                    break;
                }

            } catch (Exception ignored) {
                // игнорируем StaleElementReferenceException
            }

            Thread.sleep(1000); // ждём 1 секунду перед новой попыткой
        }
    }


    public String counterHints() {
        SelenideElement hintsBlock = $x("//android.widget.TextView[@text='Ваши подсказки']/..");
        SelenideElement numberElement = hintsBlock.$x(".//android.widget.TextView[2]");
        String hintsCount = numberElement.getText();
        System.out.println("Количество подсказок: " + hintsCount);
        return hintsCount;
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}