package com.gm.encolamiento.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.enums.TaskStatus;
import com.gm.encolamiento.model.TaskMessage;

@Service
public class QueueingService {

    private static final Logger logger = LoggerFactory.getLogger(QueueingService.class);

    private final RabbitTemplate rabbitTemplate;
    private final MongoDBService mongoDBService;

    @Value("${mensaje.queue.pendiente}")
    private String mensajePendienteQueueName;

    @Value("${mensaje.queue.completada}")
    private String mensajeCompletadaQueueName;

    @Value("${mensaje.queue.retry}")
    private String mensajeRetryQueueName;

    @Value("${mensaje.queue.dlq}")
    private String colaMensajesFallidosDlqName;


    public QueueingService(RabbitTemplate rabbitTemplate, MongoDBService mongoDBService) {
        this.rabbitTemplate = rabbitTemplate;
        this.mongoDBService = mongoDBService;
    }

    public void enqueueSignatureTask(TaskMessage task) throws Exception {
        try {
            if (task.getId() == null || task.getId().isEmpty()) {
                task.setId(java.util.UUID.randomUUID().toString());
            }
        
            task.setStatus(TaskStatus.PENDIENTE.name());
            task.setRetryCount(0);
            task.setIntentos(1);

            mongoDBService.saveOrUpdateTaskMessage(task);
            rabbitTemplate.convertAndSend(mensajePendienteQueueName, task);

            logger.info("[QueueingService]: Tarea de firma con ID '{}' encolada en '{}'.", task.getId(), mensajePendienteQueueName);
        } catch (Exception e) {
            throw new Exception("Error al enviar el mensaje a la cola.");
        }
    }

    public void enqueueCompletedTask(TaskMessage task) throws Exception {
        try {
            task.setStatus(TaskStatus.COMPLETADA.name());
            mongoDBService.saveOrUpdateTaskMessage(task);
            rabbitTemplate.convertAndSend(mensajeCompletadaQueueName, task);
        } catch (Exception e) {
            throw new Exception("Error al enviar el mensaje a la cola Completada.");
        }
    }

    public void enqueueRetryTask(TaskMessage task) throws Exception {
        try {
            task.setStatus(TaskStatus.ERROR_EN_PROCESO.name());
            mongoDBService.saveOrUpdateTaskMessage(task);
            rabbitTemplate.convertAndSend(mensajeRetryQueueName, task);
        } catch (Exception e) {
            throw new Exception("Error al enviar el mensaje a la cola de reintentos.");
        }
    }

    public void enqueueDLQTask(TaskMessage task) throws Exception {
        try {
            task.setStatus(TaskStatus.FALLIDO_MAX_REINTENTOS_DLQ.name());
            mongoDBService.saveOrUpdateTaskMessage(task);
            rabbitTemplate.convertAndSend(colaMensajesFallidosDlqName, task);
        } catch (Exception e) {
            throw new Exception("Error al enviar el mensaje a la cola de DLQ.");
        }
    }
}