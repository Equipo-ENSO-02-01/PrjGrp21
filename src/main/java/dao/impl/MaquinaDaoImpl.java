package dao.impl;

import dao.MaquinaDao;
import modelo.Maquina;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaquinaDaoImpl implements MaquinaDao {
    private final List<Maquina> lista = new ArrayList<>();

    @Override
    public Optional<Maquina> encontrarMaquinaPorID(int id) {
        for (Maquina m : lista) {
            if (m.getId() == id) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }

    @Override
    public void registrarMaquina(Maquina maquina) {
        lista.add(maquina);
    }
    
    @Override
    public List<Maquina> listarMaquinas() {
        return lista;
    }
    
    @Override
    public void eliminarMaquina(int id) {
        lista.removeIf(m -> m.getId() == id);
    }
}