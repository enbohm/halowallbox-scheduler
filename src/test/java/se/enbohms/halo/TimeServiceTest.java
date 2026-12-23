package se.enbohms.halo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

import java.time.LocalTime;
import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import se.enbohms.halo.service.TimeService;

@QuarkusTest
@QuarkusTestResource(WiremockTimeServiceEndpoint.class)
public class TimeServiceTest {

    @Inject
    TimeService timeService;

    @Test
    void should_return_a_local_sunset_time() {
        LocalTime result = timeService.getSunsetTime();

        assertNotNull(result, () -> "Time should not be null");
        assertEquals(LocalTime.of(20, 38, 38), result);
    }

    @Test
    void should_return_the_cached_sunset_time_without_fetching_again_today() {
        LocalTime firstResult = timeService.getSunsetTime();
        LocalTime secondResult = timeService.getSunsetTime();

        assertEquals(firstResult, secondResult);
        verify(1, getRequestedFor(urlEqualTo("/json?lat=56.170172&lng=14.863128&formatted=0")));
    }
}
