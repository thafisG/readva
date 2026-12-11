package com.readva.api.plus.application;

import com.readva.api.plus.web.PlusInterestRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlusInterestService {
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String contactEmail;
    private final String fromEmail;
    private final BigDecimal annualPrice;
    private final BigDecimal regularAnnualPrice;

    public PlusInterestService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${readva.plus.contact-email}") String contactEmail,
            @Value("${spring.mail.from:}") String fromEmail,
            @Value("${readva.plus.annual-price:249.90}") BigDecimal annualPrice,
            @Value("${readva.plus.regular-annual-price:300.00}") BigDecimal regularAnnualPrice) {
        this.mailSenderProvider = mailSenderProvider;
        this.contactEmail = contactEmail;
        this.fromEmail = fromEmail;
        this.annualPrice = annualPrice;
        this.regularAnnualPrice = regularAnnualPrice;
    }

    public void submit(String accountEmail, PlusInterestRequest request) {
        if (contactEmail == null || contactEmail.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "O canal de contato do Readva Plus ainda não está configurado.");
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "O envio de e-mail do Readva Plus ainda não está configurado.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        if (fromEmail != null && !fromEmail.isBlank()) message.setFrom(fromEmail);
        message.setTo(contactEmail);
        message.setReplyTo(request.contactEmail().trim());
        message.setSubject("PLANO PLUS READVA");
        message.setText("Solicitação para contratar o plano anual Readva Plus\n\n"
                + "Nome: " + request.fullName().trim() + "\n"
                + "E-mail para contato: " + request.contactEmail().trim() + "\n"
                + "E-mail da conta Readva: " + accountEmail + "\n"
                + "CPF informado para identificar esta solicitação e prevenir fraude: " + request.cpf() + "\n"
                + "Resumo do plano: acesso Plus por 12 meses, incluindo todos os recursos gratuitos, clubes além do limite gratuito, personalização do avatar, retrospectiva completa do mês e recomendações da semana baseadas nas leituras públicas compartilhadas por leitores seguidos.\n"
                + "Pagamento: Pix manual, sem boleto e sem renovação automática. Oferta de lançamento: "
                + formatPrice(annualPrice) + " por 12 meses (valor regular: " + formatPrice(regularAnnualPrice)
                + "). A oferta é anual, sem boleto e sem renovação automática.\n\n"
                + "Próximo passo manual: envie as condições completas e o contrato ao e-mail de contato informado. Aguarde a confirmação explícita da pessoa. Só depois dessa confirmação envie a chave Pix. Ative o Plus no banco apenas após confirmar o pagamento. Este pedido, por si só, não é aceite do contrato, pagamento nem ativação.\n");

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "O envio por e-mail está indisponível no momento.",
                    exception);
        }
    }

    private String formatPrice(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(value);
    }
}
