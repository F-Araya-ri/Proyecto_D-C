package main.proyecto_dyc.Model;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "clientes")
@Inheritance (strategy = InheritanceType.JOINED)
public abstract class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente",nullable = false)
    private int Id;
    @Column(name = "direccion",nullable = false, length = 200)
    private String Direccion;
    @Column(name = "nombre_cliente",nullable = false,length = 150)
    private String Nombre;
    @Column(name = "Telefono_cliente",nullable = false,length = 20)
    private String Telefono;
    @OneToMany(mappedBy = "cliente",cascade = CascadeType.ALL)
    private List<Orden> ordenes;

    public Cliente() {}

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getDireccion() {
        return Direccion;
    }

    public void setDireccion(String direccion) {
        Direccion = direccion;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String nombre) {
        Nombre = nombre;
    }

    public String getTelefono() {
        return Telefono;
    }

    public void setTelefono(String telefono) {
        Telefono = telefono;
    }

    @Override
    public String toString() {
        return "Nombre: " + Nombre +" Numero: " + Telefono;
    }
}
