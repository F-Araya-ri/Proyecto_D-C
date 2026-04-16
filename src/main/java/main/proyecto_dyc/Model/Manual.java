package main.proyecto_dyc.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "manual")
public class Manual extends Producto{
    @Column(name = "nombre_autor",nullable = false,length = 50)
    private String Autor;

    public Manual(String autor) {Autor = autor;}

    public Manual() {

    }

    public String getAutor() {return Autor;}

    public void setAutor(String autor) {Autor = autor;}
}
