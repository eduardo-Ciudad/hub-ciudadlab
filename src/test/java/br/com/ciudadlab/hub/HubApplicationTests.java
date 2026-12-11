package br.com.ciudadlab.hub;

import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = "app.jwt.secret=Y2hhdmUtZGUtdGVzdGUtZG8taHViLWNvbS1tYWlzLWRlLTMyLWJ5dGVz")
@Import(PostgresTestcontainersConfig.class)
class HubApplicationTests {

    @Test
    void contextLoads() {
    }
}
