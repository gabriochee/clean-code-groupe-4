package fr.revue.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Clock;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeConfigurationTest {

  @Test
  void shouldProvideClockUsingSystemTimezone() {
    try (var context = new AnnotationConfigApplicationContext(
        TimeConfiguration.class)) {

      var clock = context.getBean(Clock.class);

      assertEquals(ZoneId.systemDefault(), clock.getZone());
    }
  }
}
