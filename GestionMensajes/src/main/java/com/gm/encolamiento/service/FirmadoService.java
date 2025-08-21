package com.gm.encolamiento.service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gm.encolamiento.model.TaskMessage;


@Service
public class FirmadoService {
    private final Logger logger = LoggerFactory.getLogger(FirmadoService.class);
    private final Random random = new Random();

    private static boolean forceSignatureFailure = false;
    private static double randomSignatureFailureRate = 0.2;

    public static void setForceSignatureFailure(boolean forceSignatureFailure) {
        FirmadoService.forceSignatureFailure = forceSignatureFailure;
    }

    public static void setRandomSignatureFailureRate(double randomSignatureFailureRate) {
        FirmadoService.randomSignatureFailureRate = randomSignatureFailureRate;
    }


    public void simularFirma(TaskMessage tarea) throws Exception {
        logger.info("[FirmadoService - {}] Simulando la firma de '{}' (Tipo: {}). Contenido Base64 disponible: {}. Task ID: {}.",
                    tarea.getFirmante(), tarea.getArchivo().getNombre(), tarea.getArchivo().getTipo(),
                    tarea.getArchivo().getContenidoBase64() != null && !tarea.getArchivo().getContenidoBase64().isEmpty(), tarea.getId());
        //Aqui se agrega el proceso de firmado, por ahora es simulado
        // Decide si la simulación de firma debe fallar.
        if (forceSignatureFailure || random.nextDouble() < randomSignatureFailureRate) {
            logger.error("[FirmadoService - {}] ¡ERROR SIMULADO! Fallo al firmar el archivo: {}. Task ID: {}.", tarea.getFirmante(), tarea.getArchivo().getNombre(), tarea.getId());
            tarea.setFalloFirma(tarea.getFalloFirma() + 1); // Incrementa el contador de fallos de firma en la tarea.
            throw new Exception("Error simulado durante el proceso de firma"); // Lanza una excepción.
        }

        try {
            TimeUnit.MILLISECONDS.sleep(100); // Simula un tiempo de procesamiento de la firma.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restablece el flag de interrupción.
            logger.warn("[FirmadoService - {}] Interrupción durante la simulación de firma: {}. Task ID: {}.", tarea.getFirmante(), e.getMessage(), tarea.getId());
        }
        logger.info("[FirmadoService - {}] Simulación de firma exitosa para '{}'. Task ID: {}.", tarea.getFirmante(), tarea.getArchivo().getNombre(), tarea.getId());
    }
}
