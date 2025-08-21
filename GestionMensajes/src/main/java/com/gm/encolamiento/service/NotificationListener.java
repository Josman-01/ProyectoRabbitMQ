package com.gm.encolamiento.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.model.TaskMessage;

@Service
public class NotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    @RabbitListener(queues = "${mensaje.queue.completada}")
    public void handleCompletedTask(TaskMessage tarea) throws Exception {
        // En este momento, no hay nada visual, solo logs.
        // Aquí se llamaría a un servicio de notificación externo (correo, SMS, etc.).
        try {
            logger.info("[NotificationListener] Notificación recibida: La tarea con ID '{}' para el documento '{}' ha sido completada con éxito. Estado: {}",
                tarea.getId(), tarea.getArchivo().getNombre(), tarea.getStatus());
        } catch (Exception e) {
            tarea.setFalloNotificacion(tarea.getFalloNotificacion() + 1);
            logger.warn("[NotificationListener] Notificación fallida");
            throw new Exception("Notificación fallida");
        }
    }
}
