package com.fincontrol.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fincontrol.model.Meta;

@Repository
public interface MetaRepository extends JpaRepository<Meta, Long>{
    List<Meta> findByUsuario_Id(Long idUsuario);

    boolean existsByIdAndUsuario_Id(Long id, Long idUsuario);

    Optional<Meta> findByIdAndUsuario_Id(Long id, Long usuarioId);
}
