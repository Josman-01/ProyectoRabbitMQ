package com.gm.encolamiento;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableRabbit
public class gestionApp {
    private final static Logger logger = LoggerFactory.getLogger(gestionApp.class);

    @Value("${mensaje.queue.pendiente}")
    private String mensajePendienteQueueName;

    @Value("${mensaje.queue.completada}")
    private String mensajeCompletadaQueueName;

    @Value("${mensaje.queue.dlq}")
    private String colaMensajesFallidosDlqName;

    @Value("${mensaje.queue.retry}")
    private String mensajeRetryQueueName;

    @Value("${mensaje.exchange.dlx}")
    private String deadLetterExchangeName;

    public static void main(String[] args) {
        SpringApplication.run(gestionApp.class, args);
        logger.info("[APP-Principal] Servicio de firma iniciado");
    }

    @Bean
    public Queue mensajePendienteQueue() {
        Map<String, Object> args = new HashMap<>();
        // Configura el exchange al que se enviarán los mensajes "muertos" (no procesados).
        args.put("x-dead-letter-exchange", deadLetterExchangeName);
        // Configura la clave de enrutamiento para los mensajes "muertos".
        args.put("x-dead-letter-routing-key", colaMensajesFallidosDlqName);
        logger.info("Cola pendiente lista");
        // Crea y retorna la cola:
        // - firmaPendienteQueueName: Nombre de la cola.
        // - true: Duradera (persiste reinicios del broker).
        // - false: No exclusiva (puede ser accedida por múltiples conexiones).
        // - false: No auto-eliminable (no se borra cuando ya no hay consumidores).
        // - args: Argumentos adicionales, incluyendo la configuración de la DLX.
        return new Queue(mensajePendienteQueueName, true, false, false, args);
    }

    /**
     * Define el Dead Letter Exchange (DLX).
     * Este exchange es responsable de recibir los mensajes que no pudieron ser procesados
     * por las colas principales.
     * @return Una instancia de DirectExchange que representa el DLX.
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        logger.info("Exchange listo");
        // Crea y retorna un DirectExchange:
        // - deadLetterExchangeName: Nombre del exchange.
        // - true: Duradero.
        // - false: No auto-eliminable.
        return new DirectExchange(deadLetterExchangeName, true, false);
    }

    /**
     * Define la Dead Letter Queue (DLQ) para mensajes fallidos.
     * Aquí es donde terminan los mensajes que no pudieron ser procesados después de ir al DLX.
     * @return Una instancia de Queue que representa la DLQ.
     */
    @Bean
    public Queue colaMensajesFallidosDlq() {
        logger.info("DLQ lista");
        // Crea y retorna la cola DLQ:
        // - colaMensajesFallidosDlqName: Nombre de la cola.
        // - true: Duradera.
        // - false: No exclusiva.
        // - false: No auto-eliminable.
        // - null: Sin argumentos adicionales.
        return new Queue(colaMensajesFallidosDlqName, true, false, false, null);
    }

    /**
     * Define el enlace (binding) entre la DLQ y el Dead Letter Exchange (DLX).
     * Esto asegura que los mensajes enviados al DLX con la clave de enrutamiento correcta
     * sean dirigidos a la DLQ.
     * @param colaMensajesFallidosDlq La cola DLQ que se va a enlazar.
     * @param deadLetterExchange El DLX al que se va a enlazar la cola.
     * @return Una instancia de Binding.
     */
    @Bean
    public Binding dlqBinding(Queue colaMensajesFallidosDlq, DirectExchange deadLetterExchange) {
        // Enlaza la colaMensajesFallidosDlq al deadLetterExchange
        // usando colaMensajesFallidosDlqName como clave de enrutamiento.
        return BindingBuilder.bind(colaMensajesFallidosDlq).to(deadLetterExchange).with(colaMensajesFallidosDlqName);
    }

    /**
     * Define la cola para mensajes de firmas completadas.
     * @return Una instancia de Queue que representa la cola de firmas completadas.
     */
    @Bean
    public Queue mensajeCompletadaQueue() {
        logger.info("Cola de firmas completadas lista");
        // Crea y retorna la cola de firmas completadas:
        // - firmaCompletadaQueueName: Nombre de la cola.
        // - true: Duradera.
        // - false: No exclusiva.
        // - false: No auto-eliminable.
        // - null: Sin argumentos adicionales.
        return new Queue(mensajeCompletadaQueueName, true, false, false, null);
    }

    @Bean
    public Queue mensajeRetryQueue() {
        logger.info("Cola de reintentos lista");
        // Crea y retorna la cola de reintentos:
        // - mensajeRetryQueueName: Nombre de la cola.
        // - true: Duradera.
        return new Queue(mensajeRetryQueueName, true, false, false, null);
    }
}
