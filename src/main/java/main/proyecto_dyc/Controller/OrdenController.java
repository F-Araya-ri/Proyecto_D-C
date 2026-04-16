package main.proyecto_dyc.Controller;

import main.proyecto_dyc.Model.Cliente;
import main.proyecto_dyc.Model.Orden;
import main.proyecto_dyc.Model.Producto;
import main.proyecto_dyc.Service.ClienteService;
import main.proyecto_dyc.Service.OrdenService;
import main.proyecto_dyc.Service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class OrdenController {
    private final OrdenService ordenService;
    private final ClienteService clienteService;
    private final ProductoService productoService;



    public OrdenController(OrdenService ordenService, ClienteService clienteService, ProductoService productoService) {
        this.ordenService = ordenService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }


    @GetMapping("/Orden")
    public String listar (Model model){
        List<Orden> ordenes = ordenService.listar();
        model.addAttribute("Ordenes",ordenes);
        return "Orden";
    }

    @GetMapping("/NuevaOrden")
    public String NuevaOrden(Model model){
        List<Cliente> clientes = clienteService.listar();
        List<Producto> productos = productoService.listar();
        model.addAttribute("Producto",productos);
        model.addAttribute("Clientes",clientes);
        model.addAttribute("Orden",new Orden());
        return "NuevaOrden";
    }

    @PostMapping ("/guardarOrden")
    public  String guardarOrden(
            @RequestParam("clienteId") int clienteId,
            @RequestParam("productoIds[]") List<Integer> productoIds,
            @RequestParam("cantidades[]") List<Integer> cantidades) {
        ordenService.GuardarOrden(clienteId, productoIds, cantidades); // solo delega
        return "redirect:/Orden";
    }





}
