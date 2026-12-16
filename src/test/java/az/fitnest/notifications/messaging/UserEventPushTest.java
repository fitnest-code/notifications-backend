package az.fitnest.notifications.messaging;

import az.fitnest.notifications.model.enums.Platform;
import az.fitnest.notifications.service.DeviceRegistrationService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class UserEventPushTest {

    private static final Instant AT = Instant.ofEpochMilli(1_800_000_000_000L);

    private final DeviceRegistrationService devices = mock(DeviceRegistrationService.class);
    private final NotificationConsumer consumer = new NotificationConsumer(null, null, null, devices, null, null, null, null);

    @Test
    void aPhoneLogoutStopsOnlyThatKindOfPhone() {
        consumer.consumeUserEvent(event("USER_LOGGED_OUT", "iOS"));

        verify(devices).disableDevicesRegisteredBefore(7L, Set.of(Platform.IOS), AT);
    }

    @Test
    void aWebsiteLogoutLeavesThePhonesAlone() {
        consumer.consumeUserEvent(event("USER_LOGGED_OUT", "Web"));

        verifyNoInteractions(devices);
    }

    @Test
    void aNewPhoneStopsEveryEarlierRegistration() {
        consumer.consumeUserEvent(Map.of("eventType", "USER_DEVICE_CHANGED", "userId", 7, "timestamp", AT.toEpochMilli()));

        verify(devices).disableDevicesRegisteredBefore(7L, Set.of(Platform.IOS, Platform.ANDROID), AT);
    }

    private static Map<String, Object> event(String type, String deviceType) {
        return Map.of("eventType", type, "userId", 7, "deviceType", deviceType, "timestamp", AT.toEpochMilli());
    }
}
