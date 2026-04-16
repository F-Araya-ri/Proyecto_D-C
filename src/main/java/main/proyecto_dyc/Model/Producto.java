package main.proyecto_dyc.Model;
import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Producto",nullable = false)
    private int Id_Producto;
    @Column(name = "Nombre_Producto",nullable = false,length = 50)
    private String Nombre_Producto;
    @Column(name = "Descripcion",nullable = false,length = 200)
    private  String Descripcion;
    @Column (name = "precioPorMenor",nullable = false)
    private double precioPorMenor;

    public Producto() {}

    public int getId_Producto() {
        return Id_Producto;
    }

    public void setId_Producto(int id_Producto) {
        Id_Producto = id_Producto;
    }

    public String getNombre_Producto() {
        return Nombre_Producto;
    }

    public void setNombre_Producto(String nombre_Producto) {
        Nombre_Producto = nombre_Producto;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String descripcion) {
        Descripcion = descripcion;
    }

    public double getPrecioPorMenor() {
        return precioPorMenor;
    }

    public void setPrecioPorMenor(double precioPorMenor) {
        this.precioPorMenor = precioPorMenor;
    }
}
