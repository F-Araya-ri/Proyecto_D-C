package main.proyecto_dyc.Controller;

import main.proyecto_dyc.Model.Cliente;
import main.proyecto_dyc.Model.Compania;
import main.proyecto_dyc.Model.Individuo;
import main.proyecto_dyc.Service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller

public class ClienteController {
    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/clientes")
    public String listar (Model model){
        List<Cliente> clientes = clienteService.listar();
        model.addAttribute("clientes",clientes);
        return "clientes";

    }

    @GetMapping("/nuevo")
    public String formulario(Model model){
        model.addAttribute("individuo", new Individuo());
        model.addAttribute("compania", new Compania());
        return "formulario";
    }

    @PostMapping("/guardarindividuo")
    public String Guardarindividuo(Individuo individuo){
        clienteService.guardarIndividuo(individuo);
        return "redirect:/clientes";
    }
    @PostMapping("/guardarcompania")
    public String Guardarcompania(Compania compania){
        clienteService.guardarCompania(compania);
        return "redirect:/clientes";
    }


}