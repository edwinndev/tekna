package com.tekna.api.service.impl;

import com.tekna.api.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;

/**
 * SMTP email delivery service with safe development fallback when mail sending is disabled.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@tekna.com}")
    private String fromAddress;

    @Value("${app.mail.login-url:http://localhost:3001/login}")
    private String loginUrl;

    @Override
    public void sendUserCredentialsEmail(
            String recipientEmail,
            String fullName,
            String roleName,
            String temporaryPassword
    ) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (!mailEnabled || mailSender == null) {
            log.info(
                    "[MAIL-DEV] Email delivery disabled. Credentials generated for {} (role={}): temporaryPassword={}",
                    recipientEmail,
                    roleName,
                    temporaryPassword
            );
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    false,
                    StandardCharsets.UTF_8.name()
            );
            helper.setFrom(fromAddress);
            helper.setTo(recipientEmail);
            helper.setSubject("Credenciales de acceso - Tekna Gamer");
            helper.setText(
                    buildCredentialsHtml(recipientEmail, fullName, roleName, temporaryPassword),
                    true
            );

            mailSender.send(message);
            log.info("Credentials email sent successfully to {}", recipientEmail);
        } catch (MessagingException | MailException ex) {
            log.error("Failed to send credentials email to {}: {}", recipientEmail, ex.getMessage(), ex);
            throw new IllegalStateException("No se pudo enviar el correo con las credenciales al usuario", ex);
        }
    }

    private String buildCredentialsHtml(
            String recipientEmail,
            String fullName,
            String roleName,
            String temporaryPassword
    ) {
        String safeName = HtmlUtils.htmlEscape(fullName != null && !fullName.isBlank() ? fullName : recipientEmail);
        String safeEmail = HtmlUtils.htmlEscape(recipientEmail);
        String safeRole = HtmlUtils.htmlEscape(formatRoleLabel(roleName));
        String safePassword = HtmlUtils.htmlEscape(temporaryPassword);
        String safeLoginUrl = HtmlUtils.htmlEscape(loginUrl);

        return """
                <div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; color: #18181b;">
                  <div style="background: #0f172a; color: #f8fafc; padding: 20px 24px; border-radius: 8px 8px 0 0;">
                    <h2 style="margin: 0; font-size: 20px;">Tekna Gamer</h2>
                    <p style="margin: 4px 0 0; font-size: 13px; color: #94a3b8;">Sistema de gestión de inventario</p>
                  </div>
                  <div style="border: 1px solid #e2e8f0; border-top: none; padding: 24px; border-radius: 0 0 8px 8px;">
                    <p style="margin-top: 0;">Hola <strong>%s</strong>,</p>
                    <p>Se ha creado tu cuenta en <strong>Tekna Gamer</strong> con el rol de <strong>%s</strong>.</p>
                    <div style="background: #f8fafc; border: 1px solid #cbd5e1; border-radius: 6px; padding: 16px; margin: 16px 0;">
                      <p style="margin: 0 0 8px;"><strong>Correo de acceso:</strong> %s</p>
                      <p style="margin: 0;"><strong>Contraseña temporal:</strong> <code style="font-size: 15px; background: #e2e8f0; padding: 2px 6px; border-radius: 4px;">%s</code></p>
                    </div>
                    <p style="margin: 16px 0;">
                      <a href="%s" style="display: inline-block; background: #14b8a6; color: #0f172a; font-weight: bold; text-decoration: none; padding: 10px 18px; border-radius: 6px;">
                        Iniciar sesión
                      </a>
                    </p>
                    <p style="font-size: 12px; color: #64748b; margin-bottom: 0;">
                      Por seguridad, mantén esta contraseña en reserva y no la compartas con terceros.
                    </p>
                  </div>
                </div>
                """.formatted(safeName, safeRole, safeEmail, safePassword, safeLoginUrl);
    }

    private String formatRoleLabel(String roleName) {
        if (roleName == null) {
            return "Usuario";
        }
        return switch (roleName.toUpperCase()) {
            case "ADMIN" -> "Administrador";
            case "OPERATOR" -> "Operador";
            case "AUDITOR" -> "Auditor";
            default -> roleName;
        };
    }
}
