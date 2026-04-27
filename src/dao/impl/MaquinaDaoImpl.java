package dao.impl;

import dao.MaquinaDao;
import modelo.Maquina;

import java.util.ArrayList;
import java.util.List;

public class MaquinaDaoImpl implements MaquinaDao {
    private final List<Maquina> lista = new ArrayList<>();

    @Override
    public void registrarMaquina(Maquina maquina) {
        lista.add(maquina);
    }
    
    @Override
    public List<Maquina> listarMaquinas() {
        return lista;
    }
}