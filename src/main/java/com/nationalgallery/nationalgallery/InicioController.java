package com.nationalgallery.nationalgallery;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.nationalgallery.nationalgallery.model.Historia;
import com.nationalgallery.nationalgallery.model.Obra;
import com.nationalgallery.nationalgallery.repository.HistoriaRepository;
import com.nationalgallery.nationalgallery.repository.ObraRepository;
import com.nationalgallery.nationalgallery.repository.UsuarioRepository;

@Controller
public class InicioController {

	private final UsuarioRepository usuarioRepository;
	private final ObraRepository obraRepository;
	private final HistoriaRepository historiaRepository;

	public InicioController(UsuarioRepository usuarioRepository, ObraRepository obraRepository,
			HistoriaRepository historiaRepository) {
		this.usuarioRepository = usuarioRepository;
		this.obraRepository = obraRepository;
		this.historiaRepository = historiaRepository;
	}

	// Página principal con obras destacadas e hitos históricos reales
	@GetMapping("/")
	public String inicio(Model model) {
		List<Obra> todasObras = obraRepository.findAllByOrderByIdObraAsc();
		List<Obra> destacadas = todasObras.size() > 3 ? todasObras.subList(0, 3) : todasObras;

		List<Historia> todasHistorias = historiaRepository.findAllByOrderByAnioAsc();

		model.addAttribute("obrasDestacadas", destacadas);
		model.addAttribute("totalObras", todasObras.size());
		model.addAttribute("historias", todasHistorias);
		return "index";
	}

	// Página de prueba: muestra cuántos usuarios hay en la base de datos
	@GetMapping("/prueba-bd")
	@ResponseBody
	public String pruebaBd() {
		return "Usuarios en la base de datos: " + usuarioRepository.count();
	}

}
