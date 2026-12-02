package com.tienda.gestion.adapter.in.web;

import com.tienda.gestion.application.port.in.EmpleadoUseCase;
import com.tienda.gestion.domain.model.Empleado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/empleados")
@PreAuthorize("hasRole('ADMIN')")
public class EmpleadoController {
    private final EmpleadoUseCase empleados;
    public EmpleadoController(EmpleadoUseCase empleados) { this.empleados = empleados; }
    public record CrearEmpleadoRequest(
            @NotBlank @Pattern(regexp = "[a-z0-9._-]{3,60}", message = "usa 3–60 minúsculas, números, punto, guion o guion bajo") String username,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull Empleado.Rol rol) {}
    @GetMapping
    public ResponseEntity<List<Empleado>> listar() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(empleados.listar());
    }
    @PostMapping
    public ResponseEntity<Empleado> crear(@Valid @RequestBody CrearEmpleadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(empleados.crear(request.username(), request.password(), request.rol()));
    }
}
