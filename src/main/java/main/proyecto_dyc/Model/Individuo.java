package main.proyecto_dyc.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "individuo")
public class Individuo extends Cliente {
    @Column(name = "NumeroLic",nullable = false,length = 50)
    private String NumeroLic;

    public Individuo(String numeroLic) {NumeroLic = numeroLic;}

    public Individuo() {}

    public String getNumeroLic() {
        return NumeroLic;
    }

    public void setNumeroLic(String numeroLic) {
        NumeroLic = numeroLic;
    }
}
