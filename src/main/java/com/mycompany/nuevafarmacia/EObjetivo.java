package com.mycompany.nuevafarmacia;

public enum EObjetivo {
    VITAMINAS("Vitaminas"),DEPORTIVO("Deportivo"),PROTEINAS("Proteinas"),ACIDOS_GRASOS("Acidos grasos");
    
      private String objetivo;                 

    private EObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }
    

    @Override
    public String toString() {
        return objetivo;                      
    }
}
