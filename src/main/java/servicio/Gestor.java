package servicio;

import dao.MaquinaDao;
import dao.StockDao;
import dao.ProductoDao;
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
    private final ProductoDao productoDao;
    private final HistorialDao historialDao;

    public Gestor(StockDao stockDao, MaquinaDao maquinaDao, ProductoDao productoDao, HistorialDao historialDao) {
        this.stockDao = stockDao;
        this.maquinaDao = maquinaDao;
        this.productoDao = productoDao;
        this.historialDao = historialDao;
    }

    // ---Máquinas---

    public void registrarMaquina(Maquina maquina) {
        maquinaDao.registrarMaquina(maquina);
    }
    
    public List<Maquina> listarMaquinas() {
        return maquinaDao.listarMaquinas();
    }

    // ---Productos---

    public void registrarProducto(Producto producto) {
        productoDao.registrarProducto(producto);
    }
    
    public List<Producto> listarProductos() {
        return productoDao.listarProductos();
    }
    
    //---Stock---

    public void registrarStock(Stock stock) {
        stockDao.nuevoStock(stock);
    }
    
    /**
     * Registra la venta de un producto en una máquina dada por sus IDs y la cantidad vendida. Si la máquina o el producto no existen, o si no hay suficiente stock, lanza NoSuchElementException.
     * @param maquinaId
     * @param productoId
     * @param cantidad
     */
    public void registrarVenta(int maquinaId, int productoId, int cantidad) {
        if (cantidad < 0)
        		throw new IllegalArgumentException("La cantidad no puede ser menor que 0");
        if (cantidad == 0)
    			throw new IllegalArgumentException("La cantidad no puede ser igual a 0");
    		maquinaDao.encontrarMaquinaPorID(maquinaId).orElseThrow(NoSuchElementException::new);   //Si no existe la máquina, lanza NoSuchElementException
        List<Stock> stocks = stockDao.listarStockMaquina(maquinaId);
        for (Stock s : stocks) {
            if (s.getProducto().getId() == productoId) {
                s.vender(cantidad);
                stockDao.actualizarStock(s);
                historialDao.añadirHistorial(new Historial(s.getMaquina(), s.getProducto(), cantidad));
                return;
            }
        }
        throw new NoSuchElementException();
    }
    
    /**
     * Devuelve el stock de una máquina dada por su ID. Si no hay, devuelve lista vacía. Si la máquina no existe, lanza NoSuchElementException.
     * @param maquinaId
     * @return lista de stock de la máquina
     */
    public List<Stock> obtenerInventario(int maquinaId) {
        maquinaDao.encontrarMaquinaPorID(maquinaId).orElseThrow(NoSuchElementException::new);
        return stockDao.listarStockMaquina(maquinaId);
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

        if (totalUnidades == 0) return 0;
        
        Set<LocalDate> diasConVentas = new HashSet<>();
        for (Historial v : ventas) {
            diasConVentas.add(v.getFecha());
        }

        return (int) Math.round(totalUnidades / diasConVentas.size());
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
        List<Stock> stocks = stockDao.listarStockMaquina(maquinaId);
                
        for (Stock s : stocks) {
	        	if (s.getCapacidadMaxima() > 0) {
	            if (necesitaReposicion(s)) {
	                resultado.add(s);
	            }
	        	}
        }
        return resultado;
    }
    
    /**
     * Repone los productos que necesitan reposición en una máquina dada por su ID. Si la máquina no existe, lanza NoSuchElementException.
     * @param maquinaId
     */
    public void reponerMaquina(int maquinaId) {
        List<Stock> stockActual = stockDao.listarStockMaquina(maquinaId);
        List<Stock> aReponer = detectarReposicion(maquinaId);

        if (stockActual.isEmpty()) return;
        
        for (Stock s : aReponer) {
        		if (s.getCantidad() < s.getCapacidadMaxima()) {
        			if (stockDao.listarStockMaquina(maquinaId).contains(s)) {
		                s.reponer();
		                stockDao.actualizarStock(s);
        			}
        		}
        }
    }
    
  //---Historial---

    public List<Historial> consultarHistorial() {
        return historialDao.consultarHistorial();
    }

    public List<Historial> consultarHistorialMaquina(int maquinaId) {
        return historialDao.consultarHistorialMaquina(maquinaId);
    }
   
}