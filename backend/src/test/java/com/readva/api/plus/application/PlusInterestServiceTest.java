package com.readva.api.plus.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.readva.api.plus.web.PlusInterestRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class PlusInterestServiceTest {
    @Mock private JavaMailSender mailSender;
    @Mock private ObjectProvider<JavaMailSender> mailSenderProvider;

    @Test
    void sendsThePrivateRequestToConfiguredInboxAndUsesContactEmailForReply() {
        PlusInterestService configuredService = service("plus@example.com");
        PlusInterestRequest request = new PlusInterestRequest(
                "Leitora de Teste", "contact@example.com", "52998224725", true);

        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        configuredService.submit("reader@example.com", request);

        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(message.capture());
        assertThat(message.getValue().getTo()).containsExactly("plus@example.com");
        assertThat(message.getValue().getSubject()).isEqualTo("PLANO PLUS READVA");
        assertThat(message.getValue().getReplyTo()).isEqualTo("contact@example.com");
        assertThat(message.getValue().getText()).contains("52998224725");
        assertThat(message.getValue().getText()).contains("Só depois dessa confirmação envie a chave Pix");
        assertThat(message.getValue().getText()).contains("Ative o Plus no banco apenas após confirmar o pagamento");
        assertThat(message.getValue().getText()).contains("R$").contains("249,90").contains("300,00");
    }

    @Test
    void reportsUnavailableWhenEmailCannotBeSent() {
        PlusInterestService configuredService = service("plus@example.com");
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        doThrow(new MailSendException("SMTP indisponível")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> configuredService.submit(
                        "reader@example.com",
                        new PlusInterestRequest("Leitora", "reader@example.com", "52998224725", true)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("503");
    }

    private PlusInterestService service(String recipient) {
        return new PlusInterestService(mailSenderProvider, recipient, "readva@example.com",
                new BigDecimal("249.90"), new BigDecimal("300.00"));
    }

    @Test
    void validatesCpfDigitsAndRequiresExplicitSubscriptionIntent() {
        PlusInterestRequest valid = new PlusInterestRequest(
                "Leitora", "reader@example.com", "52998224725", true);
        PlusInterestRequest invalidCpf = new PlusInterestRequest(
                "Leitora", "reader@example.com", "11111111111", true);
        PlusInterestRequest noConsent = new PlusInterestRequest(
                "Leitora", "reader@example.com", "52998224725", false);

        assertThat(valid.isCpfValid()).isTrue();
        assertThat(invalidCpf.isCpfValid()).isFalse();
        assertThat(noConsent.isWantsToReceiveContract()).isFalse();
    }
}
