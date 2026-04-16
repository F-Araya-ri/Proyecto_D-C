package main.proyecto_dyc.Model;
import jakarta.persistence.*;

@Entity
@Table(name = "hardware")
public class Hardware extends Producto implements Taxable {
    @Column(name = "PeriodoGarantia",nullable = false,length = 20)
    private int PeriodoGarantia;


    public Hardware(int periodoGarantia) {PeriodoGarantia = periodoGarantia;}

    public Hardware() {

    }

    @Override
    public double getTax() {
        return getPrecioPorMenor() * 0.13;
    }

    public int getPeriodoGarantia() {
        return PeriodoGarantia;
    }

    public void setPeriodoGarantia(int periodoGarantia) {
        PeriodoGarantia = periodoGarantia;
    }
}
