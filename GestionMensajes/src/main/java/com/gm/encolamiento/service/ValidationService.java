package com.gm.encolamiento.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.model.TaskMessage;

@Service
public class ValidationService {
    private final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    private final MongoDBService mongoDBService;

    public ValidationService(MongoDBService mongoDBService) {
        this.mongoDBService = mongoDBService;
    }

    public boolean isValidTaskMessage(TaskMessage taskMessage) {
        if (taskMessage == null) {
            logger.warn("[ValidationService] Validación fallida: El objeto tarea es nulo.");
            return false;
        }
        if (taskMessage.getFirmante() == null || taskMessage.getFirmante().trim().isEmpty()) {
            logger.warn("[ValidationService] Validación fallida: El firmante es nulo o vacío para la tarea ");
            return false;
        }
        if (taskMessage.getArchivo() == null) {
            logger.warn("[ValidationService] Validación fallida: El objeto Archivo es nulo para la tarea");
            return false;
        }
        if (taskMessage.getArchivo().getNombre() == null || taskMessage.getArchivo().getNombre().trim().isEmpty()) {
            logger.warn("[ValidationService] Validación fallida: El nombre del archivo es nulo o vacío para la tarea ");
            return false;
        }
        if (taskMessage.getArchivo().getContenidoBase64() == null || taskMessage.getArchivo().getContenidoBase64().trim().isEmpty()) {
            logger.warn("[ValidationService] Validación fallida: El contenido Base64 del archivo es nulo o vacío para la tarea ");
            return false;
        }
        if (taskMessage.getArchivo().getTipo() == null || taskMessage.getArchivo().getTipo().trim().isEmpty()) {
            logger.warn("[ValidationService] Validación fallida: El tipo de archivo es nulo o vacío para la tarea ");
            return false;
        }
        if (taskMessage.getArchivo().getTipo().equalsIgnoreCase("pdf")) {
        } else {
            logger.warn("[ValidationService] Validación fallida: El tipo de archivo no es 'pdf'");
            return false;
        }
        if (taskMessage.getTipoDocumento() == null || taskMessage.getTipoDocumento().trim().isEmpty()) {
            logger.warn("[ValidationService] Validación fallida: El tipo de documento es nulo o vacío para la tarea");
            return false;
        }
        if (taskMessage.getTipoDocumento().equalsIgnoreCase("pdf")) {
            logger.info("[ValidationService] Validación exitosa: El tipo de documento es 'pdf' ");
        } else {
            logger.warn("[ValidationService] Validación fallida: El tipo de documento no es 'pdf'");
            return false;
        }
        return true;
    }
    public boolean existingTaskId(TaskMessage taskMessage) {
        Optional<TaskMessage> existingTask = mongoDBService.getTaskMessageById(taskMessage.getId());

        if(existingTask.isPresent()) {
            logger.warn("[ValidationService] Validación fallida: El ID ya existe en la base de datos");
            return false;
        }
        return true;
    }

    public boolean createId(TaskMessage tarea) {
        if (tarea.getId() == null || tarea.getId().isEmpty()) {
            tarea.setId(java.util.UUID.randomUUID().toString());
            logger.info("[ValidationService] Validacion de ID: EL ID no existe en el mensaje, se le crea un ID nuevo");
            return true;
        }
        logger.info("[ValidationService] Validación de ID: El ID ya existe en el mensaje.");
        return false;
    }


    public boolean notExistingId(String taskId) {
        Optional<TaskMessage> notExistingTask = mongoDBService.getTaskMessageById(taskId);

        if(notExistingTask.isPresent()) {
            logger.info("[ValidationService] Validación exitosa: El ID existe en la base de datos");
            return true;
        }
        logger.warn("[ValidationService] Validación fallida: El ID no existe en la base de datos");
        return false;
    }
}
