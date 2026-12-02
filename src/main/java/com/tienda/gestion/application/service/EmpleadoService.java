package com.tienda.gestion.application.service;

import com.tienda.gestion.application.exception.EmpleadoDuplicadoException;
import com.tienda.gestion.application.port.in.EmpleadoUseCase;
import com.tienda.gestion.application.port.out.EmpleadoRepository;
import com.tienda.gestion.domain.model.Empleado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class EmpleadoService implements EmpleadoUseCase {
    private final EmpleadoRepository empleados;
    private final PasswordEncoder encoder;

    public EmpleadoService(EmpleadoRepository empleados, PasswordEncoder encoder) {
        this.empleados = empleados;
        this.encoder = encoder;
    }

    @Override @Transactional(readOnly = true)
    public List<Empleado> listar() { return empleados.listar(); }

    @Override @Transactional
    public Empleado crear(String username, String password, Empleado.Rol rol) {
        if (username == null || !username.matches("[a-z0-9._-]{3,60}"))
            throw new IllegalArgumentException("Usuario: entre 3 y 60 caracteres, usando minúsculas, números, punto, guion o guion bajo.");
        if (password == null || password.isBlank() || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres y como máximo 72 bytes UTF-8.");
        if (rol == null) throw new IllegalArgumentException("Selecciona EDITOR o LECTOR.");
        if (empleados.existeUsuario(username)) throw new EmpleadoDuplicadoException();
        return empleados.crear(username, encoder.encode(password), rol);
    }
}
