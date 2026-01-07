package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.Entidad.Mantenimiento;
import com.MaxSystem.MaxSystem.Servicio.MantenimientoService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/mantenimientos")
@CrossOrigin(origins = "*")
public class MantenimientoController {

    private final MantenimientoService service;

    public MantenimientoController(MantenimientoService service) {
        this.service = service;
    }

    // Listar todos
    @GetMapping
    public ResponseEntity<List<Mantenimiento>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // Obtener por id

    @GetMapping("/{id}")
    public ResponseEntity<Mantenimiento> buscar(@PathVariable Long id) {
        Mantenimiento m = service.buscarPorId(id);
        if (m == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(m);
    }


    @PostMapping

    public ResponseEntity<Mantenimiento> crear(@RequestBody Mantenimiento mantenimiento) {
        Mantenimiento saved = service.guardar(mantenimiento);
        return ResponseEntity.ok(saved);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Mantenimiento> actualizar(@PathVariable Long id, @RequestBody Mantenimiento mantenimiento) {
        mantenimiento.setId(id);
        Mantenimiento saved = service.guardar(mantenimiento);
        return ResponseEntity.ok(saved);
    }

    // Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok().build();
    }

    // Generar PDF bonito y con imagen (si existe)
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generarPDF(@PathVariable Long id) throws Exception {
        Mantenimiento m = service.buscarPorId(id);
        if (m == null) return ResponseEntity.notFound().build();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        String fechaTexto = m.getFecha() != null ? m.getFecha().format(dateFormatter) : "N/A";
        String horaTexto = m.getHora() != null ? m.getHora().format(timeFormatter) : "N/A";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 54, 36);
        PdfWriter.getInstance(document, out);
        document.open();

        // Título
        Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);
        Paragraph titulo = new Paragraph("FORMATO DE MANTENIMIENTO", tituloFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);
        document.add(Chunk.NEWLINE);

