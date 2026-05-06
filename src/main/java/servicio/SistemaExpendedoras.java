package servicio;

import dao.impl.*;
import modelo.*;
import java.time.LocalDate;
import java.util.List;

public class SistemaExpendedoras {

    private static SistemaExpendedoras instancia;
    private final Gestor gestor;

    private SistemaExpendedoras() {
        this.gestor = new Gestor(
            new StockDaoImpl(),
            new MaquinaDaoImpl(),
            new ProductoDaoImpl(),
            new HistorialDaoImpl()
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

    // Stock
    public void registrarStock(Stock s) { gestor.registrarStock(s); }
    public List<Stock> obtenerInventario(int maquinaId) { return gestor.obtenerInventario(maquinaId); }
    public void registrarVenta(int maquinaId, int productoId, int unidades) { gestor.registrarVenta(maquinaId, productoId, unidades); }

    // Reposición
    public boolean necesitaReposicion(Stock s) { return gestor.necesitaReposicion(s); }
    public LocalDate fechaLimiteReposicion(Stock s) { return gestor.fechaLimiteReposicion(s); }
    public List<Stock> detectarReposicion(int maquinaId) { return gestor.detectarReposicion(maquinaId); }
    public void reponerMaquina(int maquinaId) { gestor.reponerMaquina(maquinaId); }
    
 // Historial
    public List<Historial> consultarHistorial() { return gestor.consultarHistorial(); }
    public List<Historial> consultarHistorialMaquina(int maquinaId) { return gestor.consultarHistorialMaquina(maquinaId); }
}