package sistemacentral;

import business.*;
import communication.MailVerificationThread;
import communication.SendEmailThread;
import data.*;
import interfaces.IEmailEventListener;
import interpreter.analex.interfaces.ITokenEventListener;
import interpreter.analex.utils.Token;
import interpreter.analex.Interpreter;
import interpreter.events.TokenEvent;
import utils.Email;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import utils.HtmlBuilder;
import validations.*;

import java.util.logging.Level;
import java.util.logging.Logger;

import static utils.HtmlBuilder.generatePaymentReport;

public class MailApplication implements IEmailEventListener, ITokenEventListener {

    private static final int CONSTRAINTS_ERROR = -2;
    private static final int NUMBER_FORMAT_ERROR = -3;
    private static final int INDEX_OUT_OF_BOUND_ERROR = -4;
    private static final int PARSE_ERROR = -5;
    private static final int AUTHORIZATION_ERROR = -6;
    private static final int VALIDATION_ERROR = -7;

    private final MailVerificationThread mailVerificationThread;
    private final BUsuario busuario;




    private final BPedido bpedido;

    private final BPago bpago;
    private final BPlanPago bplanpago;
    private final BFactura bfactura;
    private final BHelp bhelp;

    private final BMarca bmarca;
    private final BCliente bcliente;
    private final BModelo bmodelo;
    private final BMotor bmotor;
    private final BParte bparte;
    private final ParteValidator parteValidator;
    private final PlanPagoValidator planPagoValidator;
    private final FacturaValidator facturaValidator;

    private final BOrdenTrabajo bordentrabajo;
    private final BServicio bservicio;
    private final BOrdenTrabajoServicio bordenTrabajoServicio;
    private final BIncidencia bincidencia;
    private final BReporte breporte;

    private final OrdenTrabajoValidator ordentrabajoValidator;
    private final ServicioValidator servicioValidator;
    private final OrdenTrabajoServicioValidator ordenTrabajoServicioValidator;
    private final IncidenciaValidator incidenciaValidator;
    private final ReporteValidator reporteValidator;

    String[] headers2 = { "NRO", "ACCION", "COMANDO" };
    String explication = "Para Realizar una peticion debes seguir la siguiente estructura: CASO_USO ACCION [PARAMETRO1; PARAMETRO2] \n"
            + "Entre los corchetes van los parametros, cada parametro tiene que estar separado por punto y coma ademas de un espacio: [; ] ";

    public MailApplication() {
        mailVerificationThread = new MailVerificationThread();
        mailVerificationThread.setEmailEventListener(MailApplication.this);
        // MODELOS NEGOCIO
        busuario = new BUsuario();




        bpedido = new BPedido();

        bpago = new BPago();
        bplanpago = new BPlanPago();
        bfactura = new BFactura();
        bhelp = new BHelp();

        bmarca = new BMarca();
        bcliente = new BCliente();
        bmodelo = new BModelo();
        bmotor =  new BMotor();
        bparte = new BParte();
        parteValidator = new ParteValidator();
        planPagoValidator = new PlanPagoValidator();
        facturaValidator = new FacturaValidator();

        bordentrabajo = new BOrdenTrabajo();
        bservicio = new BServicio();
        bordenTrabajoServicio = new BOrdenTrabajoServicio();
        bincidencia = new BIncidencia();
        breporte = new BReporte();

        ordentrabajoValidator = new OrdenTrabajoValidator();
        servicioValidator = new ServicioValidator();
        ordenTrabajoServicioValidator = new OrdenTrabajoServicioValidator();
        incidenciaValidator = new IncidenciaValidator();
        reporteValidator = new ReporteValidator();

    }