        // Nombre del mantenimiento + fecha registro
        String nombreMantenimiento = (m.getTipoMantenimiento() != null ? m.getTipoMantenimiento() : "Mantenimiento");
        String equipoStr = (m.getTipoEquipo() != null ? m.getTipoEquipo() : "");
        Paragraph sub = new Paragraph(nombreMantenimiento + " - " + equipoStr, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        sub.setAlignment(Element.ALIGN_CENTER);
        document.add(sub);
        document.add(new Paragraph("Fecha registro: " + fechaTexto + "   Hora: " + horaTexto));
        document.add(Chunk.NEWLINE);

        // Intentar cargar imagen de la estación (varias estrategias)
        String stationName = null;
        String imagePath = null;
        try {
            // Si en tu entidad Mantenimiento la estación es una entidad Estacion y tienes getters:
            if (m.getEstacion() != null) {
                // asumo que Estacion tiene getNombre() y getImagePath()
                try {
                    // obtengo nombre (si existe)
                    stationName = (String) m.getEstacion().getClass().getMethod("getNombre").invoke(m.getEstacion());
                } catch (NoSuchMethodException ignored) {
                }
                try {
                    imagePath = (String) m.getEstacion().getClass().getMethod("getImagePath").invoke(m.getEstacion());
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Exception ex) {
            // si por cualquier razón reflect falla, continuamos sin imagen
        }

        // Si no hay nombre, fallback a campo estacion (si es String)
        if (stationName == null) {
            try {
                // Si getEstacion() devuelve String (nombre), lo usamos:
                Object raw = m.getEstacion();
                if (raw instanceof String) stationName = (String) raw;
            } catch (Exception ignored) {}
        }

        // Cargar imagen si existe
        if (imagePath != null && !imagePath.isBlank()) {
            try {
                Path p = Paths.get(imagePath);
                if (!Files.exists(p)) {
                    // probar ruta uploads/estaciones/<imagePath>
                    Path p2 = Paths.get("uploads", "estaciones", imagePath).normalize();
                    if (Files.exists(p2)) p = p2;
                    else {
                        // probar si imagePath ya tiene uploads prefix
                        Path p3 = Paths.get(imagePath.replaceFirst("^/+", "")).normalize();
                        if (Files.exists(p3)) p = p3;
                        else p = null;
                    }
                }
                if (p != null && Files.exists(p)) {
                    byte[] bytes = Files.readAllBytes(p);
                    Image img = Image.getInstance(bytes);
                    img.scaleToFit(180, 120);
                    img.setAlignment(Element.ALIGN_CENTER);
                    document.add(img);
                    document.add(Chunk.NEWLINE);
                } else if (imagePath.startsWith("http")) {
                    // intentar cargar por URL si imagePath es URL
                    try {
                        Image img = Image.getInstance(imagePath);
                        img.scaleToFit(180, 120);
                        img.setAlignment(Element.ALIGN_CENTER);
                        document.add(img);
                        document.add(Chunk.NEWLINE);
                    } catch (Exception ignoreUrl) {
                        // no se pudo cargar la URL
                    }
                }
            } catch (Exception ex) {
                // si la carga de imagen falla, no interrumpe el PDF
                document.add(new Paragraph("📌 Imagen de estación no disponible"));
                document.add(Chunk.NEWLINE);
            }
        }

        // Tabla datos generales
        PdfPTable tablaDatos = new PdfPTable(2);
        tablaDatos.setWidthPercentage(100);
        tablaDatos.setSpacingBefore(6f);
        tablaDatos.setWidths(new float[] { 1f, 2f });

        tablaDatos.addCell(celdaHeader("Estación"));
        tablaDatos.addCell(celdaValor(stationName != null ? stationName : (m.getEstacion() != null ? m.getEstacion().toString() : "N/A")));

        tablaDatos.addCell(celdaHeader("Equipo"));
        tablaDatos.addCell(celdaValor(equipoStr));

        tablaDatos.addCell(celdaHeader("Tipo de Mantenimiento"));
        tablaDatos.addCell(celdaValor(nombreMantenimiento));

        tablaDatos.addCell(celdaHeader("Fecha"));
        tablaDatos.addCell(celdaValor(fechaTexto));

        tablaDatos.addCell(celdaHeader("Hora"));
        tablaDatos.addCell(celdaValor(horaTexto));

        document.add(tablaDatos);
        document.add(Chunk.NEWLINE);

        // Motivo / Descripción / Notas (cada sección con encabezado)
        document.add(tablaSeccion("MOTIVO DE INTERVENCIÓN", m.getMotivoIntervencion()));
        document.add(Chunk.NEWLINE);
        document.add(tablaSeccion("DESCRIPCIÓN DE LA LABOR REALIZADA", m.getDescripcionLabor()));
        document.add(Chunk.NEWLINE);
        document.add(tablaSeccion("NOTAS / OBSERVACIONES", m.getNotasObservaciones()));
        document.add(Chunk.NEWLINE);

        // Materiales
        document.add(tablaSeccion("MATERIALES UTILIZADOS", m.getMateriales()));
        document.add(Chunk.NEWLINE);

        // Estado (realizado / no realizado)
        boolean realizado = m.getRealizado() != null && m.getRealizado(); // aquí ya lo tratamos como Boolean
        BaseColor estadoColor = realizado ? BaseColor.GREEN : BaseColor.RED;
        Font estadoFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, estadoColor);
        PdfPCell estadoCell = new PdfPCell(new Phrase("ESTADO: " + (realizado ? "REALIZADO" : "NO REALIZADO"), estadoFont));
        estadoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        estadoCell.setPadding(10);
        PdfPTable tablaEstado = new PdfPTable(1);
        tablaEstado.setWidthPercentage(100);
        tablaEstado.addCell(estadoCell);
        document.add(tablaEstado);
        document.add(Chunk.NEWLINE);


        // Firmas (placeholder si no hay campo 'realizadoPor' en la entidad)
        PdfPTable firmas = new PdfPTable(2);
        firmas.setWidthPercentage(100);
        firmas.setSpacingBefore(8f);
        firmas.addCell(celdaValor("Realizado por: ________________________"));
        firmas.addCell(celdaValor("Solicitado por: " + (m.getSolicitadoPor() != null ? m.getSolicitadoPor() : "N/A")));
        document.add(firmas);

        document.close();

        byte[] bytes = out.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=mantenimiento_" + id + ".pdf");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(bytes);
    }

    // helpers para celdas y secciones
    private PdfPCell celdaHeader(String texto) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setBackgroundColor(new BaseColor(52, 73, 94));
        c.setPadding(6);
        return c;
    }

    private PdfPCell celdaValor(String texto) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        PdfPCell c = new PdfPCell(new Phrase(texto != null ? texto : "N/A", f));
        c.setPadding(6);
        return c;
    }

    private PdfPTable tablaSeccion(String titulo, String contenido) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell header = new PdfPCell(new Phrase(titulo, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE)));
        header.setBackgroundColor(new BaseColor(44, 62, 80));
        header.setPadding(6);
        t.addCell(header);

        PdfPCell body = new PdfPCell(new Phrase(contenido != null ? contenido : "N/A", FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK)));
        body.setPadding(8);
        t.addCell(body);
        return t;
    }

}
