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
    private final BProducto bproducto;
    private final BPromocion bofertas;
    private final BEmpresa bempresa;
    private final BVenta bventa;

    private final BDeudor bdeudor;
    private final BPedido bpedido;

    private final BInventario binventario;

    private final BPago bpago;
    private final BPlanPago bplanpago;
    private final BFactura bfactura;
    private final BHelp bhelp;

    private final BMarca bmarca;
    private final BModelo bmodelo;
    private final BMotor bmotor;
    private final BParte bparte;
    private final ParteValidator parteValidator;
    private final PlanPagoValidator planPagoValidator;
    private final FacturaValidator facturaValidator;

    private final BOrdenTrabajo bordentrabajo;
    private final BServicio bservicio;
    private final BIncidencia bincidencia;
    private final BReporte breporte;

    private final OrdenTrabajoValidator ordentrabajoValidator;
    private final ServicioValidator servicioValidator;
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
        bproducto = new BProducto();
        bofertas = new BPromocion();
        bempresa = new BEmpresa();
        bventa = new BVenta();
        binventario = new BInventario();

        bdeudor = new BDeudor();
        bpedido = new BPedido();

        bpago = new BPago();
        bplanpago = new BPlanPago();
        bfactura = new BFactura();
        bhelp = new BHelp();

        bmarca = new BMarca();
        bmodelo = new BModelo();
        bmotor =  new BMotor();
        bparte = new BParte();
        parteValidator = new ParteValidator();
        planPagoValidator = new PlanPagoValidator();
        facturaValidator = new FacturaValidator();

        bordentrabajo = new BOrdenTrabajo();
        bservicio = new BServicio();
        bincidencia = new BIncidencia();
        breporte = new BReporte();

        ordentrabajoValidator = new OrdenTrabajoValidator();
        servicioValidator = new ServicioValidator();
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
                    UsuarioValidator.validarParametrosUsuario(event.getParams());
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
                    UsuarioValidator.validarParametrosUsuario(paramsValidation);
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
                    bplanpago.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Plan de pago", DPlanPago.HEADERS,
                            bplanpago.ver(event.getParams()));
                }
                case Token.GET -> {
                    bplanpago.listar();
                    tableNotifySuccess(event.getSender(), "Lista de planes de pago", DPlanPago.HEADERS,
                            bplanpago.listar());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso PLANPAGO",
                        explication, headers2, (java.util.ArrayList<String[]>) bplanpago.ayuda());
            }
        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        }
    }

    ProductoValidator ProductoValidator = new ProductoValidator(); // Crear instancia de ProductoValidator

    @Override
    public void producto(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ProductoValidator.validarParametrosProducto(event.getParams());
                    bproducto.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Producto registrado correctamente");
                }
                case Token.GET -> {
                    bproducto.listar();
                    tableNotifySuccess(event.getSender(), "Lista de productos", DProducto.HEADERS,
                            bproducto.listar());
                }
                case Token.DELETE -> {
                    bproducto.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Producto eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id del producto
                    ProductoValidator.validarParametrosProducto(paramsValidation);
                    bproducto.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Producto modificado correctamente");
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso PRODUCTO",
                        explication, headers2, (ArrayList<String[]>) bproducto.ayuda());
                case Token.GRAFICA -> {
                    bproducto.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Productos - Producto ingresado por proveedor",
                            bproducto.listarGrafica());
                }
                case Token.VER -> {
                    bproducto.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Producto", DProducto.HEADERS,
                            bproducto.ver(event.getParams()));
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
    public void incidencia(TokenEvent event) {
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    IncidenciaValidator.validarParametrosIncidencia(event.getParams());
                    bincidencia.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Incidencia registrada correctamente.");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst();
                    IncidenciaValidator.validarParametrosIncidencia(paramsValidation);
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
                    // Validar parámetros básicos
                    OrdenTrabajoValidator.validarParametrosOrden(event.getParams());
                    
                    // Validar tipos de usuario
                    OrdenTrabajoValidator validator = new OrdenTrabajoValidator();
                    int clienteId = Integer.parseInt(event.getParams().get(0));
                    int mecanicoId = Integer.parseInt(event.getParams().get(1));
                    
                    if (!validator.usuarioExisteEnBD(clienteId)) {
                        throw new IllegalArgumentException("El cliente especificado no existe");
                    }
                    if (!validator.usuarioExisteEnBD(mecanicoId)) {
                        throw new IllegalArgumentException("El mecánico especificado no existe");
                    }
                    if (!validator.esTipoUsuario(clienteId, "cliente")) {
                        throw new IllegalArgumentException("El ID proporcionado no corresponde a un cliente");
                    }
                    if (!validator.esTipoUsuario(mecanicoId, "mecanico")) {
                        throw new IllegalArgumentException("El ID proporcionado no corresponde a un mecánico");
                    }
                    
                    bordentrabajo.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Orden de trabajo registrada correctamente como pendiente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    if (paramsValidation.size() < 5) {
                        throw new IllegalArgumentException("Se requieren 5 parámetros: id, cliente_id, mecanico_id, estado, descripcion");
                    }
                    
                    String nuevoEstado = paramsValidation.get(3);
                    if (!nuevoEstado.matches("^(pendiente|en_progreso|terminado|cancelado)$")) {
                        throw new IllegalArgumentException("Estado no válido. Estados permitidos: pendiente, en_progreso, terminado, cancelado");
                    }
                    
                    paramsValidation.removeFirst(); // quitar id
                    OrdenTrabajoValidator.validarParametrosOrden(paramsValidation);
                    bordentrabajo.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Orden de trabajo modificada correctamente. Nuevo estado: " + nuevoEstado);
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
                    bordentrabajo.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Orden de trabajo", DOrdenTrabajo.HEADERS,
                            bordentrabajo.ver(event.getParams()));
                }
                case Token.GRAFICA -> {
                    bordentrabajo.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Estado de Órdenes de Trabajo",
                            bordentrabajo.listarGrafica());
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
    public void oferta(TokenEvent event) {
        // TODO Auto-generated method stub
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    PromocionValidator.validarParametrosOferta(event.getParams());
                    bofertas.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Oferta registrada correctamente");
                }
                case Token.GET -> {
                    bofertas.listar();
                    tableNotifySuccess(event.getSender(), "Lista de ofertas", DPromocion.HEADERS,
                            bofertas.listar());
                }
                case Token.DELETE -> {
                    bofertas.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Oferta eliminada correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id de la oferta
                    PromocionValidator.validarParametrosOferta(paramsValidation);
                    bofertas.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Oferta modificada correctamente");
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso OFERTA",
                        explication, headers2, (ArrayList<String[]>) bofertas.ayuda());
                case Token.GRAFICA -> {
                    bofertas.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Ofertas - Total de ventas por oferta",
                            bofertas.listarGrafica());
                }
                case Token.VER -> {
                    bofertas.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Oferta", DPromocion.HEADERS,
                            bofertas.ver(event.getParams()));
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
    public void empresa(TokenEvent event) {
        // TODO Auto-generated method stub
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    EmpresaValidation.validarParametrosEmpresa(event.getParams());
                    bempresa.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Empresa registrada correctamente");
                }
                case Token.GET -> {
                    bempresa.listar();
                    tableNotifySuccess(event.getSender(), "Acerca de nosotros", DEmpresa.HEADERS,
                            bempresa.listar());
                }
                case Token.DELETE -> {
                    bempresa.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Empresa eliminada correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id de la empresa
                    EmpresaValidation.validarParametrosEmpresa(paramsValidation);
                    bempresa.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Empresa modificada correctamente");
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso EMPRESA",
                        explication, headers2, (ArrayList<String[]>) bempresa.ayuda());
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

    InventarioValidator inventarioValidator = new InventarioValidator(); // Crear instancia de InventarioValidator

    @Override
    public void inventario(TokenEvent event) {
        // TODO Auto-generated method stub
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    inventarioValidator.validarParametrosInventario(event.getParams());
                    binventario.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Inventario registrado correctamente");
                }
                case Token.GET -> {
                    binventario.listar();
                    tableNotifySuccess(event.getSender(), "Lista de inventarios", DInventario.HEADERS,
                            binventario.listar());
                }
                case Token.DELETE -> {
                    binventario.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Inventario eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id del inventario
                    inventarioValidator.validarParametrosInventario(paramsValidation);
                    binventario.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Inventario modificado correctamente");
                }
                case Token.GRAFICA -> {
                    binventario.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Inventario - Saldo de productos",
                            binventario.listarGrafica());
                }
                case Token.VER -> {
                    binventario.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Inventario", DInventario.HEADERS,
                            binventario.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso INVENTARIO",
                        explication, headers2, binventario.ayuda());
            }

        } catch (NumberFormatException ex) {
            handleError(NUMBER_FORMAT_ERROR, event.getSender(), null);
        } catch (SQLException exes) {
            handleError(CONSTRAINTS_ERROR, event.getSender(), null);
        } catch (IndexOutOfBoundsException ex) {
            handleError(INDEX_OUT_OF_BOUND_ERROR, event.getSender(), null);
        } catch (IllegalArgumentException ex) {
            handleError(VALIDATION_ERROR, event.getSender(), exceptionToListString(ex));
        } catch (Exception ex) {
            Logger.getLogger(MailApplication.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    VentaValidator ventaValidator = new VentaValidator(); // Crear instancia de VentaValidator
    @Override
    public void venta(TokenEvent event) {
        // TODO Auto-generated method stub
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    ventaValidator.validarParametrosVenta(event.getParams());
                    bventa.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Venta registrada correctamente");
                }
                case Token.GET -> {
                    bventa.listar();
                    tableNotifySuccess(event.getSender(), "Lista de ventas", DVenta.HEADERS,
                            bventa.listar());
                }
                case Token.DELETE -> {
                    bventa.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Venta eliminada correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id de la venta
                    ventaValidator.validarParametrosVenta(paramsValidation);
                    bventa.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Venta modificada correctamente");
                }
                case Token.VER -> {
                    bventa.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Venta", DVenta.HEADERS,
                            bventa.ver(event.getParams()));
                }
                case Token.GRAFICA -> {
                    bventa.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Ventas - Ventas por mes",
                            bventa.listarGrafica());
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso VENTA",
                        explication, headers2, bventa.ayuda());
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

    DeudorValidator DeudorValidator = new DeudorValidator(); // Crear instancia de DeudorValidator
    @Override
    public void deudor(TokenEvent event) {
        // TODO Auto-generated method stub
        try {
            switch (event.getAction()) {
                case Token.ADD -> {
                    DeudorValidator.validarParametrosDeudor(event.getParams());
                    bdeudor.guardar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Deudor registrado correctamente");
                }
                case Token.GET -> {
                    bdeudor.listar();
                    tableNotifySuccess(event.getSender(), "Lista de deudores", DDeudor.HEADERS,
                            bdeudor.listar());
                }
                case Token.DELETE -> {
                    bdeudor.eliminar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Deudor eliminado correctamente");
                }
                case Token.MODIFY -> {
                    List<String> paramsValidation = new ArrayList<>(event.getParams());
                    paramsValidation.removeFirst(); // Elimina el id del deudor
                    DeudorValidator.validarParametrosDeudor(paramsValidation);
                    bdeudor.modificar(event.getParams());
                    simpleNotifySuccess(event.getSender(), "Deudor modificado correctamente");
                }
                case Token.GRAFICA -> {
                    bdeudor.listarGrafica();
                    tableGraficaSuccess(event.getSender(), "Gráfica de Deudores - Deudas por cada usuario",
                            bdeudor.listarGrafica());
                }
                case Token.VER -> {
                    bdeudor.ver(event.getParams());
                    tableNotifySuccess(event.getSender(), "Deudor", DDeudor.HEADERS,
                            bdeudor.ver(event.getParams()));
                }
                case Token.AYUDA -> tableNotifySuccessHelp(event.getSender(), "Comandos para el caso de uso DEUDOR",
                        explication, headers2, bdeudor.ayuda());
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
