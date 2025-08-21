package com.gm.encolamiento.dto;

public class ResponseMessage {
    private String contenidoBase64;
    private String status;

    public ResponseMessage(String contenidoBase64, String status) {
        this.contenidoBase64 = contenidoBase64;
        this.status = status;
    }

    public ResponseMessage() {
    }

    public String getContenidoBase64() {
        return contenidoBase64;
    }

    public void setContenidoBase64(String contenidoBase64) {
        this.contenidoBase64 = contenidoBase64;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
