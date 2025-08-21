package com.gm.encolamiento.service;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.enums.TaskStatus;
import com.gm.encolamiento.model.TaskMessage;
import com.rabbitmq.client.Channel;

@Service
public class SignatureListener {

    private static final Logger logger = LoggerFactory.getLogger(SignatureListener.class);
    
    private final MongoDBService mongoDBService;
    private final FirmadoService firmadoService;
    private final ValidationService validationService;
    private final QueueingService queueingService;


    @Value("${mensaje.queue.pendiente}")
    private String mensajePendienteQueueName;


    public SignatureListener(MongoDBService mongoDBService, FirmadoService firmadoService, ValidationService validationService, QueueingService queueingService) {
        this.mongoDBService = mongoDBService;
        this.firmadoService = firmadoService;
        this.validationService = validationService;
        this.queueingService = queueingService;
    }

    @RabbitListener(queues = "${mensaje.queue.pendiente}", containerFactory="rabbitListenerContainerFactory")
    public void handleSignatureTask(TaskMessage tarea, Channel channel,@Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        logger.info("[SignatureListener] Nuevo mensaje en la cola '{}'.", mensajePendienteQueueName);
        String taskId = (tarea != null && tarea.getId() != null) ? tarea.getId() : "N/A";
        String firmanteActual = (tarea != null && tarea.getFirmante() != null) ? tarea.getFirmante() : "Desconocido";
        String nombreArchivo = (tarea != null && tarea.getArchivo() != null && tarea.getArchivo().getNombre() != null) ? tarea.getArchivo().getNombre() : "Desconocido";

        try {
            logger.info("[SignatureListener - {}] Procesando: Archivo '{}'. Task ID: {}. Intentos: {}. Reintentos: {}. Fallos de Firma: {}.",
                    firmanteActual, nombreArchivo, taskId, tarea.getIntentos(), tarea.getRetryCount(), tarea.getFalloFirma());
            if (!validationService.createId(tarea)) {
                mongoDBService.saveOrUpdateTaskMessage(tarea);
                taskId = tarea.getId();
            }
            if (!validationService.isValidTaskMessage(tarea)) {
                mongoDBService.updateTaskStatus(taskId, TaskStatus.FALLO_VALIDACION.name(), tarea.getIntentos(), tarea.getRetryCount());
                channel.basicNack(deliveryTag, false, false); // Rechaza el mensaje
                return;
            }

            // --- Lógica de Negocio ---
            firmadoService.simularFirma(tarea);
            
            // Si la firma es exitosa
            queueingService.enqueueCompletedTask(tarea);
            logger.info("[SignatureListener - {}] Tarea '{}' completada con éxito. Task ID: {}.",
                    firmanteActual, nombreArchivo, taskId);
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            logger.error("[SignatureListener - {}] Error inesperado procesando mensaje para '{}': {}. Reenviando a cola de reintentos. Task ID: {}.",
                    firmanteActual, nombreArchivo, e.getMessage(), taskId);
            try {
                queueingService.enqueueRetryTask(tarea);
                logger.info("[SignatureListener] Mensaje reenviado a la cola de reintentos.");
                channel.basicAck(deliveryTag, false);
            } catch (Exception sendOrAckException) {
                logger.error("[SignatureListener] Error al reenviar el mensaje a la cola de reintentos");
                mongoDBService.updateTaskStatus(taskId, TaskStatus.REENCOLADO_FALLIDO.name(), tarea.getIntentos(), tarea.getRetryCount());
                try {
                    channel.basicNack(deliveryTag, false, false);
                } catch (IOException ie) {
                    logger.error("[SignatureListener] Error al enviar a DLQ", ie);
                }
            }
        }
    }
}