package com.mycompany.nuevafarmacia;
    
import java.io.Serializable;

public class Producto implements Serializable{
    private static final long SerialVersionUID = 1L;

    
    private String nombre;
    private String dosis;
    private String fecha;

    public Producto(String nombre, String dosis, String fecha) {
        this.nombre = nombre;
        this.dosis = dosis;
        this.fecha = fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDosis() {
        return dosis;
    }

    public String getFecha() {
        return fecha;
    }
    
    
    @Override
    public String toString() {
        return nombre + ", " + dosis + ", " + fecha;
    }
    
}
