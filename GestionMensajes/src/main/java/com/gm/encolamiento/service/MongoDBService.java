package com.gm.encolamiento.service;

import java.util.Optional;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.dto.ResponseMessage;
import com.gm.encolamiento.model.TaskMessage;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class MongoDBService {

    private static final Logger logger = LoggerFactory.getLogger(MongoDBService.class);

    @Value("${spring.data.mongodb.uri:mongodb://localhost:27017}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database:ServicioFirmado}")
    private String databaseName;

    @Value("${mongodb.collection.sfc:mensajes_firmas}")
    private String collectionName;

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> collection;

    private final MongoTemplate mongoTemplate;

    public MongoDBService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            mongoClient = MongoClients.create(mongoUri);
            database = mongoClient.getDatabase(databaseName);
            collection = database.getCollection(collectionName);
            logger.info("[MongoDBService] Conexión a MongoDB exitosa. Base de datos: {}, Colección: {}", databaseName, collectionName);
        } catch (Exception e) {
            logger.error("Error al inicializar la conexión a MongoDB: {}", e.getMessage(), e);
            throw new IllegalStateException("Fallo al conectar con MongoDB", e);
        }
    }

    @PreDestroy
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            logger.info(" [MongoDBService] Conexión a MongoDB cerrada.");
        }
    }   

    public void saveOrUpdateTaskMessage(TaskMessage taskMessage) {
        mongoTemplate.save(taskMessage, collectionName);
        logger.info("[MongoDBService] Mensaje guardado exitosamente para el firmante {}", taskMessage.getFirmante());
    }

    public void updateTaskStatus(String id, String status, int intentos, int finalRetryCount) {
        Optional<TaskMessage> taskMessageOptional = getTaskMessageById(id);
        if (taskMessageOptional.isPresent()) {
            TaskMessage task = taskMessageOptional.get();
            task.setStatus(status);
            task.setIntentos(intentos);
            task.setRetryCount(finalRetryCount);
            mongoTemplate.save(task, collectionName);
            logger.info("[MongoDBService] Estado del documento ID '{}' actualizado a '{}", id, status);
        } else {
            logger.warn("[MongoDBService] No se encontró TaskMessage con ID '{}' para actualizar estado.", id);
        }
    }

    public Optional<TaskMessage> getTaskMessageById(String id) {
        TaskMessage task = mongoTemplate.findById(id, TaskMessage.class, collectionName);
        return Optional.ofNullable(task);
    }
    public Optional<ResponseMessage> getResponseMessageById(String id) {
        ResponseMessage task = mongoTemplate.findById(id, ResponseMessage.class, collectionName);
        return Optional.ofNullable(task);
    }
}
