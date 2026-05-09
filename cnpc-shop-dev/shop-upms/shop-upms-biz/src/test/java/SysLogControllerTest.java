import com.cnpc.shop.test.annotation.WithMockOAuth2User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static com.cnpc.shop.test.kit.OAuthKit.token;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class SysLogControllerTest {

    private MockMvc mvc;

    @Autowired
    private WebApplicationContext applicationContext; // 注入WebApplicationContext

    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin",password = "123456")
    public void testMvcToken() {
        // mvc.perform(delete("/log/1").with(token())).andExpect(status().isOk());
    }
}
