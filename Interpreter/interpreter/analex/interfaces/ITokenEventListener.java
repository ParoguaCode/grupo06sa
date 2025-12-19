
package interpreter.analex.interfaces;

import interpreter.events.TokenEvent;

//AJUSTAR DE ACUERDO A NUESTRO CU
public interface ITokenEventListener {
    
    void usuario(TokenEvent event); 
    void error(TokenEvent event);
    //agregar mas casos de uso
// Guadalupe
    void marca(TokenEvent event);
    void cliente(TokenEvent event);
    void modelo(TokenEvent event);
    void motor(TokenEvent event);
    void parte(TokenEvent event);
    //---------------------------
//Alex
    void incidencia(TokenEvent event);
    void ordentrabajo(TokenEvent event);
    void ordentrabajoservicio(TokenEvent event);

    void reporte(TokenEvent event);
    void pago(TokenEvent event);
    void planpago(TokenEvent event);
    void factura(TokenEvent event);
    void help(TokenEvent event);

    void servicio(TokenEvent event);

    void pedido(TokenEvent tokenEvent);


}
