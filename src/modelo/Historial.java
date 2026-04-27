package modelo;

import java.time.LocalDate;

public class Historial {
    private Maquina maquina;
    private Producto producto;
    private int unidadesVendidas;
    private LocalDate fecha;

    public Historial(Maquina maquina, Producto producto, int unidadesVendidas) {
        this.maquina = maquina;
        this.producto = producto;
        this.unidadesVendidas = unidadesVendidas;
        this.fecha = LocalDate.now();
    }

    public Maquina getMaquina() { return maquina; }
    public Producto getProducto() { return producto; }
    public int getUnidadesVendidas() { return unidadesVendidas; }
    public LocalDate getFecha() { return fecha; }
}