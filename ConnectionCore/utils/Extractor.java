/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package utils;

import java.io.UnsupportedEncodingException;
import javax.mail.internet.MimeUtility;

public class Extractor {
    private static String GMAIL = "d=gmail";
    private static String HOTMAIL = "d=hotmail";
    private static String YAHOO = "d=yahoo";
    private static final String FICCT = "d=ficct";
    private static final String ICLOUD = "d=icloud";
    private static final String OUTLOOK = "d=outlook";
    private static final String TECNOWEB = "tecnoweb.org.bo";
    private static final String EDU = "uagrm.edu.bo";
    private static final String THUNDERBIRD = "Thunderbird";

    public static Email getEmail(String plain_text){
        return new Email(getFrom(plain_text),getDecodedSubject(plain_text));
    }

    private static String getFrom(String plain_text){
        String search = "Return-Path: <";
        int index_begin = plain_text.indexOf(search) + search.length();
        int index_end = plain_text.indexOf(">");
        return plain_text.substring(index_begin, index_end);
    }


    private static String getTo(String plain_text){
        String to = "";
        if(plain_text.contains(GMAIL)){
            to = getToFromGmail(plain_text);
        } else if(plain_text.contains(HOTMAIL)){
            to = getToFromHotmail(plain_text);
        } else if(plain_text.contains(YAHOO)){
            to = getToFromYahoo(plain_text);
        } else if(plain_text.contains(FICCT)){
            to = getToFromFicct(plain_text);
        } else if(plain_text.contains(ICLOUD)){
            to = getToFromFicct(plain_text);
        } else if(plain_text.contains(OUTLOOK)){
            to = getToFromFicct(plain_text);
        } else if(plain_text.contains(TECNOWEB)){
            to = getToFromFicct(plain_text);
        } else if(plain_text.contains(EDU)){
            to = getToFromEDU(plain_text);
        }
        return to;
    }

    private static String getSubject(String plain_text){
        String search = "Subject: ";
        int i = plain_text.indexOf(search) + search.length();
        String end_string = "";
        if(plain_text.contains(GMAIL)){
            end_string = "To:";
        } else if(plain_text.contains(HOTMAIL)){
            end_string = "Thread-Topic";
        } else if(plain_text.contains(YAHOO)){
            end_string = "MIME-Version:";
        } else if (plain_text.contains(FICCT)) {
            end_string = "Date:";
        }
        int e = plain_text.indexOf(end_string, i);
        //System.out.print(plain_text.substring(i, e));
        return plain_text.substring(i, e);
    }

    private static String getToFromGmail(String plain_text){
        return getToCommon(plain_text);
    }

    private static String getToFromEDU(String plain_text){
        return getToCommon(plain_text);
    }

    private static String getToFromFicct(String plain_text){
        return getToCommon(plain_text);
    }

    private static String getToFromHotmail(String plain_text){
        String aux = getToCommon(plain_text);
        return aux.substring(1, aux.length() - 1);
    }

    private static String getToFromYahoo(String plain_text){
        int index = plain_text.indexOf("To: ");
        int i = plain_text.indexOf("<", index);
        int e = plain_text.indexOf(">", i);
        return plain_text.substring(i + 1, e);
    }

    private static String getToCommon(String plain_text){
        String aux = "To: ";
        int index_begin = plain_text.indexOf(aux) + aux.length();
        int index_end = plain_text.indexOf("\n", index_begin);
        return plain_text.substring(index_begin, index_end);
    }

    private static String getDecodedSubject(String plain_text) {
        String search = "Subject: ";
        int i = plain_text.indexOf(search);
        
        System.out.println("[DEBUG] Buscando '" + search + "' en el texto");
        System.out.println("[DEBUG] Índice encontrado: " + i);
        
        // Si no existe Subject, retornar help por defecto
        if (i == -1) {
            System.out.println("Subject no encontrado, retornando help");
            return "help";
        }
        
        i += search.length();
        System.out.println("[DEBUG] Posición inicio subject (después de 'Subject: '): " + i);
        
        // Estrategia robusta: buscar el próximo salto de línea
        // El Subject termina en el primer "\n"
        int e = plain_text.indexOf("\n", i);
        System.out.println("[DEBUG] Posición del primer \\n después del subject: " + e);
        
        if (e == -1) {
            // Si no hay salto de línea, tomar hasta el final
            e = plain_text.length();
            System.out.println("[DEBUG] No hay \\n, usando length: " + e);
        }

        System.out.println("[DEBUG] i=" + i + ", e=" + e);
        
        // Verificar si el índice es válido
        if (i >= e) {
            System.out.println("El índice para el final del subject no es válido (i=" + i + ", e=" + e + ")");
            System.out.println("[DEBUG] Substring que causó error: '" + plain_text.substring(Math.max(0, i-20), Math.min(plain_text.length(), e+20)) + "'");
            return "help";
        }

        // Obtener el asunto sin decodificar
        String subject = plain_text.substring(i, e).trim();
        System.out.println("[DEBUG] Subject extraído (sin trim): '" + plain_text.substring(i, e) + "'");
        System.out.println("[DEBUG] Subject extraído (con trim): '" + subject + "'");
        
        // Si el subject está vacío o contiene solo caracteres de control, retornar help
        if (subject.isEmpty()) {
            System.out.println("Subject vacío después de parsear, retornando help");
            return "help";
        }

        // Decodificar el asunto utilizando javax.mail.internet.MimeUtility
        try {
            String decoded = MimeUtility.decodeText(subject);
            System.out.println("Subject decodificado: " + decoded);
            return decoded;
        } catch (UnsupportedEncodingException ex) {
            System.out.println("Error decodificando subject, retornando sin decodificar: " + subject);
            return subject;
        }
    }
}