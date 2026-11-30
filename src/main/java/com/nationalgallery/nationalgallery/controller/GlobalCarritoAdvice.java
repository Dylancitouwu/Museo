package com.nationalgallery.nationalgallery.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.nationalgallery.nationalgallery.repository.CompraRepository;

import jakarta.servlet.http.HttpSession;

// Comparte en todas las vistas el contador de ítems del carrito y las compras pendientes
@ControllerAdvice
public class GlobalCarritoAdvice {

	private final CompraRepository compraRepository;

	public GlobalCarritoAdvice(CompraRepository compraRepository) {
		this.compraRepository = compraRepository;
	}

	@ModelAttribute("cantidadCarrito")
	public int cantidadCarrito(HttpSession session) {
		@SuppressWarnings("unchecked")
		Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
		if (carrito == null || carrito.isEmpty()) {
			return 0;
		}
		int total = 0;
		for (Integer c : carrito.values()) {
			if (c != null && c > 0) {
				total += c;
			}
		}
		return total;
	}

	@ModelAttribute("comprasPendientesCount")
	public long comprasPendientesCount(HttpSession session) {
		if ("administrador".equals(session.getAttribute("rol"))) {
			return compraRepository.countByEstado("pendiente");
		}
		return 0;
	}

}
