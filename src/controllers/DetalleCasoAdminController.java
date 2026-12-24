package controllers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import dao.BoletinAdminDAO;
import dao.UsuarioDAO;
import dao.IncidenteDAO;
import dao.ImagenDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import models.BoletinAdmin;
import models.Incidente;
import models.Usuario;
import models.Imagen;
import services.PDFService;
import services.VisorImagenService;
import api.IncidenteApiException;
import api.AsignacionIncidenteApiResponse;

public class DetalleCasoAdminController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Button btnVolver;
    @FXML private Button btnNuevoBoletin;
    @FXML private Button btnBoletinOriginal;
    @FXML private Button btnExportar;
    @FXML private Button btnResolver;
    @FXML private Button btnTomarCaso;
    @FXML private Button btnLiberarCaso;
    @FXML private Label lblResponsableCaso;

    @FXML private Label lblTituloCaso;
    @FXML private VBox contenedorBoletines;
    @FXML private VBox panelVistaPrevia;

    private Incidente incidenteActual;
    private Usuario usuarioActual;
    private Runnable onCasoResuelto;
    private Runnable onAsignacionCambiada;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final BoletinAdminDAO boletinAdminDAO = new BoletinAdminDAO();
    private final PDFService pdfService = new PDFService();
    private final IncidenteDAO incidenteDAO = new IncidenteDAO();
    private final ImagenDAO imagenDAO = new ImagenDAO();

    @FXML
    public void initialize() {
        usuarioActual = usuarioDAO.obtenerUsuarioActual();

        btnVolver.setOnAction(e -> volver());
        btnBoletinOriginal.setOnAction(e -> mostrarVistaPreviaOriginal());
        btnBoletinOriginal.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) abrirBoletinEmpleado();
        });

        btnNuevoBoletin.setOnAction(e -> crearNuevoBoletin());
        btnExportar.setOnAction(e -> exportarPDF());
        btnResolver.setOnAction(e -> resolverCaso());
        btnTomarCaso.setOnAction(e -> tomarCaso());
        btnLiberarCaso.setOnAction(e -> liberarCaso());
    }

    public void cargarIncidente(Incidente incidente) {
        this.incidenteActual = incidente;

        lblTituloCaso.setText("Expediente N° " + incidente.getId() + " - " + incidente.getTitulo());

        cargarBoletines();
        mostrarVistaPreviaOriginal();
        actualizarEstadoControles();
    }

    public void setOnCasoResuelto(Runnable onCasoResuelto) {
        this.onCasoResuelto = onCasoResuelto;
    }

    public void setOnAsignacionCambiada(Runnable onAsignacionCambiada) {
        this.onAsignacionCambiada = onAsignacionCambiada;
    }

    private void mostrarVistaPreviaOriginal() {
        if (incidenteActual == null) return;

        panelVistaPrevia.getChildren().clear();

        Label titulo = new Label("📄 Boletín original del empleado");
        titulo.getStyleClass().add("detail-title");

        Label caso = new Label("Caso: " + valor(incidenteActual.getTitulo()));
        Label empleado = new Label("Empleado: " + valor(incidenteActual.getNombreEmpleado()));
        Label sector = new Label("Sector: " + valor(incidenteActual.getSector()));
        Label prioridad = new Label("Prioridad: " + valor(String.valueOf(incidenteActual.getPrioridad())));
        Label estado = new Label("Estado: " + valor(incidenteActual.getEstado()));
        Label fecha = new Label("Fecha: " + formatearFechaHora(incidenteActual.getFecha()));
		Label lugar = crearEtiquetaAjustable("Lugar: " + valor(incidenteActual.getLugar()));
		Label involucrado = crearEtiquetaAjustable(
				"Involucrado: " + valor(incidenteActual.getNombreApellido())
				+ " | Cargo: " + valor(incidenteActual.getCargo())
		);
		Label identificacion = crearEtiquetaAjustable(
				"Matrícula: " + valor(incidenteActual.getMatricula())
				+ " | DNI: " + valor(incidenteActual.getDni())
		);
		Label sectorBoletin = crearEtiquetaAjustable(
				"Área: " + valor(incidenteActual.getArea())
				+ " | Superior inmediato: " + valor(incidenteActual.getSuperiorInmediato())
		);

        Label descripcionTitulo = new Label("Descripción:");
        descripcionTitulo.setStyle("-fx-font-weight:bold;");
        descripcionTitulo.getStyleClass().add("section-label");

        Label descripcion = crearEtiquetaAjustable(valor(incidenteActual.getDescripcion()));

		Label historialTitulo = new Label("Historial:");
		historialTitulo.setStyle("-fx-font-weight:bold;");
		historialTitulo.getStyleClass().add("section-label");

		Label historial = crearEtiquetaAjustable(valor(incidenteActual.getHistorial()));

        Label ayuda = new Label("Doble clic en el documento de la izquierda para abrir el formulario completo.");
        ayuda.setStyle("-fx-text-fill:#777;");

        panelVistaPrevia.getChildren().addAll(
                titulo, caso, empleado, sector, prioridad, estado, fecha,
				lugar, involucrado, identificacion, sectorBoletin,
				descripcionTitulo, descripcion,
				historialTitulo, historial
        );

        List<Imagen> imagenes = imagenDAO.obtenerPorIncidente(incidenteActual.getId());
        if (!imagenes.isEmpty()) {
            Label imagenesTitulo = new Label("Imágenes adjuntas:");
            imagenesTitulo.getStyleClass().add("section-label");

            FlowPane miniaturas = new FlowPane(10, 10);
			miniaturas.setMinWidth(0);
			miniaturas.setMaxWidth(Double.MAX_VALUE);
			miniaturas.prefWrapLengthProperty().bind(
					panelVistaPrevia.widthProperty().subtract(48)
			);
            for (Imagen adjunto : imagenes) {
                ImageView miniatura = VisorImagenService.crearMiniatura(adjunto, imagenes, 150, 110);
                if (miniatura != null) miniaturas.getChildren().add(miniatura);
            }

            Label ayudaImagen = new Label("Doble clic sobre una imagen para ampliarla o guardarla.");
            ayudaImagen.getStyleClass().add("card-meta");
            panelVistaPrevia.getChildren().addAll(imagenesTitulo, miniaturas, ayudaImagen);
        }

        panelVistaPrevia.getChildren().add(ayuda);
    }

    private void mostrarVistaPreviaBoletin(BoletinAdmin boletin) {
        panelVistaPrevia.getChildren().clear();

        Label titulo = new Label("📄 " + valor(boletin.getTitulo()));
        titulo.getStyleClass().add("detail-title");

        Label fecha = new Label("Fecha creación: " + valor(
                boletin.getFechaCreacion() != null
                        ? boletin.getFechaCreacion().format(FORMATO_FECHA_HORA)
                        : ""
        ));

        Label prioridad = new Label("Prioridad: " + valor(boletin.getPrioridad()));
        Label lugar = new Label("Lugar: " + valor(boletin.getLugar()));
        Label area = new Label("Área: " + valor(boletin.getArea()));
        Label involucrado = new Label("Involucrado: " + valor(boletin.getNombreApellido()));

        Label descTitulo = new Label("Descripción:");
        descTitulo.setStyle("-fx-font-weight:bold;");
        descTitulo.getStyleClass().add("section-label");

        Label descripcion = crearEtiquetaAjustable(valor(boletin.getDescripcion()));

        Label historialTitulo = new Label("Historial:");
        historialTitulo.setStyle("-fx-font-weight:bold;");
        historialTitulo.getStyleClass().add("section-label");

        Label historial = crearEtiquetaAjustable(valor(boletin.getHistorial()));

        Label ayuda = new Label("Doble clic sobre el boletín para editarlo.");
        ayuda.setStyle("-fx-text-fill:#777;");

        panelVistaPrevia.getChildren().addAll(
                titulo, fecha, prioridad, lugar, area, involucrado,
                descTitulo, descripcion,
                historialTitulo, historial,
                ayuda
        );
    }

    private void cargarBoletines() {
        contenedorBoletines.getChildren().clear();

        if (incidenteActual == null) return;

        List<BoletinAdmin> boletines =
                boletinAdminDAO.obtenerPorIncidente(incidenteActual.getId());

        if (boletines.isEmpty()) {
            Label vacio = new Label("No hay boletines internos.");
            vacio.getStyleClass().add("empty-state");
            contenedorBoletines.getChildren().add(vacio);
            return;
        }

        int numero = 1;

        for (BoletinAdmin boletin : boletines) {
            Button boton = new Button("📄 Boletín interno N° " + numero + " - " + valor(boletin.getTitulo()));
            boton.setMaxWidth(Double.MAX_VALUE);
            boton.getStyleClass().add("document-button");

            boton.setOnAction(e -> mostrarVistaPreviaBoletin(boletin));
            boton.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !estaResuelto() && esResponsableActual()) {
                    abrirFormularioBoletin(boletin);
                }
            });

            contenedorBoletines.getChildren().add(boton);
            numero++;
        }
    }

    private void abrirBoletinEmpleado() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/Boletin.fxml"));
            Parent root = loader.load();

            BoletinController controller = loader.getController();
            controller.cargarIncidente(incidenteActual);
            controller.modoLectura();

            Stage stage = new Stage();
            stage.setTitle("Boletín Original");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {
            System.getLogger("interfaz").log(System.Logger.Level.WARNING, "Operación fallida");
            mostrarError("No se pudo abrir el boletín original.");
        }
    }

    private void crearNuevoBoletin() {
        if (incidenteActual == null || estaResuelto() || !esResponsableActual()) return;

        BoletinAdmin boletin = new BoletinAdmin();
        boletin.setIncidenteId(incidenteActual.getId());
        boletin.setAdministradorId(usuarioActual.getId());
        boletin.setTitulo("Nuevo boletín interno");
        boletin.setDescripcion("");
        boletin.setPrioridad("MEDIA");

        abrirFormularioBoletin(boletin);
    }

    private void abrirFormularioBoletin(BoletinAdmin boletin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/BoletinAdminFormulario.fxml"));
            Parent root = loader.load();

            BoletinAdminFormularioController controller = loader.getController();
            controller.cargarBoletin(boletin);

            Stage stage = new Stage();
            stage.setTitle("Boletín interno");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.showAndWait();

            if (controller.fueGuardado()) {
                cargarBoletines();
                mostrarVistaPreviaBoletin(boletin);
            }

        } catch (Exception e) {
            System.getLogger("interfaz").log(System.Logger.Level.WARNING, "Operación fallida");
            mostrarError("No se pudo abrir el formulario del boletín.");
        }
    }

    private void exportarPDF() {
        try {
            boolean exportado = pdfService.exportarExpediente(
                    incidenteActual,
                    usuarioActual.getId(),
                    btnExportar.getScene().getWindow()
            );

            if (exportado) {
                mostrarInfo("Expediente exportado correctamente.");
            }

        } catch (Exception e) {
            System.getLogger("interfaz").log(System.Logger.Level.WARNING, "Operación fallida");
			String detalle = e.getMessage() == null || e.getMessage().isBlank()
					? ""
					: "\n\nDetalle: " + e.getMessage();
			mostrarError("No se pudo exportar el expediente." + detalle);
        }
    }

    private void volver() {
        btnVolver.getScene().getWindow().hide();
    }

    private void resolverCaso() {
        if (incidenteActual == null || usuarioActual == null || estaResuelto()) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Resolver expediente");
        confirmacion.setHeaderText("Resolver expediente N° " + incidenteActual.getId());
        confirmacion.setContentText(
                "El caso saldrá de la Bandeja y quedará disponible en Mis incidentes. ¿Desea continuar?"
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) return;

        try {
            if (!incidenteDAO.resolver(incidenteActual.getId(), usuarioActual.getId())) {
                mostrarError("No se pudo resolver el expediente o ya estaba resuelto.");
                return;
            }
        } catch (IncidenteApiException e) {
            mostrarError(e.getMessage());
            return;
        }

        incidenteActual.marcarResuelto(usuarioActual.getId(), java.time.LocalDateTime.now());
        actualizarEstadoControles();
        mostrarInfo("El expediente fue marcado como resuelto.");

        if (onCasoResuelto != null) onCasoResuelto.run();
        btnResolver.getScene().getWindow().hide();
    }

    private boolean estaResuelto() {
        return incidenteActual != null && "RESUELTO".equalsIgnoreCase(incidenteActual.getEstado());
    }

    private boolean esResponsableActual() {
        return incidenteActual != null
                && usuarioActual != null
                && incidenteActual.estaAsignadoA(usuarioActual.getId());
    }

    private void tomarCaso() {
        if (incidenteActual == null || incidenteActual.getAsignadoA() != null || estaResuelto()) return;
        try {
            AsignacionIncidenteApiResponse asignacion = incidenteDAO.tomar(
                    incidenteActual.getId(), usuarioActual.getId()
            );
            incidenteActual.asignarA(
                    asignacion.administradorId(),
                    asignacion.nombreResponsable(),
                    asignacion.fechaAsignacion()
            );
            actualizarEstadoControles();
            if (onAsignacionCambiada != null) onAsignacionCambiada.run();
        } catch (IncidenteApiException e) {
            mostrarError(e.getMessage());
        }
    }

    private void liberarCaso() {
        if (!esResponsableActual() || estaResuelto()) return;
        try {
            incidenteDAO.liberar(incidenteActual.getId(), usuarioActual.getId());
            incidenteActual.liberarAsignacion();
            actualizarEstadoControles();
            if (onAsignacionCambiada != null) onAsignacionCambiada.run();
        } catch (IncidenteApiException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarEstadoControles() {
        boolean resuelto = estaResuelto();
        boolean responsable = esResponsableActual();
        boolean sinResponsable = !resuelto && incidenteActual != null
                && incidenteActual.getAsignadoA() == null;
        btnNuevoBoletin.setDisable(resuelto || !responsable);
        btnResolver.setDisable(resuelto || !responsable);
        btnResolver.setText(resuelto ? "Caso resuelto" : "Resolver caso");
        btnTomarCaso.setVisible(sinResponsable);
        btnTomarCaso.setManaged(sinResponsable);
        btnLiberarCaso.setVisible(responsable && !resuelto);
        btnLiberarCaso.setManaged(responsable && !resuelto);
        lblResponsableCaso.setText(resuelto
                ? "Caso resuelto"
                : incidenteActual.getAsignadoA() == null
                        ? "Sin responsable"
                        : "A cargo de " + incidenteActual.getNombreResponsable());
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }

	private Label crearEtiquetaAjustable(String texto) {
		Label etiqueta = new Label(texto);
		etiqueta.setWrapText(true);
		etiqueta.setMinWidth(0);
		etiqueta.setMaxWidth(Double.MAX_VALUE);
		etiqueta.prefWidthProperty().bind(panelVistaPrevia.widthProperty().subtract(48));
		return etiqueta;
	}

    private String formatearFechaHora(String texto) {
        if (texto == null || texto.isBlank()) return "Sin fecha";
        try {
            return LocalDateTime.parse(texto).format(FORMATO_FECHA_HORA);
        } catch (DateTimeParseException e) {
            return texto.replace("T", " ");
        }
    }

    private void mostrarInfo(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
