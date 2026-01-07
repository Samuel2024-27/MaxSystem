package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.Entidad.Impresora;
import com.MaxSystem.MaxSystem.Servicio.ImpresoraService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/impresoras")
public class ImpresoraController {

    private final ImpresoraService service;

    public ImpresoraController(ImpresoraService service) {
        this.service = service;
    }

    // ================= LISTAR TODAS =================
    @GetMapping
    public ResponseEntity<List<Impresora>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // ================= BUSCAR POR ID =================
    @GetMapping("/{id}")
    public ResponseEntity<Impresora> buscar(@PathVariable Long id) {
        Impresora i = service.buscarPorId(id);
        if (i == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(i);
    }

    // ================= CREAR IMPRESORA =================
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<Impresora> crear(
            @RequestPart("impresora") Impresora impresora,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        try {
            if (imagen != null && !imagen.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + imagen.getOriginalFilename();
                Path path = Paths.get("uploads/impresoras/" + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, imagen.getBytes());
                impresora.setImagen("/uploads/impresoras/" + fileName);
            }
            Impresora saved = service.guardar(impresora);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= ACTUALIZAR IMPRESORA =================
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PutMapping(value = "/{id}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<Impresora> actualizar(
            @PathVariable Long id,
            @RequestPart("impresora") Impresora impresora,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        try {
            impresora.setId(id);
            if (imagen != null && !imagen.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + imagen.getOriginalFilename();
                Path path = Paths.get("uploads/impresoras/" + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, imagen.getBytes());
                impresora.setImagen("/uploads/impresoras/" + fileName);
            }
            Impresora saved = service.guardar(impresora);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= ELIMINAR =================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok().build();
    }

    // ================= BÚSQUEDAS =================
    @GetMapping("/buscar/nombre")
    public ResponseEntity<List<Impresora>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(service.buscarPorNombre(nombre));
    }

    @GetMapping("/buscar/placa")
    public ResponseEntity<List<Impresora>> buscarPorPlaca(@RequestParam String placa) {
        return ResponseEntity.ok(service.buscarPorPlaca(placa));
    }

    @GetMapping("/buscar/serial")
    public ResponseEntity<List<Impresora>> buscarPorSerial(@RequestParam String serial) {
        return ResponseEntity.ok(service.buscarPorSerial(serial));
    }

    // ================= GENERAR PDF =================
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generarPdf(@PathVariable Long id) throws Exception {
        Impresora i = service.buscarPorId(id);
        if (i == null) return ResponseEntity.notFound().build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 54, 36);
        PdfWriter.getInstance(document, out);
        document.open();

        Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph p = new Paragraph("HOJA DE VIDA - IMPRESORA", title);
        p.setAlignment(Element.ALIGN_CENTER);
        document.add(p);
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 2f});

        table.addCell(makeHeader("Nombre"));
        table.addCell(makeCell(i.getNombre()));
        table.addCell(makeHeader("Usuario"));
        table.addCell(makeCell(i.getUsuario()));
        table.addCell(makeHeader("Marca"));
        table.addCell(makeCell(i.getMarca()));
        table.addCell(makeHeader("Placa"));
        table.addCell(makeCell(i.getPlaca()));
        table.addCell(makeHeader("Modelo"));
        table.addCell(makeCell(i.getModelo()));
        table.addCell(makeHeader("Serial"));
        table.addCell(makeCell(i.getSerial()));
        table.addCell(makeHeader("Ref-Toner"));
        table.addCell(makeCell(i.getRefToner()));
        table.addCell(makeHeader("Dirección IP"));
        table.addCell(makeCell(i.getDireccionIp()));
        table.addCell(makeHeader("Estado"));
        table.addCell(makeCell(i.getEstado()));

        if (i.getImagen() != null) {
            try {
                document.add(Chunk.NEWLINE);
                document.add(new Paragraph("Imagen:"));
                Image img = Image.getInstance("." + i.getImagen());
                img.scaleToFit(250, 250);
                img.setAlignment(Image.ALIGN_CENTER);
                document.add(img);
            } catch (Exception e) {
                document.add(new Paragraph("⚠️ No se pudo cargar la imagen."));
            }
        }

        document.add(table);
        document.add(Chunk.NEWLINE);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        document.add(new Paragraph("Generado: " + java.time.LocalDate.now().format(f)));
        document.close();

        byte[] bytes = out.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=impresora_" + id + ".pdf");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(bytes);
    }

    // ================= HELPERS =================
    private PdfPCell makeHeader(String text) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
        PdfPCell c = new PdfPCell(new Phrase(text, f));
        c.setBackgroundColor(new BaseColor(52, 73, 94));
        c.setPadding(6);
        return c;
    }

    private PdfPCell makeCell(String text) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        PdfPCell c = new PdfPCell(new Phrase(text != null ? text : "N/A", f));
        c.setPadding(6);
        return c;
    }
}
