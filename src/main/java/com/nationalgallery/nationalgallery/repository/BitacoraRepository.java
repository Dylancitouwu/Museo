package com.nationalgallery.nationalgallery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nationalgallery.nationalgallery.model.Bitacora;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {

	List<Bitacora> findAllByOrderByFechaHoraDesc();

}
