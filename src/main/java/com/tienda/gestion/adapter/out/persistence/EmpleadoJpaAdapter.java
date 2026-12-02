package com.tienda.gestion.adapter.out.persistence;

import com.tienda.gestion.application.exception.EmpleadoDuplicadoException;
import com.tienda.gestion.application.port.out.EmpleadoRepository;
import com.tienda.gestion.domain.model.Empleado;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class EmpleadoJpaAdapter implements EmpleadoRepository {
    private final UsuarioJpaRepository usuarios;
    public EmpleadoJpaAdapter(UsuarioJpaRepository usuarios) { this.usuarios = usuarios; }
    @Override public List<Empleado> listar() {
        return usuarios.findByRolIn(List.of(UsuarioEntity.Rol.EDITOR, UsuarioEntity.Rol.LECTOR), Sort.by("username"))
                .stream().map(this::publico).toList();
    }
    @Override public boolean existeUsuario(String username) { return usuarios.findByUsername(username).isPresent(); }
    @Override public Empleado crear(String username, String passwordHash, Empleado.Rol rol) {
        try {
            return publico(usuarios.saveAndFlush(new UsuarioEntity(username, passwordHash, UsuarioEntity.Rol.valueOf(rol.name()))));
        } catch (DataIntegrityViolationException ex) {
            // La restricción UNIQUE también protege dos altas simultáneas con el mismo usuario.
            throw new EmpleadoDuplicadoException();
        }
    }
    private Empleado publico(UsuarioEntity entity) {
        return new Empleado(entity.getId(), entity.getUsername(), Empleado.Rol.valueOf(entity.getRol().name()), entity.isEnabled());
    }
}
