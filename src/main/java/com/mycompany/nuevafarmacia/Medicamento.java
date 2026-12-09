package com.mycompany.nuevafarmacia;

public class Medicamento extends Producto {

    private boolean receta;

    public Medicamento(String nombre, String dosis, String fecha, boolean receta) {
        super(nombre, dosis, fecha);
        this.receta = receta;
    }

    public boolean isReceta() {
        return receta;

    }

@Override   
public String toString() {
    String textoReceta;
    if (receta) {
        textoReceta = "Con receta";
    } else {
        textoReceta = "Sin receta";
    }
    return super.toString() + " - " + textoReceta;
}

}
