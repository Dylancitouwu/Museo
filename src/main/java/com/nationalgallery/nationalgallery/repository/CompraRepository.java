package com.nationalgallery.nationalgallery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nationalgallery.nationalgallery.model.Compra;

public interface CompraRepository extends JpaRepository<Compra, Long> {

	List<Compra> findByIdUsuarioOrderByFechaDesc(Long idUsuario);

	List<Compra> findAllByOrderByFechaDesc();

	long countByEstado(String estado);

}
