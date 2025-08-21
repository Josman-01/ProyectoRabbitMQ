package com.gm.encolamiento.service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.enums.TaskStatus;
import com.gm.encolamiento.model.TaskMessage;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ShutdownSignalException;

@Service
public class RetryListener {

    private static final Logger logger = LoggerFactory.getLogger(RetryListener.class);
    
    private final RabbitTemplate rabbitTemplate;
    private final MongoDBService mongoDBService;
    private final QueueingService queueingService;

    @Value("${mensaje.queue.retry}")
    private String mensajeRetryQueueName;

    @Value("${mensaje.queue.pendiente}")
    private String mensajePendienteQueueName;

    public static final int MAX_RETRIES = 3;
    public static final int MAX_INTENTOS = 4;
    public static final int RETRY_DELAY_SECONDS = 5;

    public RetryListener(RabbitTemplate rabbitTemplate, MongoDBService mongoDBService, QueueingService queueingService) {
        this.rabbitTemplate = rabbitTemplate;
        this.mongoDBService = mongoDBService;
        this.queueingService = queueingService;
    }

    @RabbitListener(queues = "${mensaje.queue.retry}")
    public void handleRetryTask(TaskMessage tarea, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException{
        logger.info("[RetryListener] Nuevo mensaje en la cola de reintentos '{}'.", mensajeRetryQueueName);
        int retryCount = tarea.getRetryCount();
        int intentos = tarea.getIntentos();
        String taskId = tarea.getId();
        String firmanteActual = tarea.getFirmante();

        if (retryCount < MAX_RETRIES && intentos < MAX_INTENTOS) {
            tarea.setRetryCount(retryCount + 1);
            tarea.setIntentos(intentos + 1);
            tarea.setStatus(TaskStatus.REINTENTANDO.name());
            mongoDBService.saveOrUpdateTaskMessage(tarea); // Guarda el nuevo estado de reintento

            logger.info("[RetryListener - {}] Reintentando tarea con ID '{}'. Intento {} de {}. Reenviando a la cola pendiente.",
                    firmanteActual, taskId, tarea.getRetryCount(), MAX_RETRIES);
            
            try {
                TimeUnit.SECONDS.sleep(RETRY_DELAY_SECONDS);
                logger.info("[RetryListener - {}] Esperando {} segundos antes de reintento. Task ID: {}.", firmanteActual, RETRY_DELAY_SECONDS, taskId);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                logger.warn("[RetryListener - {}] Interrupción durante el reintento: {}. Task ID: {}.", firmanteActual, ie.getMessage(), taskId);
                mongoDBService.updateTaskStatus(taskId, TaskStatus.FALLO_INTERRUPCION_REINTENTO_DLQ.name(), intentos, retryCount);
                try {
                    channel.basicNack(deliveryTag, false, false);
                } catch (ShutdownSignalException e) {
                    logger.error("[RetryListener] Error en tiempo de reintento");
                }
                return;
            }
            try {
                // Reenvía el mensaje a la cola principal para un nuevo intento
                rabbitTemplate.convertAndSend(mensajePendienteQueueName, tarea);
                channel.basicAck(deliveryTag, false);
            } catch (ShutdownSignalException sendOrAckException) {
                mongoDBService.updateTaskStatus(taskId, TaskStatus.FALLO_CRITICO_REENCOLADO_DLQ.name(), intentos, retryCount);
                logger.warn("[RetryListener] Error al reencolar el mensaje para reintento");
                try {
                    channel.basicNack(deliveryTag, false, false);
                } catch (IOException e) {
                    logger.error("[RetryListener] Error critico al enviar el mensaje a DLQ");
                }
            }
           
        } else {
            logger.error("[RetryListener - {}] Reintentos agotados ({} de {}) para tarea con ID '{}'. Se actualizará a FALLIDO_MAX_REINTENTOS.",
                    firmanteActual, retryCount, MAX_RETRIES, taskId);
            try {
                queueingService.enqueueDLQTask(tarea);
                channel.basicAck(deliveryTag, false);
                logger.info("[RetryListener] Mensaje reenviado a la cola de DLQ.");
            } catch (Exception sendOrAckException) {
                logger.warn("[RetryListener] Error al enviar el mensaje a la DLQ");
                try {
                    channel.basicNack(deliveryTag, false, false);
                } catch (IOException e) {
                    logger.error("[RetryListener] Error critico al enviar el mensaje a DLQ", e);
                }
            }
        }
    }
}