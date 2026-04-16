package main.proyecto_dyc.Dao;

import main.proyecto_dyc.Model.Hardware;
import main.proyecto_dyc.Model.Manual;
import main.proyecto_dyc.Model.Producto;
import main.proyecto_dyc.Model.Software;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductoDao {
    private final SessionFactory sessionFactory;

    public ProductoDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    public void GuradarManual(Manual manual){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(manual);
        transaction.commit();
        session.close();
    }
    public void Guradarsoftware(Software software){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(software);
        transaction.commit();
        session.close();
    }
    public void Guradarhardware(Hardware hardware){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(hardware);
        transaction.commit();
        session.close();
    }

    public List<Producto> listar(){
        Session session = sessionFactory.openSession();
        List<Producto> productos = session.createQuery("FROM Producto",Producto.class).getResultList();
        session.close();
        return productos;
    }
    public Producto BuscarPorId (int id){
        try(Session session = sessionFactory.openSession();){
            return session.get(Producto.class,id);
        }
    }


}
