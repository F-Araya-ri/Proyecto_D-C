package main.proyecto_dyc.Service;

import main.proyecto_dyc.Dao.ClienteDao;
import main.proyecto_dyc.Model.Cliente;
import main.proyecto_dyc.Model.Compania;
import main.proyecto_dyc.Model.Individuo;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ClienteService {

    private final ClienteDao clienteDao;

    public ClienteService(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public void guardarIndividuo(Individuo individuo){
        clienteDao.Guardarindividuo(individuo);
    }

    public void guardarCompania(Compania compania){
        clienteDao.Guardarcompania(compania);
    }


    public List<Cliente> listar(){
        return clienteDao.listar();
    }
}
