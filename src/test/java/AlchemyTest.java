import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.ElementNotFound;
import com.codeborne.selenide.ex.ElementShould;
import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import static com.codeborne.selenide.Selenide.*;

public class AlchemyTest extends BaseTest {

    @Override
    protected String getAppPackage() {
        return "com.ilyin.alchemy";
    }
    @Override
    protected String getAppActivity() {
        return "com.ilyin.app_google_core.GoogleAppActivity";
    }

    @Test
    void shouldGetHintAfterWatchingAd() throws Exception {

        // Нажимаем кнопку играть
        try {
            $x("//*[contains(@text, 'Играть')]")
                    .shouldBe(Condition.visible, Duration.ofSeconds(15))
                    .click();
        }catch (ElementNotFound | ElementShould e){
            System.out.println("Не нашли кнопку 'Играть'");
        }

        // Нажимаем кнопку добавить подсказку
        try {
            $x("//android.view.View/android.view.View/android.view.View/android.view.View[1]/android.view.View[1]/android.widget.Button")
                    .shouldBe(Condition.visible, Duration.ofSeconds(15))
                    .click();
        } catch (ElementNotFound | ElementShould e){
            System.out.println("Не нашли кнопку 'Добавить подсказку'");
        }

        // Жесткое ожидание дает стабильный результат, Condition не всегда срабатывает
        System.out.println("Уснули, ждем кнопку 'Смотреть' ");
        Thread.sleep(10000); // 10 секунд
        System.out.println("Проснулись, готовы нажимать кнопку 'Смотреть' ");

        // Записываем количество подсказок на момент входа
        var beforeAdd = counterHints();
        var numBeforeAdd = Integer.parseInt(beforeAdd);
        var afterAdd = counterHints();
        var numAfterAdd = Integer.parseInt(afterAdd);

        while (numAfterAdd < 4) {

            // Нажимаем кнопку смотреть рекламу
            boolean flagAddButton = false;
            try{
                SelenideElement watchAdButton = $(AppiumBy.androidUIAutomator(
                        "new UiSelector().className(\"android.widget.Button\").instance(0)"));

                watchAdButton.shouldBe(Condition.visible, Duration.ofSeconds(5))
                        .shouldBe(Condition.enabled, Duration.ofSeconds(5))
                        .shouldBe(Condition.clickable, Duration.ofSeconds(10))
                        .click();

                System.out.println("Кнопка 'Смотреть' нажата.");
                flagAddButton = true;
            } catch (ElementNotFound | ElementShould e) {
                // Кнопка "Смотреть" не найдена — ничего не делаем
                System.out.println("Кнопка 'Смотреть' не найдена.");
            }
            if(!flagAddButton){
                try{
                    SelenideElement watchAdButton = $(AppiumBy.androidUIAutomator(
                            "new UiSelector().className(\"android.widget.Button\").instance(0)"));

                    watchAdButton.shouldBe(Condition.visible, Duration.ofSeconds(15))
                            .shouldBe(Condition.enabled, Duration.ofSeconds(15))
                            .click();
                    System.out.println("Кнопка 'Смотреть' нажата со второй попытки.");
                } catch (ElementNotFound | ElementShould e) {
                    // Кнопка "Смотреть" не найдена — ничего не делаем
                    System.out.println("Кнопка 'Смотреть' не найдена со второй попытки.");
                }
            }
            // Ждём окончания рекламы
            closeAd();

            // проверка подсказок
            afterAdd = counterHints();
            numAfterAdd = Integer.parseInt(afterAdd);
            System.out.println("Количество подсказок увеличелось на: " + (numAfterAdd - numBeforeAdd));
            System.out.println("Текущее количество подсказок: " + numAfterAdd);

        }
        System.out.println("Текущее количество подсказок: " + numAfterAdd);
    }
}