package com.tienda.gestion.application.port.out;

import com.tienda.gestion.domain.model.Empleado;
import java.util.List;

public interface EmpleadoRepository {
    List<Empleado> listar();
    boolean existeUsuario(String username);
    Empleado crear(String username, String passwordHash, Empleado.Rol rol);
}
