package com.gm.encolamiento.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gm.encolamiento.model.TaskMessage;
import com.gm.encolamiento.service.MongoDBService;
import com.gm.encolamiento.service.QueueingService;
import com.gm.encolamiento.service.ValidationService;


@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/signature")
public class SignatureController {

    //private static final Logger logger = LoggerFactory.getLogger(SignatureController.class);

    private final MongoDBService mongoDBService;
    private final ValidationService validationService;
    private final QueueingService queueingService;

    public SignatureController(MongoDBService mongoDBService, ValidationService validationService, QueueingService queueingService) {
        this.mongoDBService = mongoDBService;
        this.validationService = validationService;
        this.queueingService = queueingService;
    }

    //Metodo listo para envio de tarea individual
    @PostMapping("/sendMessage")
    public ResponseEntity<String> enqueueSignatureTask(@RequestBody TaskMessage taskMessage) {
        try {
            if (!validationService.existingTaskId(taskMessage)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El ID ya existe en la base de datos");
            }
            if (!validationService.isValidTaskMessage(taskMessage)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Validación fallida: Revise los campos suministrados.");
            }
            queueingService.enqueueSignatureTask(taskMessage);
            return ResponseEntity.status(HttpStatus.OK).body("Solicitud recibidad con éxito");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al procesar la solicitud: " + e.getMessage());
        }
    }


    //Metodo para buscar tareas por ID
    @GetMapping("/process/{taskId}")
    public ResponseEntity<?> signTaskManually(@PathVariable String taskId) {
        try {
            // 1. Busca la tarea en la base de datos
            if(!validationService.notExistingId(taskId)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El ID no existe en la base de datos");
            }
            Optional<TaskMessage> taskOptional = mongoDBService.getTaskMessageById(taskId);
            // Mostrar TaskMessage en el body
            if (taskOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.OK).body(taskOptional.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tarea no encontrada");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al procesar la solicitud: " + e.getMessage());
        }
    }
}