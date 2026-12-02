package com.tienda.gestion.application.exception;

public class EmpleadoDuplicadoException extends RuntimeException {
    public EmpleadoDuplicadoException() { super("El nombre de usuario ya está registrado. Elige otro."); }
}
