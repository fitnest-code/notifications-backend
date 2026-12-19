package az.fitnest.notifications.messaging;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import az.fitnest.notifications.grpc.IdentityGrpcClient;
import az.fitnest.notifications.service.PushDeliveryService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

class BnplPushTest {
  private final PushDeliveryService push = mock(PushDeliveryService.class);
  private final IdentityGrpcClient identity = mock(IdentityGrpcClient.class);
  private final SubscriptionEventConsumer consumer =
      new SubscriptionEventConsumer(messages(), identity, push);

  @Test
  void everyResultIsPushedInTheUsersLanguage() {
    when(identity.getUsersLanguageByIds(List.of(7L)))
        .thenReturn(Map.of(7L, new IdentityGrpcClient.UserLanguageDto(7L, "EN")));

    send("ABB_BNPL", "PAYMENT_SUCCEEDED", "COMPLETED");
    send("ABB_BNPL", "PAYMENT_FAILED", "REJECTED");
    send("ABB_BNPL", "PAYMENT_FAILED", "EXPIRED");
    send("ABB_BNPL", "PAYMENT_FAILED", "CANCELLED");
    send("ABB_BNPL", "PAYMENT_PARTIALLY_REVERSED", null);
    send("ABB_BNPL", "PAYMENT_REVERSED", null);

    verifyTitle("Your BNPL request is approved");
    verifyTitle("Your BNPL request was not approved");
    verifyTitle("Your BNPL request has expired");
    verifyTitle("Your BNPL request was cancelled");
    verify(push).deliverIgnoringSession(eq(7L), eq("Part of your payment was refunded"),
        eq("50.00 AZN was refunded. Your plan and its end date stay the same."), anyMap());
    verifyTitle("Your payment was fully refunded");
  }

  @Test
  void otherPaymentsStaySilent() {
    send("EPOINT", "PAYMENT_SUCCEEDED", null);
    verifyNoInteractions(push);
  }

  private void verifyTitle(String title) {
    verify(push).deliverIgnoringSession(eq(7L), eq(title), anyString(), anyMap());
  }

  private void send(String provider, String eventType, String code) {
    var event = new java.util.HashMap<String, Object>();
    event.put("provider", provider);
    event.put("eventType", eventType);
    event.put("code", code);
    event.put("userId", 7);
    event.put("transactionId", "REF");
    event.put("amount", 50.0);
    consumer.consumePaymentEvent(event);
  }

  private static ResourceBundleMessageSource messages() {
    var source = new ResourceBundleMessageSource();
    source.setBasenames("messages");
    source.setDefaultEncoding("UTF-8");
    return source;
  }
}
