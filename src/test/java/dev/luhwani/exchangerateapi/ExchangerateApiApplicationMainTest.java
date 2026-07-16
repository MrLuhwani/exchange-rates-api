package dev.luhwani.exchangerateapi;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Pure unit test for {@link ExchangerateApiApplication#main(String[])}.
 *
 * The bootstrap {@code main} method is never exercised by {@code @SpringBootTest}
 * (which loads the context directly), so this test verifies it delegates to
 * {@link SpringApplication#run} without actually starting the application.
 */
class ExchangerateApiApplicationMainTest {

    @Test
    void main_delegatesToSpringApplicationRun() {
        String[] args = {"--server.port=0"};

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            springApplication
                    .when(() -> SpringApplication.run(ExchangerateApiApplication.class, args))
                    .thenReturn(mock(ConfigurableApplicationContext.class));

            ExchangerateApiApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(ExchangerateApiApplication.class, args));
        }
    }
}
