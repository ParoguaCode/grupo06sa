/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package communication;
import interfaces.IEmailEventListener;
import io.github.cdimascio.dotenv.Dotenv;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.security.sasl.AuthenticationException;
import utils.Command;
import utils.Email;
import utils.Extractor;
import javax.net.ssl.SSLSocketFactory;
public class MailVerificationThread implements Runnable {
    Dotenv dotenv = Dotenv.configure().load();
    private final  int PORT_POP = Integer.parseInt(dotenv.get("POP_PORT"));
    private final String HOST = dotenv.get("POP_HOST");
    private final String USER = dotenv.get("POP_USER");
    private final String PASSWORD = dotenv.get("POP_PASSWORD");
    private Socket socket;
    private BufferedReader input;
    private DataOutputStream output;
    
    private IEmailEventListener emailEventListener;
    public IEmailEventListener getEmailEventListener() {
        return emailEventListener;
    }
    public void setEmailEventListener(IEmailEventListener emailEventListener) {
        this.emailEventListener = emailEventListener;
    }
    
    public MailVerificationThread() {
        socket = null;
        input = null;
        output = null;
    }
    @Override
    public void run() {
        int baseSleepMillis = 10000; // 60s between polls
        int errorBackoff = 0;
        while(true) {
            List<Email> emails = null;
            try {
                // create socket (supports POP3S if port == 995)
                socket = createSocket(HOST, PORT_POP);
                socket.setSoTimeout(15000); // read timeout 15s
                input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                output = new DataOutputStream(socket.getOutputStream());
                System.out.println("**************** Conexion establecida *************");
                
                authUser(USER, PASSWORD);
                
                int count = getEmailCount();
                if(count > 0 ) {
                    emails = getEmails(count);
                    System.out.println(emails);
                    deleteEmails(count);
                }
                output.writeBytes(Command.quit());
                String quitResp = input.readLine();
                System.out.println("POP3 QUIT: " + quitResp);
                System.out.println("************** Conexion cerrada ************");
                
                if(count > 0) {
                   emailEventListener.onReceiveEmailEvent(emails);
                }
                
                errorBackoff = 0;
                Thread.sleep(baseSleepMillis);
                
            } catch (SocketTimeoutException ex) {
                Logger.getLogger(MailVerificationThread.class.getName()).log(Level.WARNING, "Timeout leyendo del servidor POP3", ex);
                errorBackoff = (errorBackoff == 0) ? baseSleepMillis : Math.min(errorBackoff * 2, 5 * baseSleepMillis);
                try { Thread.sleep(errorBackoff); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            } catch (IOException ex) {
                Logger.getLogger(MailVerificationThread.class.getName()).log(Level.SEVERE, null, ex);
                errorBackoff = (errorBackoff == 0) ? baseSleepMillis : Math.min(errorBackoff * 2, 5 * baseSleepMillis);
                try { Thread.sleep(errorBackoff); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } finally {
                closeQuietly();
            }
        }
    }
    
    private void authUser(String email, String password) throws IOException {
        if(socket != null && input != null && output != null) {
            input.readLine(); 
            output.writeBytes(Command.user(email));
            String respUser = input.readLine();
            output.writeBytes(Command.pass(password));
            String message = input.readLine();
            System.out.println(message);
            if(message.contains("-ERR")) {
                throw new AuthenticationException();
            }
        }
    }
    
    private void deleteEmails(int emails) throws IOException {
        for(int i = 1; i <= emails; i++) {
            output.writeBytes(Command.dele(i));
            String resp = input.readLine(); // consume server response for each DELE
            if (resp == null) {
                throw new IOException("Servidor POP3 no respondió al eliminar mensaje " + i);
            }
            if (resp.startsWith("-ERR")) {
                System.err.println("Error al borrar correo " + i + ": " + resp);
            }
        }
    }
    
    // helper to create plain or SSL socket depending on port
    private Socket createSocket(String host, int port) throws IOException {
        if (port == 995) {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            return factory.createSocket(host, port);
        } else {
            return new Socket(host, port);
        }
    }
    
    // safe close helper
    private void closeQuietly() {
        try { if (input != null) input.close(); } catch (IOException ignore) {}
        try { if (output != null) output.close(); } catch (IOException ignore) {}
        try { if (socket != null) socket.close(); } catch (IOException ignore) {}
        input = null; output = null; socket = null;
    }
    
    private int getEmailCount() throws IOException {
        output.writeBytes(Command.stat());
        String line = input.readLine();
        String[] data = line.split(" ");        
        return Integer.parseInt(data[1]);
    }
    
    private List<Email> getEmails(int count) throws IOException {
        List<Email> emails = new ArrayList<>();
        for(int i = 1; i <= count; i++) {
            output.writeBytes(Command.retr(i));
            String text = readMultiline();
            emails.add(Extractor.getEmail(text));
        }
        return emails;
    }
    
    private String readMultiline() throws IOException {
        StringBuilder lines = new StringBuilder();
        while(true) {
            String line = input.readLine();
            if(line == null) {
                throw new IOException("Server no responde (ocurrio un error al abrir el correo)");
            }
            if(line.equals(".")) {
                break;
            }
            lines.append("\n").append(line);
        }
        return lines.toString();
    }
}
