package main.proyecto_dyc.Dao;

import jakarta.persistence.EntityManager;
import main.proyecto_dyc.Model.Cliente;
import main.proyecto_dyc.Model.Compania;
import main.proyecto_dyc.Model.Individuo;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClienteDao {
    private final SessionFactory sessionFactory;


    public ClienteDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void Guardarindividuo(Individuo individuo){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(individuo);
        transaction.commit();
        session.close();
    }
    public void Guardarcompania(Compania compania){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(compania);
        transaction.commit();
        session.close();
    }

    public List<Cliente> listar(){
        Session session = sessionFactory.openSession();
        List<Cliente> clientes = session.createQuery("FROM Cliente",Cliente.class).getResultList();
        session.close();
        return clientes;
    }

    public Cliente BuscarporId(int id){
        try(Session session = sessionFactory.openSession()){
            return session.get(Cliente.class,id);

        }
    }


}