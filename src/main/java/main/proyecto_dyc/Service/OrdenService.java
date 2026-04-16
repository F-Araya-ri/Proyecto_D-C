package main.proyecto_dyc.Service;

import main.proyecto_dyc.Dao.ClienteDao;
import main.proyecto_dyc.Dao.OrdenDao;
import main.proyecto_dyc.Dao.ProductoDao;
import main.proyecto_dyc.Model.Cliente;
import main.proyecto_dyc.Model.ItemOrden;
import main.proyecto_dyc.Model.Orden;
import main.proyecto_dyc.Model.Producto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrdenService {

    private final OrdenDao ordenDao;
    private final ClienteDao clienteDao;
    private final ProductoDao productoDao;

    public OrdenService(OrdenDao ordenDao, ClienteDao clienteDao, ProductoDao productoDao) {
        this.ordenDao = ordenDao;
        this.clienteDao = clienteDao;
        this.productoDao = productoDao;
    }

    public void GuardarOrden(int id,List<Integer> ProductosID,List<Integer> Cantidades){
        Cliente cliente = clienteDao.BuscarporId(id);
        List<ItemOrden> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i<ProductosID.size(); i++){
            Producto producto = productoDao.BuscarPorId(ProductosID.get(i));

            ItemOrden Item = new ItemOrden();
            Item.setProducto(producto);
            Item.setCantidad(Cantidades.get(i));
            Item.setNumeroLinea(i+1);
            items.add(Item);
            total = total.add(BigDecimal.valueOf(producto.getPrecioPorMenor() * Cantidades.get(i)));
        }
        Orden orden = new Orden();
        orden.setCliente(cliente);
        orden.setFechaOrden(new Date());
        orden.setTotalOrden(total);
        orden.setItems(items);
        items.forEach(item -> item.setOrden(orden));

        ordenDao.GurdarOrden(orden);

    }

    public List<Orden> listar(){
        return ordenDao.listar();
    }


}
