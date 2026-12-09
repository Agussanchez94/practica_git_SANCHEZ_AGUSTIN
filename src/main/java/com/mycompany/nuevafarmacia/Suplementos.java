package com.mycompany.nuevafarmacia;

public class Suplementos extends Producto{

    private EObjetivo objetivo;
            
            
    public Suplementos(String nombre, String dosis, String fecha,EObjetivo objetivo) {
        super(nombre, dosis, fecha);
        this.objetivo=objetivo;
    }

    public EObjetivo getObjetivo() {
        return objetivo;
    }
    
    
    @Override
    public String toString() {
        return super.toString() + " " + objetivo;
    }
    
}
