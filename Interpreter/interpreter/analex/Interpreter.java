package interpreter.analex;

import interpreter.analex.interfaces.ITokenEventListener;
import interpreter.analex.models.TokenCommand;
import interpreter.analex.utils.Token;
import interpreter.events.TokenEvent;
import java.io.UnsupportedEncodingException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author ronal
 */
public class Interpreter implements Runnable{
    private ITokenEventListener listener;
    private Analex analex;
    
    private String command;
    private String sender;
    
    public Interpreter(String command, String sender) {
        this.command = command;
        this.sender = sender;        
    }

    public ITokenEventListener getListener() {
        return listener;
    }

    public void setListener(ITokenEventListener listener) {
        this.listener = listener;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }
    
    private void filterEvent(TokenCommand token_command) throws SQLException, ParseException {
        TokenEvent token_event = new TokenEvent(this, sender);        
        token_event.setAction(token_command.getAction());
        
        int count_params = token_command.countParams();
        for(int i = 0; i < count_params; i++){
            int pos = token_command.getParams(i);
            token_event.addParams(analex.getParam(pos));
        }
        
        //ajustar de acuerdo a su casos de uso
        switch(token_command.getName()){
            case Token.USUARIO:
                listener.usuario(token_event);
                break;
            case Token.PRODUCTO:
                listener.producto(token_event);
                break;
            case Token.OFERTA:
                listener.oferta(token_event);
                break;
            case Token.EMPRESA:
                listener.empresa(token_event);
                break;
            case Token.VENTA:
                listener.venta(token_event);
                break;

            case Token.SERVICIO:
                listener.servicio(token_event);
                break;
            case Token.INVENTARIO:
                listener.inventario(token_event);
                break;

            case Token.DEUDOR:
                listener.deudor(token_event);
                break;
            case Token.PEDIDO:
                listener.pedido(token_event);
                break;

            case Token.PAGO:
                listener.pago(token_event);
                break;
            case Token.PLANPAGO:
                listener.planpago(token_event);
                break;
            case Token.FACTURA:
                listener.factura(token_event);
                break;
            case Token.HELP:
                listener.help(token_event);
                break;
                // Guadalupe
            case Token.MARCA:
                listener.marca(token_event);
                break;
            case Token.MODELO:
                listener.modelo(token_event);
                break;
            case Token.MOTOR:
                listener.motor(token_event);
                break;
            case Token.PARTE:
                listener.parte(token_event);
                break;
            case Token.INCIDENCIA:
                listener.incidencia(token_event);
                break;
            case Token.ORDENTRABAJO:
                listener.ordentrabajo(token_event);
                break;
            case Token.REPORTE:
                listener.reporte(token_event);
                break;
//---------------------------
        }
        
    }
    
    private void tokenError(Token token, String error){
        TokenEvent token_event = new TokenEvent(this, sender);
        token_event.setAction(token.getAttribute());
        token_event.addParams(command);
        token_event.addParams(error);
        listener.error(token_event);
    }
    
    @Override
    public void run() {
        try {
            System.out.println("[Interpreter] Comando recibido: '" + command + "'");
            analex = new Analex(command);
        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(Interpreter.class.getName()).log(Level.SEVERE, null, ex);
        }
        TokenCommand token_command = new TokenCommand();
        Token token;
        
        //while(analex.Preanalisis() != null) {
            //token = analex.Preanalisis();
            //if (token.getName() == Token.END && token.getName() == Token.ERROR) {
                //break;
            //}
        //}
        
        while((token = analex.Preanalisis()).getName() != Token.END && token.getName() != Token.ERROR){
            switch (token.getName()) {
                case Token.CU:
                    token_command.setName(token.getAttribute());// id del CU
                    System.out.println("[Interpreter] Token CU: " + token.getAttribute());
                    break;
                case Token.ACTION:
                    token_command.setAction(token.getAttribute());// id de la accion
                    System.out.println("[Interpreter] Token ACTION: " + token.getAttribute());
                    break;
                case Token.PARAMS:
                    token_command.addParams(token.getAttribute());// la posicion del parametro en el tsp
                    System.out.println("[Interpreter] Token PARAMS: " + token.getAttribute());
                    break;
                default:
                    break;
            }
            analex.next();
        }
        
        if(token.getName() == Token.END){
            System.out.println("[Interpreter] Análisis exitoso del comando: " + command);
            try {
                filterEvent(token_command);// se analizo el comando con exito
            } catch (SQLException | ParseException e) {
                throw new RuntimeException(e);
            }
        } else if(token.getName() == Token.ERROR){
            System.out.println("[Interpreter] ERROR detectado: " + analex.lexeme());
            tokenError(token, analex.lexeme()); // se produjo un error en el analisis
        }
        
    }
}
