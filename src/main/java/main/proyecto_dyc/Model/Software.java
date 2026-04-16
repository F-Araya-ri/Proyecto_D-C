package main.proyecto_dyc.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "software")
public class Software extends Producto{
    @Column(name = "Licencia",nullable = false,length = 50)
    private String Licencia;


    public Software(String licencia) {Licencia = licencia;}

    public Software() {

    }

    public String getLicencia() {
        return Licencia;
    }

    public void setLicencia(String licencia) {
        Licencia = licencia;
    }
}
