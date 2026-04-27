package servicio;

import dao.MaquinaDao;
import dao.StockDao;
import dao.HistorialDao;
import modelo.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.time.LocalDate;

public class Gestor {

    private final StockDao stockDao;
    private final MaquinaDao maquinaDao;
    private final HistorialDao historialDao;

    public Gestor(StockDao stockDao, MaquinaDao maquinaDao, HistorialDao historialDao) {
        this.stockDao = stockDao;
        this.maquinaDao = maquinaDao;
        this.historialDao = historialDao;
    }


    // LÓGICA DE REPOSICIÓN

    /**
     * Calcula el consumo diario promedio de un producto en una máquina a partir de su historial de ventas. Si no hay ventas, devuelve 0.
     * @param maquinaId
     * @param productoId
     * @return consumo diario promedio
     */
    private int calcularConsumoDiario(int maquinaId, int productoId) {
        List<Historial> ventas = historialDao.consultarHistorialStock(maquinaId, productoId);

        if (ventas.isEmpty()) return 0;

        int totalUnidades = 0;
        for (Historial v : ventas) {
            totalUnidades += v.getUnidadesVendidas();
        }

        Set<LocalDate> diasConVentas = new HashSet<>();
        for (Historial v : ventas) {
            diasConVentas.add(v.getFecha());
        }

        return (int) Math.round(totalUnidades / diasConVentas.size());
    }
    public List<Maquina> listarMaquinas() {
        return maquinaDao.listarMaquinas();
    }

    /**
     * Calcula el número de días hasta el agotamiento predicho de un producto en una máquina a partir de su stock actual y su consumo diario promedio. Si el consumo es 0, devuelve Integer.MAX_VALUE.
     * @param stock
     * @return
     */
    private int diasHastaAgotamiento(Stock stock) {
        int consumoDiario = calcularConsumoDiario(stock.getMaquina().getId(), stock.getProducto().getId());
        if (consumoDiario <= 0) return Integer.MAX_VALUE;
        return (int) (stock.getCantidad() / consumoDiario);
    }

    /**
     * Calcula la fecha límite de reposición de un producto en una máquina a partir del número de días hasta el agotamiento predicho. Si el consumo es 0, devuelve LocalDate.MAX.
     * @param stock
     * @return fecha límite de reposición
     */
    public LocalDate fechaLimiteReposicion(Stock stock) {
        int dias = diasHastaAgotamiento(stock);
        if (dias == Integer.MAX_VALUE) return LocalDate.MAX;
        return LocalDate.now().plusDays(dias - 1);
    }

    /**
     * Determina si un producto en una máquina necesita reposición comparando la fecha límite de reposición con la fecha actual. Si la fecha límite es anterior o igual a la fecha actual, devuelve true; de lo contrario, devuelve false.
     * @param stock
     * @return true si necesita reposición, false si no necesita reposición
    */
    public boolean necesitaReposicion(Stock stock) {
        return fechaLimiteReposicion(stock).compareTo(LocalDate.now()) <= 0;
    }

    /**
     * Devuelve una lista de los productos que necesitan reposición en una máquina dada por su ID. Si la máquina no existe, lanza NoSuchElementException.
     * @param maquinaId
     * @return lista de stock de los productos que necesitan reposición en la máquina
     */
    public List<Stock> detectarReposicion(int maquinaId) {
        maquinaDao.encontrarMaquinaPorID(maquinaId).orElseThrow(NoSuchElementException::new);

        List<Stock> resultado = new ArrayList<>();
        for (Stock s : stockDao.listarStockMaquina(maquinaId)) {
            if (necesitaReposicion(s)) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    
    
    @Override
    public List<Producto> listarProductos() {
        return lista;
    }
   
}