package modelo;

public class Maquina {

    private int id;
    private String descripcion;
    private double latitud;
    private double longitud;

    public Maquina(int id, String descripcion, double latitud, double longitud) {
        this.id = id;
        this.descripcion = descripcion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public int getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
}
