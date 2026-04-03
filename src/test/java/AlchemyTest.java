import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import static com.codeborne.selenide.Selenide.*;

public class AlchemyTest extends BaseTest {

    @Test
    void shouldGetHintAfterWatchingAd() throws Exception {

        startDriver("com.ilyin.alchemy", "com.ilyin.app_google_core.GoogleAppActivity");

        // Играть
        $x("//*[contains(@text, 'Играть')]")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .click();

        // переменные для подсчета подсказок

        for(int i = 0; i < 4; i++) {
            // Записываем количество подсказок на момент входа
            var beforeAdd = counterHints();
            var numBeforeAdd = Integer.parseInt(beforeAdd);


            // Добавить подсказку
            $x("//android.view.View/android.view.View/android.view.View/android.view.View[1]/android.view.View[1]/android.widget.Button")
                    .shouldBe(Condition.visible, Duration.ofSeconds(15))
                    .click();

            // Ждем пока прогрузится кнопка "Смотреть"
            System.out.println("Начало паузы");
            Thread.sleep(12000); // пауза 12 секунды
            System.out.println("Пауза завершена");

            // Смотреть рекламу
            SelenideElement watchAdButton = $(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.Button\").instance(0)"));

            watchAdButton.shouldBe(Condition.visible, Duration.ofSeconds(15))
                    .shouldBe(Condition.enabled, Duration.ofSeconds(15))
                    .click();


            // Ждём окончания рекламы
            closeAdByCenter();

            // проверка подсказок
            var afterAdd = counterHints();
            var numAfterAdd = Integer.parseInt(afterAdd);
            if ((numAfterAdd > numBeforeAdd) && (numAfterAdd == 4)) {
                System.out.println("Количество подсказок увеличелось на: " + (numAfterAdd - numBeforeAdd));
                System.out.println("Текущее количество подсказок: " + numAfterAdd);
                return;
            } else {
                System.out.println("Количество подсказок увеличелось на: " + (numAfterAdd - numBeforeAdd));
                System.out.println("Текущее количество подсказок: " + numAfterAdd);
            }
        }
    }
}