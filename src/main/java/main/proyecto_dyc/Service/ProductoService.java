package main.proyecto_dyc.Service;

import main.proyecto_dyc.Dao.ProductoDao;
import main.proyecto_dyc.Model.Hardware;
import main.proyecto_dyc.Model.Manual;
import main.proyecto_dyc.Model.Producto;
import main.proyecto_dyc.Model.Software;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoDao productoDao;

    public ProductoService(ProductoDao productoDao) {
        this.productoDao = productoDao;
    }

    public void GuardarManual(Manual manual){
        productoDao.GuradarManual(manual);
    }
    public void Guardarsoftware(Software software){
        productoDao.Guradarsoftware(software);
    }
    public void Guardarhardware(Hardware hardware){
        productoDao.Guradarhardware(hardware);
    }
    public List<Producto>listar(){return productoDao.listar();}


}
