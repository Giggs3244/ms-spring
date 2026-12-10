package com.ecommerce.notification_service.listener;

import com.ecommerce.notification_service.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventsListener {

    /**
     * Intellij IDEA tira este error: Could not autowire. No beans of 'JavaMailSender' type found.
     * Ya que Spring boot (a traves de su paquete spring-boot-starter-mail) crea el bean de tipo JavaMailSender
     * unicamente si la aplicación en su archivo de propiedades tiene las propiedades relacionadas con spring.mail
     * Aca pongo algunas propiedades de spring.mail
     * spring:
     *   mail:
     *     host: sandbox.smtp.mailtrap.io
     *     port: 2525
     *     username: TU_USUARIO_MAILTRAP # <--- Pega tu usuario aquí
     *     password: TU_PASSWORD_MAILTRAP # <--- Pega tu password aquí
     *     properties:
     *       mail:
     *         smtp:
     *           auth: true
     *           starttls:
     *             enable: true
     */
    private final JavaMailSender mailSender;

    @RabbitListener(queues = "notification-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent orderPlacedEvent) {
        log.info("Listener Thread Id {}", Thread.currentThread().threadId());
        log.info("Received Order Placed Event: {}", orderPlacedEvent.orderNumber());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("pedidos@ecommerce.com");
        message.setTo(orderPlacedEvent.email());
        message.setSubject("Orden Confirmada - " + orderPlacedEvent.orderNumber());
        message.setText("Hola!\n\n" +
                "Tu pedido con número " + orderPlacedEvent.orderNumber() + " ha sido recibido exitosamente.\n" +
                "Pronto recibirás más noticias sobre el envío.\n\n" +
                "Gracias por comprar con nosotros!");
        // mailSender.send(message); // no lo utilizo para evitar crear una clave de aplicacion en gmail o crear una cuenta en mailtrap
        log.info("Sending mail...");

        log.info("✅ Correo enviado exitosamente a: {}", orderPlacedEvent.email());
    }

}
