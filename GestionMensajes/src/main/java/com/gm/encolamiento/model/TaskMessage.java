package com.gm.encolamiento.model;

import java.io.Serializable;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mensaje_firma")
public class TaskMessage {
    
    @Id
    private String id;
    private String firmante;
    private FileInfo archivo;
    private String tipoDocumento;
    private int retryCount = 0;
    private String status; 
    private int intentos; 
    private int falloFirma;
    private int falloNotificacion;
    private String workflowId;

    public TaskMessage() {
        this.id = UUID.randomUUID().toString();
    }
    public TaskMessage(String id, String firmante, FileInfo archivo, String tipoDocumento, int retryCount, String status, int intentos, int falloFirma, int falloNotificacion, String workflowId) {
        this();
        this.firmante = firmante;
        this.archivo = archivo;
        this.tipoDocumento = tipoDocumento;
        this.retryCount = retryCount;
        this.status = status;
        this.intentos = intentos;
        this.falloFirma = falloFirma;
        this.falloNotificacion = falloNotificacion;
        this.workflowId = workflowId;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getFirmante() {
        return firmante;
    }
    public void setFirmante(String firmante) {
        this.firmante = firmante;
    }
    public FileInfo getArchivo() {
        return archivo;
    }
    public void setArchivo(FileInfo archivo) {
        this.archivo = archivo;
    }
    public String getTipoDocumento() {
        return tipoDocumento;
    }
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public int getRetryCount() {
        return retryCount;
    }  
    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public int getIntentos() {
        return intentos;
    }
    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    public int getFalloFirma() {
        return falloFirma;
    }
    public void setFalloFirma(int falloFirma) {
        this.falloFirma = falloFirma;
    }
    public int getFalloNotificacion() {
        return falloNotificacion;
    }
    public void setFalloNotificacion(int falloNotificacion) {
        this.falloNotificacion = falloNotificacion;
    }
    public String getWorkflowId() {
        return workflowId;
    }
    public void setWorkflowId(String workflowId) {
        this.workflowId = workflowId;
    }

    @Override
    public String toString() {
        return "TaskMessage{" +
                "id='" + id + '\'' +
                ", firmante='" + firmante + '\'' +
                ", archivo=" + archivo + '\'' +
                ", tipoDocumento='" + tipoDocumento + '\'' +
                ", retryCount=" + retryCount + '\'' +
                ", status='" + status + '\'' +
                ", intentos=" + intentos + '\'' +
                ", falloFirma=" + falloFirma + '\'' +
                ", falloNotificacion=" + falloNotificacion + '\'' +
                ", workflowId='" + workflowId + '\'' +
                '}';
    }

    public static class FileInfo implements Serializable {
        private String nombre;
        private String contenidoBase64;
        private String tipo;

        public FileInfo() {} 

        public FileInfo(String nombre, String contenidoBase64, String tipo) {
            this.nombre = nombre;
            this.contenidoBase64 = contenidoBase64;
            this.tipo = tipo;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getContenidoBase64() {
            return contenidoBase64;
        }

        public void setContenidoBase64(String contenidoBase64) {
            this.contenidoBase64 = contenidoBase64;
        }

        public String getTipo() {
            return tipo;
        }

        public void setTipo(String tipo) {
            this.tipo = tipo;
        }
    }
}
