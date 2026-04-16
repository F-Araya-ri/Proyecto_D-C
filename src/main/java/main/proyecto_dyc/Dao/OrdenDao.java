package main.proyecto_dyc.Dao;

import main.proyecto_dyc.Model.Orden;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrdenDao {
    private final SessionFactory sessionFactory;

    public OrdenDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    public void GurdarOrden(Orden orden){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(orden);
        transaction.commit();
        session.close();
    }

    public List<Orden> listar() {
        Session session = sessionFactory.openSession();
        List<Orden> ordenes = session.createQuery(
                        "SELECT DISTINCT o FROM Orden o " +
                                "JOIN FETCH o.cliente " +
                                "JOIN FETCH o.items i " +
                                "JOIN FETCH i.producto", Orden.class)
                .getResultList();
        session.close();
        return ordenes;
    }


}