    @Override
    public void reporte(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    reporteValidator.validarParametrosAgregar(event.getParams());
                    breporte.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Reporte registrado correctamente");
                }
                case Token.MODIFY -> {
                    java.util.List<String> paramsValidation = new java.util.ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    reporteValidator.validarParametrosModificar(paramsValidation);
                    breporte.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Reporte modificado correctamente");
                }
                case Token.DELETE -> {
                    breporte.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Reporte eliminado correctamente");
                }
                case Token.VER -> {
                    breporte.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Reporte", DReporte.HEADERS,
                            breporte.ver(event.getParams()));
                }
                case Token.GET -> {
                    breporte.listar();
                    tableNotifySuccess(event.getSender(), "Lista de reportes", DReporte.HEADERS,
                            breporte.listar());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso REPORTE",
                        explication, headers2, (java.util.ArrayList<String[]>) breporte.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }
    }

    @Override
    public void factura(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    facturaValidator.validarParametrosAgregar(event.getParams());
                    bfactura.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Factura registrada correctamente");
                }
                case Token.MODIFY -> {
                    java.util.List<String> paramsValidation = new java.util.ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    facturaValidator.validarParametrosModificar(paramsValidation);
                    bfactura.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Factura modificada correctamente");
                }
                case Token.DELETE -> {
                    bfactura.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Factura eliminada correctamente");
                }
                case Token.VER -> {
                    bfactura.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Factura", DFactura.HEADERS,
                            bfactura.ver(event.getParams()));
                }
                case Token.GET -> {
                    bfactura.listar();
                    tableNotifySuccess(event.getSender(), "Lista de facturas", DFactura.HEADERS,
                            bfactura.listar());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso FACTURA",
                        explication, headers2, (java.util.ArrayList<String[]>) bfactura.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }
    }

    public void start() {
        Thread thread = new Thread(mailVerificationThread);
        thread.setName("Mail Verfication Thread");
        thread.start();
    }

    @Override
    public void onReceiveEmailEvent(List<Email> emails) {
        for (Email email : emails) {
            Interpreter interpreter = new Interpreter(email.getSubject(), email.getFrom());
            interpreter.setListener(MailApplication.this);
            Thread thread = new Thread(interpreter);
            thread.setName("Interpreter Thread");
            thread.start();
        }
    }

    @Override
    public void usuario(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    System.out.println("[MailApplication.usuario] Cantidad de parámetros recibidos: " + event.getParams().size());
                    for (int i = 0; i < event.getParams().size(); i++) {
                        System.out.println("[MailApplication.usuario] Param[" + i + "]: '" + event.getParams().get(i) + "'");
                    }
                    UsuarioValidator.validarParametrosUsuarioCrear(event.getParams());
                    busuario.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Usuario registrado correctamente");
                }
                case Token.GET -> {
                    busuario.listar();
                    tableNotifySuccess(event.getSender(), "Lista de usuarios", DUsuario.HEADERS,
                            busuario.listar());
                }
                case Token.DELETE -> {
                    busuario.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Usuario eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    UsuarioValidator.validarParametrosUsuarioModificar(paramsValidation);
                    busuario.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Usuario modificado correctamente");
                }
                case Token.VER -> {
                    busuario.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Usuario", DUsuario.HEADERS,
                            busuario.ver(event.getParams()));
                }
                case Token.GRAFICA -> {
                    busuario.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Usuarios - Ingresos por cada usuario",
                            busuario.listarGrafica());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso USUARIO",
                        explication, headers2, (ArrayList<String[]>) busuario.ayuda());
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (ParseException ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }

    // Nueva función para convertir el mensaje de excepción a List<String>
    private List<String> exceptionToListString(Throwable throwable) {
    if (throwable == null) {
        return Collections.emptyList();
    }

    String mensajeDetalle = throwable.getMessage();
    return Collections.singletonList(mensajeDetalle != null ? mensajeDetalle : "No hay mensaje de detalle disponible.");
    }


    @Override
    public void error(TokenEvent event) {
        handleError(event.getAction(), event.getSender(), event.getParams());
    }

    private void handleError(int type, String email, List<String> args) {
        Email emailObject = null;

        switch (type) {
            case Token.ERROR_CHARACTER -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Caracter desconocido",
                            "No se pudo ejecutar el comando [" + args.get(0) + "] debido a: ",
                            "El caracter \"" + args.get(1) + "\" es desconocido."
                    }));
            case Token.ERROR_COMMAND -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Comando desconocido",
                            "No se pudo ejecutar el comando [" + args.get(0) + "] debido a: ",
                            "No se reconoce la palabra \"" + args.get(1) + "\" como un comando válido",
                            "Ejecute el comando 'help'"
                    }));
            case CONSTRAINTS_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Problemas con la base de datos",
                            "La información que deseas ingresar es incorrecta",
                            "Ejecute el comando 'help'"
                    }));
            case NUMBER_FORMAT_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Error en el tipo de parámetro",
                            "El tipo de uno de los parámetros es incorrecto",
                            "Ejecute el comando 'help'"
                    }));
            case INDEX_OUT_OF_BOUND_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Cantidad de parámetros incorrecta",
                            "La cantidad de parámetros para realizar la acción es incorrecta",
                            "Ejecute el comando 'help'"
                    }));
            case PARSE_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Error al procesar la fecha",
                            "La fecha introducida posee un formato incorrecto",
                            "Ejecute el comando 'help'"
                    }));
            case AUTHORIZATION_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Acceso denegado",
                            "Usted no posee los permisos necesarios para realizar la acción solicitada"
                    }));
            case VALIDATION_ERROR -> emailObject = new Email(email, Email.SUBJECT,
                    HtmlBuilder.generateText(new String[] {
                            "Error de validación",
                            args.getFirst()
                    }));
        }
        sendEmail(emailObject);
    }

    private void simpleNotifySuccess(String email, String message) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateText(new String[] {
                        "Petición realizada correctamente",
                        message
                }));
        sendEmail(emailObject);
    }

    private void simpleNotifySuccessPago(String email, List<String> params) {
        String ventaId = params.get(0);  // Suponiendo que el primer elemento es el ID de la venta
        String monto = params.get(1);  // Suponiendo que el tercer elemento es el monto
        String fechaPago = params.get(2);  // Suponiendo que el segundo elemento es la fecha de pago
        String metodoPago = params.get(3);  // Suponiendo que el cuarto elemento es el método de pago

        String htmlPago = generatePaymentReport(ventaId, fechaPago, monto, metodoPago);

        Email emailObject = new Email(email, Email.SUBJECT, htmlPago);
        sendEmail(emailObject);
    }

    /*
    private void simpleNotify(String email, String title, String topic, String message) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateText(new String[] {
                        title, topic, message
                }));
        sendEmail(emailObject);
    }
    */

    private void tableNotifySuccess(String email, String title, String[] headers, ArrayList<String[]> data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateTable(title, headers, data));
        sendEmail(emailObject);
    }

    private void tableNotifySuccessHelp(String email, String title, String explication, String[] headers,
            ArrayList<String[]> data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateTableHelp(title, explication, headers, data));
        sendEmail(emailObject);
    }

    private void tableGraficaSuccess(String email, String title, ArrayList<String[]> data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateGrafica(title, data));
        sendEmail(emailObject);
    }

    private void tableGraficaBarSuccess(String email, String title, ArrayList<String[]> data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateBarChart(title, data));
        sendEmail(emailObject);
    }

    private void tableGraficaLineSuccess(String email, String title, ArrayList<String[]> data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateLineChart(title, data));
        sendEmail(emailObject);
    }

    /* 
    private void simpleTableNotifySuccess(String email, String title, String[] headers, String[] data) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateTableForSimpleData(title, headers, data));
        sendEmail(emailObject);
    }
    */

    private void sendEmail(Email email) {
        SendEmailThread sendEmail = new SendEmailThread(email);
        Thread thread = new Thread(sendEmail);
        thread.setName("Send email Thread");
        thread.start();
    }

    /* 
    private void generateCharBar(String email, String message) {
        Email emailObject = new Email(email, Email.SUBJECT,
                HtmlBuilder.generateCharBar(new String[] {
                        "Petición realizada correctamente",
                        message
                }));
        sendEmail(emailObject);
    }
    */

    /*
    private void generatePieChart(String email) {
        Email emailObject = new Email(email, Email.SUBJECT, "Gráfica");
        // emailObject.setImageFilePath(HtmlBuilder.generateChartPieImage());
        sendEmail(emailObject);
    }
    */

    PagoValidator pagoValidator = new PagoValidator(); // Crear instancia de PagoValidator
    @Override
    public void pago(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    pagoValidator.validarParametrosPagoAgregar(event.getParams());
                    bpago.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Pago registrado correctamente");
                }
                case Token.GET -> {
                    bpago.listar();
                    tableNotifySuccess(event.getSender(), "Lista de pagos", DPago.HEADERS,
                            bpago.listar());
                }
                case Token.DELETE -> {
                    bpago.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Pago eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id del pago
                    pagoValidator.validarParametrosPagoModificar(paramsValidation);
                    bpago.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Pago modificado correctamente");
                }
                case Token.VER -> {
                    bpago.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Pago", DPago.HEADERS,
                            bpago.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso PAGO",
                        explication, headers2, (ArrayList<String[]>) bpago.ayuda());
                case Token.GRAFICA -> {
                    bpago.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Pagos por método",
                            bpago.listarGrafica());
                }
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (ParseException ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }

    @Override
    public void help(TokenEvent event) {
        try {
            bhelp.listar();
                    tableNotifySuccess(event.getSender(), "Lista de Comandos", DHelp.HEADERS,
                            bhelp.listar());
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }
    }

    @Override
    public void planpago(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    planPagoValidator.validarParametrosAgregar(event.getParams());
                    bplanpago.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Plan de pago registrado correctamente");
                }
                case Token.MODIFY -> {
                    java.util.List<String> paramsValidation = new java.util.ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    planPagoValidator.validarParametrosModificar(paramsValidation);
                    bplanpago.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Plan de pago modificado correctamente");
                }
                case Token.DELETE -> {
                    bplanpago.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Plan de pago eliminado correctamente");
                }
                case Token.VER -> {
                    java.util.ArrayList<String[]> plan = bplanpago.ver(event.getParams());
                    java.util.ArrayList<String[]> pagosPlan = bplanpago.listarPagosPorPlan(event.getParams());
                    String html = HtmlBuilder.generateTwoTables("Plan de pago", DPlanPago.HEADERS, plan, "Pagos del plan", DPago.HEADERS, pagosPlan);
                    Email emailObject = new Email(event.getSender(), Email.SUBJECT, html);
                    sendEmail(emailObject);
                }
                case Token.GET -> {
                    bplanpago.listar();
                    tableNotifySuccess(event.getSender(), "Lista de planes de pago", DPlanPago.HEADERS,
                            bplanpago.listar());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso PLANPAGO",
                        explication, headers2, (java.util.ArrayList<String[]>) bplanpago.ayuda());
                case Token.GRAFICA -> {
                    bplanpago.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Planes de Pago por estado",
                            bplanpago.listarGrafica());
                }
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }
    }



    @Override
    public void incidencia(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    IncidenciaValidator.validarAgregar(event.getParams());
                    bincidencia.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Incidencia registrada correctamente.");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    IncidenciaValidator.validarModificar(paramsValidation);
                    bincidencia.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Incidencia modificada correctamente.");
                }
                case Token.DELETE -> {
                    bincidencia.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Incidencia eliminada correctamente.");
                }
                case Token.GET -> {
                    bincidencia.listar();
                    tableNotifySuccess(event.getSender(), "Lista de incidencias", DIncidencia.HEADERS,
                            bincidencia.listar());
                }
                case Token.VER -> {
                    bincidencia.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Incidencia", DIncidencia.HEADERS,
                            bincidencia.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(),
                        "Comandos para INCIDENCIAS DE TALLER", explication, headers2,
                        (ArrayList<String[]>) bincidencia.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }

    @Override
    public void ordentrabajo(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    OrdenTrabajoValidator.validarParametrosOrden(event.getParams());
                    bordentrabajo.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Orden de trabajo registrada correctamente como pendiente");
                }
                case Token.MODIFY -> {
                    OrdenTrabajoValidator.validarParametrosOrden(event.getParams());
                    bordentrabajo.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Orden de trabajo modificada correctamente.");
                }
                case Token.DELETE -> {
                    bordentrabajo.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Orden de trabajo eliminada correctamente");
                }
                case Token.GET -> {
                    bordentrabajo.listar();
                    tableNotifySuccess(event.getSender(), "Lista de órdenes de trabajo", DOrdenTrabajo.HEADERS,
                            bordentrabajo.listar());
                }
                case Token.VER -> {
                    ArrayList<String[]> orden = bordentrabajo.ver(event.getParams());
                    ArrayList<String[]> servicios = bordenTrabajoServicio.listarPorOrden(event.getParams());
                    String html = HtmlBuilder.generateTwoTables("Orden de trabajo", DOrdenTrabajo.HEADERS, orden, "Servicios de la orden", DOrdenTrabajoServicio.HEADERS, servicios);
                    Email emailObject = new Email(event.getSender(), Email.SUBJECT, html);
                    sendEmail(emailObject);
                }
                case Token.GRAFICA -> {
                    List<String> params = event.getParams();
                    if (params != null && !params.isEmpty()) {
                        String modo = params.getFirst().trim().toLowerCase();
                        switch (modo) {
                            case "barras_mecanico" -> {
                                tableGraficaBarSuccess(event.getSender(), "Ingresos por Mecánico (Órdenes terminadas)",
                                        bordentrabajo.listarGraficaIngresosPorMecanico());
                            }
                            case "lineas_mes" -> {
                                tableGraficaLineSuccess(event.getSender(), "Ingresos por Mes (Órdenes terminadas)",
                                        bordentrabajo.listarGraficaIngresosPorMes());
                            }
                            default -> {
                                tableGraficaSuccess(event.getSender(), "Estado de Órdenes de Trabajo",
                                        bordentrabajo.listarGrafica());
                            }
                        }
                    } else {
                        tableGraficaSuccess(event.getSender(), "Estado de Órdenes de Trabajo",
                                bordentrabajo.listarGrafica());
                    }
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(),
                        "Comandos para ORDEN DE TRABAJO", explication, headers2,
                        (ArrayList<String[]>) bordentrabajo.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (ParseException ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }

    @Override
    public void servicio(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ServicioValidator.validarParametrosServicio(event.getParams());
                    bservicio.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio registrado correctamente en la orden.");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    ServicioValidator.validarParametrosServicio(paramsValidation);
                    bservicio.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio modificado correctamente.");
                }
                case Token.DELETE -> {
                    bservicio.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio eliminado correctamente.");
                }
                case Token.GET -> {
                    bservicio.listar();
                    tableNotifySuccess(event.getSender(), "Lista de servicios de taller", DServicio.HEADERS,
                            bservicio.listar());
                }
                case Token.VER -> {
                    bservicio.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Servicio de taller", DServicio.HEADERS,
                            bservicio.ver(event.getParams()));
                }
                case Token.GRAFICA -> {
                    bservicio.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de servicios realizados por tipo",
                            bservicio.listarGrafica());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(),
                        "Comandos para SERVICIO DE TALLER", explication, headers2,
                        (ArrayList<String[]>) bservicio.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }

    @Override
    public void ordentrabajoservicio(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ordenTrabajoServicioValidator.validarAgregar(event.getParams());
                    bordenTrabajoServicio.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio agregado a la orden correctamente");
                }
                case Token.MODIFY -> {
                    java.util.List<String> paramsValidation = new java.util.ArrayList<>(event.getParams());
                    ordenTrabajoServicioValidator.validarModificar(paramsValidation);
                    bordenTrabajoServicio.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio de orden actualizado correctamente");
                }
                case Token.DELETE -> {
                    bordenTrabajoServicio.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Servicio de orden eliminado correctamente");
                }
                case Token.GET -> {
                    bordenTrabajoServicio.listar();
                    tableNotifySuccess(event.getSender(), "Servicios por orden", DOrdenTrabajoServicio.HEADERS,
                            bordenTrabajoServicio.listar());
                }
                case Token.VER -> {
                    bordenTrabajoServicio.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Detalle servicio de orden", DOrdenTrabajoServicio.HEADERS,
                            bordenTrabajoServicio.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(),
                        "Comandos para ORDEN_TRABAJO_SERVICIO", explication, headers2,
                        (java.util.ArrayList<String[]>) bordenTrabajoServicio.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }






    PedidoValidator pedidoValidator = new PedidoValidator(); // Crear instancia de PedidoValidator
    @Override
    public void pedido(TokenEvent tokenEvent) {
        try {
            switch (tokenEvent.getAction()) {
                case Token.ADD -> {
                    pedidoValidator.validarParametrosPedido(tokenEvent.getParams());
                    bpedido.guardar(tokenEvent.getParams());
                    simpleNotifySuccess(tokenEvent.getSender(), "Pedido registrado correctamente");
                }
                case Token.GET -> {
                    bpedido.listar();
                    tableNotifySuccess(tokenEvent.getSender(), "Lista de pedidos", DPedido.HEADERS,
                            bpedido.listar());
                }
                case Token.DELETE -> {
                    bpedido.eliminar(tokenEvent.getParams());
                    simpleNotifySuccess(tokenEvent.getSender(), "Pedido eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(tokenEvent.getParams());
                    paramsValidation.removeFirst(); // Elimina el id del pedido
                    pedidoValidator.validarParametrosPedido(paramsValidation);
                    bpedido.modificar(tokenEvent.getParams());
                    simpleNotifySuccess(tokenEvent.getSender(), "Pedido modificado correctamente");
                }
                case Token.GRAFICA -> {
                    bpedido.listarGrafica();
                    tableGraficaSuccess(tokenEvent.getSender(), "Gráfica de Pedidos - Cantidad por estado",
                            bpedido.listarGrafica());
                }
                case Token.VER -> {
                    bpedido.ver(tokenEvent.getParams());
                    tableNotifySuccess(tokenEvent.getSender(), "Pedido", DPedido.HEADERS,
                            bpedido.ver(tokenEvent.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(tokenEvent.getSender(), "Comandos para el caso de uso PEDIDO",
                        explication, headers2, bpedido.ayuda());
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, tokenEvent.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, tokenEvent.getSender(), null);
        } catch (SQLException ex) {
            handleError(CONSTRAINTS_ERROR, tokenEvent.getSender(), null);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, tokenEvent.getSender(), exceptionToListString(ex));
        }
    }

    public void marca(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    MarcaValidator.validarParametrosMarca(event.getParams());
                    bmarca.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Marca registrada correctamente");
                }
                case Token.GET -> {
                    bmarca.listar();
                    tableNotifySuccess(event.getSender(), "Lista de marcas", DMarca.HEADERS,
                            bmarca.listar());
                }
                case Token.DELETE -> {
                    bmarca.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Marca eliminada correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.remove(0); // Elimina el id de la marca
                    MarcaValidator.validarParametrosMarca(paramsValidation);
                    bmarca.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Marca modificada correctamente");
                }
                case Token.VER -> {
                    bmarca.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Marca", DMarca.HEADERS,
                            bmarca.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso MARCA",
                        explication, headers2, (ArrayList<String[]>) bmarca.ayuda());
                case Token.GRAFICA -> {
                    bmarca.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Marcas - Cantidad por estado",
                            bmarca.listarGrafica());
                }
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (SQLException ex) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }
    public void cliente(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ClienteValidator.validarParametrosCliente(event.getParams());
                    bcliente.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Cliente registrado correctamente");
                }
                case Token.GET -> {
                    bcliente.listar();
                    tableNotifySuccess(event.getSender(), "Lista de clientes", DCliente.HEADERS,
                            bcliente.listar());
                }
                case Token.DELETE -> {
                    bcliente.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Cliente eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.remove(0);
                    ClienteValidator.validarParametrosCliente(paramsValidation);
                    bcliente.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Cliente modificado correctamente");
                }
                case Token.VER -> {
                    bcliente.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Cliente", DCliente.HEADERS,
                            bcliente.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso CLIENTE",
                        explication, headers2, (ArrayList<String[]>) bcliente.ayuda());
                case Token.GRAFICA -> {
                    bcliente.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Clientes - Cantidad por cliente",
                            bcliente.listarGrafica());
                }
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (SQLException ex) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }
    public void modelo(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ModeloValidator.validarParametrosModelo(event.getParams());
                    bmodelo.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Modelo registrado correctamente");
                }
                case Token.GET -> {
                    bmodelo.listar();
                    tableNotifySuccess(event.getSender(), "Lista de modelos", DModelo.HEADERS,
                            bmodelo.listar());
                }
                case Token.DELETE -> {
                    bmodelo.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Modelo eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.remove(0);
                    ModeloValidator.validarParametrosModelo(paramsValidation);
                    bmodelo.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Modelo modificado correctamente");
                }
                case Token.VER -> {
                    bmodelo.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Modelo", DModelo.HEADERS,
                            bmodelo.ver(event.getParams()));
                }
                case Token.GRAFICA -> {
                    bmodelo.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Modelos - Ingresos por cada modelo",
                            bmodelo.listarGrafica());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso MODELO",
                        explication, headers2, (ArrayList<String[]>) bmodelo.ayuda());
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (ParseException ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }
    public void motor(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    MotorValidator.validarParametrosMotor(event.getParams());
                    bmotor.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Motor registrado correctamente");
                }
                case Token.GET -> {
                    bmotor.listar();
                    tableNotifySuccess(event.getSender(), "Lista de motores", DMotor.HEADERS,
                            bmotor.listar());
                }
                case Token.DELETE -> {
                    bmotor.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Motor eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.remove(0); // Elimina el id del motor
                    MotorValidator.validarParametrosMotor(paramsValidation);
                    bmotor.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Motor modificado correctamente");
                }
                case Token.VER -> {
                    bmotor.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Motor", DMotor.HEADERS,
                            bmotor.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso MOTOR",
                        explication, headers2, (ArrayList<String[]>) bmotor.ayuda());
                case Token.GRAFICA -> {
                    ArrayList<String[]> datosGrafica = bmotor.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Motores - Cantidad por Marca y Modelo", datosGrafica);
                }
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (SQLException ex) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }
    public void parte(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    parteValidator.validarParametrosParte(event.getParams());
                    bparte.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Parte registrada correctamente");
                }
                case Token.GET -> {
                    bparte.listar();
                    tableNotifySuccess(event.getSender(), "Lista de partes", DParte.HEADERS,
                            bparte.listar());
                }
                case Token.DELETE -> {
                    bparte.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Parte eliminada correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.remove(0); // Elimina el id de la parte
                    parteValidator.validarParametrosParte(paramsValidation);
                    bparte.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Parte modificada correctamente");
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso PARTE",
                        explication, headers2, (ArrayList<String[]>) bparte.ayuda());
                case Token.GRAFICA -> {
                    bparte.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Partes",
                            bparte.listarGrafica());
                }
                case Token.VER -> {
                    bparte.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Parte", DParte.HEADERS,
                            bparte.ver(event.getParams()));
                }
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }/* catch (ParseException ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        }*/ catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        }
    }
}
