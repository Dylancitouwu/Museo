package com.nationalgallery.nationalgallery.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nationalgallery.nationalgallery.model.Compra;
import com.nationalgallery.nationalgallery.model.LineaCarrito;
import com.nationalgallery.nationalgallery.model.Producto;
import com.nationalgallery.nationalgallery.repository.ProductoRepository;
import com.nationalgallery.nationalgallery.service.BitacoraService;
import com.nationalgallery.nationalgallery.service.CompraService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class CarritoController {

	private final ProductoRepository productoRepository;
	private final CompraService compraService;
	private final BitacoraService bitacoraService;

	public CarritoController(ProductoRepository productoRepository, CompraService compraService,
			BitacoraService bitacoraService) {
		this.productoRepository = productoRepository;
		this.compraService = compraService;
		this.bitacoraService = bitacoraService;
	}

	private boolean esCliente(HttpSession session) {
		return "cliente".equals(session.getAttribute("rol"));
	}

	private boolean esPersonalInterno(HttpSession session) {
		Object rol = session.getAttribute("rol");
		return "administrador".equals(rol) || "empleado".equals(rol);
	}

	// El carrito se guarda en la sesión: un mapa de "id del producto" -> "cantidad"
	@SuppressWarnings("unchecked")
	private Map<Long, Integer> obtenerCarrito(HttpSession session) {
		Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
		if (carrito == null) {
			carrito = new LinkedHashMap<>();
			session.setAttribute("carrito", carrito);
		}
		return carrito;
	}

	private int contarUnidades(Map<Long, Integer> carrito) {
		int n = 0;
		for (Integer c : carrito.values()) {
			if (c != null && c > 0) {
				n += c;
			}
		}
		return n;
	}

	// Agregar un producto al carrito (funciona tanto desde Tienda como desde Detalle, con o sin sesión previa)
	@PostMapping("/carrito/agregar")
	public String agregar(@RequestParam("idProducto") Long idProducto,
			@RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
			@RequestParam(value = "origen", required = false) String origen,
			@RequestParam(value = "tipoActual", required = false) String tipoActual,
			HttpSession session, RedirectAttributes ra) {

		if (esPersonalInterno(session)) {
			ra.addFlashAttribute("error",
					"Estás conectado con un perfil de personal del museo. Cierra sesión e ingresa como Cliente para armar compras.");
			return "redirect:/tienda";
		}

		Producto p = productoRepository.findById(idProducto).orElse(null);
		if (p == null) {
			ra.addFlashAttribute("error", "El producto seleccionado no existe.");
			return "redirect:/tienda";
		}
		if (cantidad == null || cantidad < 1) {
			cantidad = 1;
		}

		Map<Long, Integer> carrito = obtenerCarrito(session);
		int nuevaCantidad = carrito.getOrDefault(idProducto, 0) + cantidad;
		if (nuevaCantidad > p.getStock()) {
			ra.addFlashAttribute("error", "No hay suficiente stock disponible de «" + p.getNombre() + "» (máximo " + p.getStock() + ").");
			return "tienda".equals(origen) ? "redirect:/tienda" : "redirect:/tienda/" + idProducto;
		}
		carrito.put(idProducto, nuevaCantidad);
		session.setAttribute("carrito", carrito);

		int totalUnidades = contarUnidades(carrito);
		ra.addFlashAttribute("exito",
				"Se agregó «" + p.getNombre() + "» al carrito (" + totalUnidades + " artículo(s) en tu lista).");

		if ("tienda".equals(origen)) {
			if (tipoActual != null && !tipoActual.isBlank()) {
				return "redirect:/tienda?tipo=" + tipoActual;
			}
			return "redirect:/tienda";
		}
		return "redirect:/carrito";
	}

	// Ver la lista completa de ítems agregados al carrito
	@GetMapping("/carrito")
	public String verCarrito(HttpSession session, Model model) {
		List<LineaCarrito> lineas = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		int totalArticulos = 0;
		boolean hayEntradas = false;

		Map<Long, Integer> carrito = obtenerCarrito(session);
		Iterator<Map.Entry<Long, Integer>> it = carrito.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Long, Integer> item = it.next();
			Producto p = productoRepository.findById(item.getKey()).orElse(null);
			if (p == null || item.getValue() == null || item.getValue() < 1) {
				it.remove();
				continue;
			}
			int cant = item.getValue();
			BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(cant));
			lineas.add(new LineaCarrito(p, cant, subtotal));
			total = total.add(subtotal);
			totalArticulos += cant;
			if ("entrada".equals(p.getTipo())) {
				hayEntradas = true;
			}
		}

		model.addAttribute("lineas", lineas);
		model.addAttribute("total", total);
		model.addAttribute("totalArticulos", totalArticulos);
		model.addAttribute("hayEntradas", hayEntradas);
		model.addAttribute("hoy", LocalDate.now().toString());
		return "carrito";
	}

	// Actualizar la cantidad (+ / -) de un ítem directamente en la lista del carrito
	@PostMapping("/carrito/actualizar")
	public String actualizarCantidad(@RequestParam("idProducto") Long idProducto,
			@RequestParam("cantidad") Integer cantidad,
			HttpSession session, RedirectAttributes ra) {

		Map<Long, Integer> carrito = obtenerCarrito(session);
		if (cantidad == null || cantidad <= 0) {
			carrito.remove(idProducto);
			session.setAttribute("carrito", carrito);
			ra.addFlashAttribute("exito", "Producto quitado de la lista.");
			return "redirect:/carrito";
		}

		Producto p = productoRepository.findById(idProducto).orElse(null);
		if (p == null) {
			carrito.remove(idProducto);
			return "redirect:/carrito";
		}
		if (cantidad > p.getStock()) {
			ra.addFlashAttribute("error", "Solo quedan " + p.getStock() + " unidades disponibles de «" + p.getNombre() + "».");
			carrito.put(idProducto, p.getStock());
			return "redirect:/carrito";
		}

		carrito.put(idProducto, cantidad);
		session.setAttribute("carrito", carrito);
		return "redirect:/carrito";
	}

	// Quitar un producto del carrito
	@PostMapping("/carrito/quitar/{id}")
	public String quitar(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
		obtenerCarrito(session).remove(id);
		ra.addFlashAttribute("exito", "Producto eliminado del carrito.");
		return "redirect:/carrito";
	}

	// Vaciar toda la lista del carrito
	@PostMapping("/carrito/vaciar")
	public String vaciar(HttpSession session, RedirectAttributes ra) {
		obtenerCarrito(session).clear();
		ra.addFlashAttribute("exito", "Se vació la lista del carrito.");
		return "redirect:/carrito";
	}

	// Enviar la lista del carrito a aprobación del administrador
	@PostMapping("/carrito/comprar")
	public String comprar(@RequestParam(value = "fechaVisita", required = false) String fechaVisita,
			HttpServletRequest request, HttpSession session, RedirectAttributes ra) {

		Map<Long, Integer> carrito = obtenerCarrito(session);
		if (carrito.isEmpty()) {
			ra.addFlashAttribute("error", "Tu carrito está vacío. Agrega productos desde la tienda.");
			return "redirect:/carrito";
		}

		if (session.getAttribute("rol") == null) {
			ra.addFlashAttribute("error", "Inicia sesión como cliente para enviar tu carrito a aprobación (tus productos siguen guardados).");
			return "redirect:/login?next=/carrito";
		}
		if (!esCliente(session)) {
			ra.addFlashAttribute("error", "Solo una cuenta con rol Cliente puede enviar solicitudes de compra.");
			return "redirect:/carrito";
		}

		// ¿Hay entradas en el carrito? Entonces validamos la fecha de visita
		boolean hayEntradas = false;
		for (Long idProducto : carrito.keySet()) {
			Producto p = productoRepository.findById(idProducto).orElse(null);
			if (p != null && "entrada".equals(p.getTipo())) {
				hayEntradas = true;
			}
		}

		LocalDate fecha = null;
		if (hayEntradas) {
			if (fechaVisita == null || fechaVisita.isBlank()) {
				ra.addFlashAttribute("error", "Elige la fecha de visita para tus entradas.");
				return "redirect:/carrito";
			}
			try {
				fecha = LocalDate.parse(fechaVisita);
			} catch (Exception e) {
				ra.addFlashAttribute("error", "La fecha de visita no es válida.");
				return "redirect:/carrito";
			}
			if (fecha.isBefore(LocalDate.now())) {
				ra.addFlashAttribute("error", "La fecha de visita no puede ser anterior a hoy.");
				return "redirect:/carrito";
			}
		}

		Long idUsuario = (Long) session.getAttribute("idUsuario");
		try {
			Compra compra = compraService.comprar(idUsuario, carrito, fecha);
			bitacoraService.registrar("Solicitud de compra enviada a aprobación #" + compra.getIdCompra(), request, idUsuario);
			carrito.clear();
			session.setAttribute("carrito", carrito);
			ra.addFlashAttribute("exito",
					"¡Solicitud #" + compra.getIdCompra() + " enviada a aprobación! El administrador revisará tus productos.");
			return "redirect:/cliente";
		} catch (IllegalArgumentException e) {
			ra.addFlashAttribute("error", e.getMessage());
			return "redirect:/carrito";
		}
	}

}
