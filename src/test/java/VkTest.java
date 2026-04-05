import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import java.time.Duration;
import static com.codeborne.selenide.Selenide.*;

public class VkTest extends BaseTest {

    @Override
    protected String getAppPackage() {
        return "com.vk.vkvideo";
    }
    @Override
    protected String getAppActivity() {
        return "com.vk.video.screens.main.MainActivity";
    }

    @Test
    void shouldOpenMainScreen() throws Exception {

        // Пропускаем окно авторизации
        skipAuthorizationIfPresent();

        // Находим первый видео элемент
        SelenideElement firstVideo = $(By.xpath("//*[@resource-id='com.vk.vkvideo:id/vk_video_root_view']"))
                .shouldBe(Condition.visible, Duration.ofSeconds(30));

        // Кликаем, чтобы запустить видео
        firstVideo.click();

        // Проверяем, что overlay исчез (видео играет)
        SelenideElement overlay = $(By.id("com.vk.vkvideo:id/video_overlay_play"));

        overlay.shouldNotBe(Condition.visible, Duration.ofSeconds(15));

        if (overlay.is(Condition.visible)) {
            // Видео не воспроизвелось
            throw new AssertionError("Видео не запустилось, overlay play виден");
        }
    }

}