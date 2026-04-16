package main.proyecto_dyc.Controller;

import main.proyecto_dyc.Model.Hardware;
import main.proyecto_dyc.Model.Manual;
import main.proyecto_dyc.Model.Producto;
import main.proyecto_dyc.Model.Software;
import main.proyecto_dyc.Service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/Productos")
    public String listar(Model model){
        List<Producto> productos = productoService.listar();
        model.addAttribute("productos",productos);
        return "Productos";
    }
    @GetMapping("/nuevoProducto")
    public String NuevoProducto(Model model){
        model.addAttribute("manual",new Manual());
        model.addAttribute("hardware",new Hardware());
        model.addAttribute("software",new Software());
        return "NuevoProducto";
    }

    @PostMapping("/GuardarManual")
    public String GuardarManual(Manual manual){
        productoService.GuardarManual(manual);
        return "redirect:/Productos";
    }

    @PostMapping("/GuardarSoftware")
    public String Guardarsoftware(Software software){
        productoService.Guardarsoftware(software);
        return "redirect:/Productos";
    }

    @PostMapping("/GuardarHardware")
    public String Guardarhardware(Hardware hardware){
        productoService.Guardarhardware(hardware);
        return "redirect:/Productos";
    }


}
