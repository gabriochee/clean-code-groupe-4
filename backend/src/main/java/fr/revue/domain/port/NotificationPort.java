package fr.revue.domain.port;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

public interface NotificationPort {

  void scheduleDailyReminder(
      UUID userId,
      LocalTime reminderTime,
      ZoneId timeZone);
}
