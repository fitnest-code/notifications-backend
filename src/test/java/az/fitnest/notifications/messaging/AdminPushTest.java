package az.fitnest.notifications.messaging;

import static org.mockito.Mockito.*;

import az.fitnest.notifications.grpc.IdentityGrpcClient;
import az.fitnest.notifications.service.NotificationService;
import az.fitnest.notifications.service.PushDeliveryService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdminPushTest {

    @Test
    void adminEventGoesToEveryAdminAndNobodyElse() {
        NotificationService users = mock(NotificationService.class);
        IdentityGrpcClient identity = mock(IdentityGrpcClient.class);
        PushDeliveryService push = mock(PushDeliveryService.class);
        when(identity.getAdminIds()).thenReturn(List.of(1L, 2L));
        Map<String, String> data = Map.of("audience", "ADMIN", "targetType", "BOL_ODE", "targetId", "42");

        new NotificationConsumer(null, null, users, null, null, null, identity, push)
                .consumeNotification(NotificationEvent.builder()
                        .type(NotificationEvent.NotificationType.PUSH).subject("t").body("b").variables(data).build());

        verify(push).deliverToUsersIgnoringSession(List.of(1L, 2L), "t", "b", data);
        verifyNoInteractions(users);
    }
}
