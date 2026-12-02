package com.tienda.gestion.domain.model;

/** Información pública de una cuenta de empleado. Nunca incluye contraseña ni hash. */
public record Empleado(Long id, String username, Rol rol, boolean enabled) {
    public enum Rol { EDITOR, LECTOR }
}
