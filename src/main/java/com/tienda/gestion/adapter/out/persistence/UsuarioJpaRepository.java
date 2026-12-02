package com.tienda.gestion.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByUsername(String username);
    java.util.List<UsuarioEntity> findByRolIn(java.util.Collection<UsuarioEntity.Rol> roles, org.springframework.data.domain.Sort sort);
}
