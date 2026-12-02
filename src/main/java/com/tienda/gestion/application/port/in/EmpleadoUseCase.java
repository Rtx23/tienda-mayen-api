package com.tienda.gestion.application.port.in;

import com.tienda.gestion.domain.model.Empleado;
import java.util.List;

public interface EmpleadoUseCase {
    List<Empleado> listar();
    Empleado crear(String username, String password, Empleado.Rol rol);
}
