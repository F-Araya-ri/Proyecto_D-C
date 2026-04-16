package main.proyecto_dyc.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "compañias")
@PrimaryKeyJoinColumn(name = "id_cliente")
public class Compania extends Cliente {
    @Column(name = "contacto",nullable = false,length = 150)
    private String Contacto;
    @Column(name = "descuento",nullable = false, length = 10)
    private int Descuento;

    public Compania(String contacto, int descuento) {
        Contacto = contacto;
        Descuento = descuento;
    }

    public Compania() {}



    public int getDescuento() {
        return Descuento;
    }

    public void setDescuento(int descuento) {
        if (descuento < 0 || descuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        this.Descuento = descuento;
    }

    public String getContacto() {
        return Contacto;
    }

    public void setContacto(String contacto) {
        Contacto = contacto;
    }
}
