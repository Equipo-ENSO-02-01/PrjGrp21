package modelo;

/**
 * Stock representa la relación entre una Maquina y un Producto.
 *
 * No pertenece solo a la Maquina (porque el mismo producto puede estar
 * en varias máquinas con cantidades distintas), ni solo al Producto.
 * Es la combinación: "cuántas unidades de ESTE producto hay en ESTA máquina".
 *
 */
public class Stock {

    private Maquina maquina;
    private Producto producto;
    private int cantidad;         // unidades actuales en la máquina
    private int capacidadMaxima;  // cuántas caben como máximo

    public Stock(Maquina maquina, Producto producto,
                 int cantidad, int capacidadMaxima) {
        if (cantidad < 0)
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        if (capacidadMaxima <= 0)
            throw new IllegalArgumentException("La capacidad máxima debe ser positiva");
         if (cantidad > capacidadMaxima)
            throw new IllegalArgumentException("La cantidad no puede superar la capacidad máxima");

        this.maquina = maquina;
        this.producto = producto;
        this.cantidad = cantidad;
        this.capacidadMaxima = capacidadMaxima;
    }

    public Maquina getMaquina() { return maquina; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public int getCapacidadMaxima() { return capacidadMaxima; }
    
    /**
     * Repone el stock hasta la capacidad máxima.
     */
    public void reponer() {
        this.cantidad = capacidadMaxima;
    }

    /**
     * Registra una venta. Reduce la cantidad en el número de unidades indicado.
     * Lanza excepción si no hay stock.
     */
    public void vender(int unidades) {
        if (unidades < 0)
            throw new IllegalArgumentException("Las unidades deben ser mayores que 0");
        
        if (unidades == 0)
        		throw new IllegalArgumentException("Las unidades no pueden ser 0");

        if (cantidad > 999999999) {
        		throw new IllegalArgumentException("No puedes comprar más de 999999999");
        }
        
        if (cantidad < unidades)
            throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre());
        this.cantidad -= unidades;
    }
}
