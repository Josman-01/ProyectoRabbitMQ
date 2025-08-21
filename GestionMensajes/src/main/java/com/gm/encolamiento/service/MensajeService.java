package com.gm.encolamiento.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.model.TaskMessage;

@Service
public class MensajeService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    @RabbitListener(queues = "${mensaje.queue.dlq}")
    public void mensajePendiente(TaskMessage tarea) {

        logger.info("[MensajeService] Nuevo mensaje en la cola DLQ, mensaje: '{}'.", tarea);
    }
}
