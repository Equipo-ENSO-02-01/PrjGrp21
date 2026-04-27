package servicio;

import dao.impl.*;
import modelo.*;

public class SistemaExpendedoras {

    private static SistemaExpendedoras instancia;
    private final Gestor gestor;

    private SistemaExpendedoras() {
        this.gestor = new Gestor(
            new MaquinaDaoImpl(),
            new ProductoDaoImpl()
        );
    }

    public static SistemaExpendedoras getInstance() {
        if (instancia == null) {
            instancia = new SistemaExpendedoras();
        }
        return instancia;
    }

    // Necesario para resetear entre tests de JUnit
    public static void resetInstancia() {
        instancia = null;
    }

    // Máquinas
    public void registrarMaquina(Maquina m) { gestor.registrarMaquina(m); }
    public List<Maquina> listarMaquinas() { return gestor.listarMaquinas(); }

    // Productos
    public void registrarProducto(Producto p) { gestor.registrarProducto(p); }
    public List<Producto> listarProductos() { return gestor.listarProductos(); }
}