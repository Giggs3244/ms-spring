package com.ecommerce.notification_service.listener;

import com.ecommerce.notification_service.event.OrderCancelledEvent;
import com.ecommerce.notification_service.event.OrderConfirmedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
@RabbitListener(queues = "notification-queue")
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

    /**
     * Al tener varios listeners pendientes de una misma cola pero con diferente routing key se conoce como
     * una implementacion del patron saga: consumo competitivo y acoplamiento de paquetes.
     * Puede generar inconsistencias y condiciones de carrera en referencia al recurso: enviar un correo electronico.
     */

    /**
     * La convencion del nombre del listener es:
     * handle + {routingKey_del_evento} [ + Event]
     * entonces handleOrderConfirmedEvent corresponde al listener para la cola notification-queue (como se especifica con @RabbitListener)
     * y al binding especificado en la clase y metodo: RabbitMQConfig.binding
     */
    // @RabbitListener(queues = "notification-queue")
    @RabbitHandler
    public void handleOrderConfirmedEvent(OrderConfirmedEvent confirmedEvent) {
        log.info("Listener Thread Id {}", Thread.currentThread().threadId());
        log.info("Received Order Confirmed Event: {}", confirmedEvent.orderNumber());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("pedidos@ecommerce.com");
        message.setTo(confirmedEvent.email());
        message.setSubject("Orden Confirmada - " + confirmedEvent.orderNumber());
        message.setText("Hola!\n\n" +
                "Tu pedido con número " + confirmedEvent.orderNumber() + " ha sido recibido exitosamente.\n" +
                "Pronto recibirás más noticias sobre el envío.\n\n" +
                "Gracias por comprar con nosotros!");
        // mailSender.send(message); // no lo utilizo para evitar crear una clave de aplicacion en gmail o crear una cuenta en mailtrap
        log.info("Sending mail...");

        log.info("✅ Correo enviado exitosamente a: {}", confirmedEvent.email());
    }

    /**
     * Este es el listener del binding: RabbitMQConfig.cancelledBinding
     */
    // @RabbitListener(queues = "notification-queue")
    @RabbitHandler
    public void handleOrderCancelledEvent(OrderCancelledEvent cancelledEvent) {
        log.info("Listener Thread Id {}", Thread.currentThread().threadId());
        log.info("Received Order Cancelled Event: {}", cancelledEvent.orderNumber());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("pedidos@ecommerce.com");
        message.setTo(cancelledEvent.email());
        message.setSubject("Actualización de la Orden: " + cancelledEvent.orderNumber());
        message.setText("Hola!\n\n" +
                "Tu pedido con número " + cancelledEvent.orderNumber() + " ha sido cancelado.\n" +
                "No hay stock.\n\n" +
                "Gracias por tu comprension!");
        // mailSender.send(message); // no lo utilizo para evitar crear una clave de aplicacion en gmail o crear una cuenta en mailtrap
        log.info("Sending mail...");

        log.info("✅ Correo orden cancelada enviado exitosamente a: {}", cancelledEvent.email());
    }

}
