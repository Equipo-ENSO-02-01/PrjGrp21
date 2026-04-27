package dao.impl;

import dao.StockDao;
import modelo.Stock;

import java.util.ArrayList;
import java.util.List;

public class StockDaoImpl implements StockDao {
    private final List<Stock> lista = new ArrayList<>();

    /**
     * Lista el stock de todos los productos de una máquina dada por su ID. Si no hay, devuelve lista vacía.
     * @param maquinaId
     * @return lista de stock de la máquina
     */
    @Override
    public List<Stock> listarStockMaquina(int maquinaId) {
        List<Stock> resultado = new ArrayList<>();
        for (Stock s : lista) {
            if (s.getMaquina().getId() == maquinaId) {
                resultado.add(s);
            }
        }
        return resultado;
    }
}