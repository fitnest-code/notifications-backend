package az.fitnest.notifications.service;

import az.fitnest.notifications.model.enums.Platform;

import java.time.Instant;
import java.util.Collection;

/**
 * Owns push-device registration and lifecycle (disable on account deactivation).
 */
public interface DeviceRegistrationService {
    void registerDevice(Long userId, String pushToken, Platform platform);

    int disableAllDevicesForUser(Long userId);

    /** Stops push on devices registered before that moment; one registered later is the user's new login. */
    int disableDevicesRegisteredBefore(Long userId, Collection<Platform> platforms, Instant before);
}
