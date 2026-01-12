package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.*;
import com.doctorportal.entity.*;
import com.doctorportal.repository.*;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {

    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final ClinicPrescriptionTemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;

    public PrescriptionService(AppointmentRepository appointmentRepository,
                               PrescriptionRepository prescriptionRepository,
                               ClinicPrescriptionTemplateRepository templateRepository,
                               UserRepository userRepository,
                               ClinicRepository clinicRepository) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescription(UUID appointmentId) {
        UUID tenantId = requireTenant();
        Appointment appt = loadAndValidateAppointmentForDoctor(tenantId, appointmentId);

        Optional<Prescription> existing = prescriptionRepository.findFirstByTenantIdAndAppointmentId(tenantId, appointmentId);
        if (existing.isEmpty()) {
            PrescriptionResponse r = new PrescriptionResponse();
            r.setAppointmentId(appointmentId);
            r.setPatientUserId(appt.getPatientUserId());
            r.setDoctorId(appt.getDoctorId());
            r.setExists(false);
            r.setItems(List.of());
            return r;
        }
        return toResponse(existing.get(), true);
    }

    @Transactional
    public PrescriptionResponse saveOrUpdate(UUID appointmentId, PrescriptionRequest req) {
        UUID tenantId = requireTenant();
        Appointment appt = loadAndValidateAppointmentForDoctor(tenantId, appointmentId);
        validateRequest(req);

        Prescription prescription = prescriptionRepository
                .findFirstByTenantIdAndAppointmentId(tenantId, appointmentId)
                .orElseGet(() -> {
                    Prescription p = new Prescription();
                    p.setTenantId(tenantId);
                    p.setAppointmentId(appointmentId);
                    p.setPatientUserId(appt.getPatientUserId());
                    p.setDoctorId(appt.getDoctorId());
                    return p;
                });

        prescription.setDiagnosis(req.getDiagnosis());
        prescription.setNotes(req.getNotes());

        if (prescription.getItems() == null) {
            prescription.setItems(new ArrayList<>());
        }
        prescription.getItems().clear();
        if (req.getItems() != null) {
            for (PrescriptionItemRequest ir : req.getItems()) {
                PrescriptionItem item = new PrescriptionItem();
                item.setTenantId(tenantId);
                item.setPrescription(prescription);
                item.setMedicineName(ir.getMedicineName());
                item.setDosage(ir.getDosage());
                item.setDuration(ir.getDuration());
                item.setInstructions(ir.getInstructions());
                prescription.getItems().add(item);
            }
        }

        Prescription saved = prescriptionRepository.save(prescription);

        appt.setStatus("COMPLETED");
        appointmentRepository.save(appt);

        return toResponse(saved, true);
    }

    @Transactional(readOnly = true)
    public PrintablePrescriptionDto generatePrintable(UUID appointmentId) {
        UUID tenantId = requireTenant();
        Appointment appt = loadAndValidateAppointmentForDoctor(tenantId, appointmentId);

        Prescription prescription = prescriptionRepository
                .findFirstByTenantIdAndAppointmentId(tenantId, appointmentId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found for appointment"));

        User patient = userRepository.findById(prescription.getPatientUserId()).orElse(null);
        User doctor = userRepository.findById(prescription.getDoctorId()).orElse(null);

        ClinicPrescriptionTemplate template = resolveTemplate(tenantId, appt.getClinicId(), appt.getDoctorId());

        String header = (template != null && template.getHeaderHtml() != null)
                ? template.getHeaderHtml()
                : "<div style='text-align:center'><h2>Prescription</h2></div>";
        String footer = (template != null && template.getFooterHtml() != null)
                ? template.getFooterHtml()
                : "<div style='text-align:center;font-size:12px'>-- End --</div>";

        String body = buildHtmlBody(prescription, appt, patient, doctor);

        PrintablePrescriptionDto dto = new PrintablePrescriptionDto();
        dto.setPrescriptionId(prescription.getId());
        dto.setAppointmentId(appt.getId());
        dto.setHtml(header + body + footer);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<PrescriptionListItemDto> listByMobile(String mobile) {
        UUID tenantId = requireTenant();
        UUID doctorId = resolveCurrentDoctorId();

        Optional<User> patientOpt = userRepository.findFirstByTenantIdAndMobile(tenantId, mobile);
        if (patientOpt.isEmpty()) {
            return List.of();
        }
        User patient = patientOpt.get();

        List<Prescription> prescriptions =
                prescriptionRepository.findByTenantIdAndPatientUserIdOrderByCreatedAtDesc(tenantId, patient.getId());

        return prescriptions.stream().map(p -> {
            PrescriptionListItemDto dto = new PrescriptionListItemDto();
            dto.setPrescriptionId(p.getId());
            dto.setAppointmentId(p.getAppointmentId());
            dto.setDiagnosis(p.getDiagnosis());
            dto.setCreatedAt(p.getCreatedAt());

            appointmentRepository.findById(p.getAppointmentId()).ifPresent(appt -> {
                dto.setAppointmentDate(appt.getAppointmentDate());
                clinicRepository.findById(appt.getClinicId()).ifPresent(clinic -> {
                    dto.setClinicName(clinic.getName());
                });
            });
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> generatePdfByPrescriptionId(UUID prescriptionId) {
        UUID tenantId = requireTenant();
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found"));
        Appointment appt = appointmentRepository.findById(prescription.getAppointmentId())
                .orElseThrow(() -> new IllegalStateException("Appointment not found"));

        if (!tenantId.equals(prescription.getTenantId()) || !tenantId.equals(appt.getTenantId())) {
            throw new IllegalStateException("Tenant mismatch");
        }
        UUID currentDoctorId = resolveCurrentDoctorId();
        if (!appt.getDoctorId().equals(currentDoctorId)) {
            throw new IllegalStateException("Forbidden");
        }

        ClinicPrescriptionTemplate template = resolveTemplate(tenantId, appt.getClinicId(), appt.getDoctorId());

        User patient = userRepository.findById(prescription.getPatientUserId()).orElse(null);
        User doctor = userRepository.findById(prescription.getDoctorId()).orElse(null);

        String header = (template != null && template.getHeaderHtml() != null)
                ? template.getHeaderHtml()
                : "<div style='text-align:center'><h2>Prescription</h2></div>";
        String footer = (template != null && template.getFooterHtml() != null)
                ? template.getFooterHtml()
                : "<div style='text-align:center;font-size:12px'>-- End --</div>";

        String body = buildHtmlBody(prescription, appt, patient, doctor);

        // XHTML-safe assembly for OpenHTMLtoPDF
        String fullHtml = buildXhtml(header, body, footer);

        byte[] pdfBytes = htmlToPdf(fullHtml);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "prescription_" + prescription.getId() + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> generatePdfByAppointmentId(UUID appointmentId) {
        UUID tenantId = requireTenant();
        Appointment appt = loadAndValidateAppointmentForDoctor(tenantId, appointmentId);
        Prescription prescription = prescriptionRepository
                .findFirstByTenantIdAndAppointmentId(tenantId, appointmentId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found"));

        ClinicPrescriptionTemplate template = resolveTemplate(tenantId, appt.getClinicId(), appt.getDoctorId());

        User patient = userRepository.findById(prescription.getPatientUserId()).orElse(null);
        User doctor = userRepository.findById(prescription.getDoctorId()).orElse(null);

        String header = (template != null && template.getHeaderHtml() != null)
                ? template.getHeaderHtml()
                : "<div style='text-align:center'><h2>Prescription</h2></div>";
        String footer = (template != null && template.getFooterHtml() != null)
                ? template.getFooterHtml()
                : "<div style='text-align:center;font-size:12px'>-- End --</div>";

        String body = buildHtmlBody(prescription, appt, patient, doctor);

        // XHTML-safe assembly for OpenHTMLtoPDF
        String fullHtml = buildXhtml(header, body, footer);

        byte[] pdfBytes = htmlToPdf(fullHtml);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "prescription_" + prescription.getId() + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    // Resolves doctor-specific template, fallback to clinic default, then null
    private ClinicPrescriptionTemplate resolveTemplate(UUID tenantId, UUID clinicId, UUID doctorId) {
        return templateRepository
                .findFirstByTenantIdAndClinicIdAndDoctorId(tenantId, clinicId, doctorId)
                .or(() -> templateRepository.findFirstByTenantIdAndClinicIdAndDoctorIdIsNull(tenantId, clinicId))
                .orElse(null);
    }

    private String buildHtmlBody(Prescription p, Appointment appt, User patient, User doctor) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial, sans-serif;'>");
        sb.append("<p><strong>Date:</strong> ").append(appt.getAppointmentDate()).append("</p>");
        if (doctor != null) {
            sb.append("<p><strong>Doctor:</strong> ").append(nullSafe(doctor.getName()))
                    .append(" (Mobile: ").append(nullSafe(doctor.getMobile())).append(")</p>");
        }
        if (patient != null) {
            sb.append("<p><strong>Patient:</strong> ").append(nullSafe(patient.getName()))
                    .append(" | ").append(nullSafe(patient.getGender()))
                    .append(" | DOB: ").append(nullSafe(patient.getDateOfBirth())).append("</p>");
            sb.append("<p><strong>Location:</strong> ")
                    .append(nullSafe(patient.getCity())).append(", ")
                    .append(nullSafe(patient.getDistrict())).append(", ")
                    .append(nullSafe(patient.getState())).append("</p>");
        }
        if (p.getDiagnosis() != null && !p.getDiagnosis().isBlank()) {
            sb.append("<h3>Diagnosis</h3><p>").append(escape(p.getDiagnosis())).append("</p>");
        }
        if (p.getNotes() != null && !p.getNotes().isBlank()) {
            sb.append("<h3>Notes</h3><p>").append(escape(p.getNotes())).append("</p>");
        }
        if (p.getItems() != null && !p.getItems().isEmpty()) {
            sb.append("<h3>Medications</h3>");
            sb.append("<table style='width:100%;border-collapse:collapse;' border='1'>");
            sb.append("<tr><th>Medicine</th><th>Dosage</th><th>Duration</th><th>Instructions</th></tr>");
            for (PrescriptionItem it : p.getItems()) {
                sb.append("<tr>")
                        .append("<td>").append(escape(it.getMedicineName())).append("</td>")
                        .append("<td>").append(escapeOrEmpty(it.getDosage())).append("</td>")
                        .append("<td>").append(escapeOrEmpty(it.getDuration())).append("</td>")
                        .append("<td>").append(escapeOrEmpty(it.getInstructions())).append("</td>")
                        .append("</tr>");
            }
            sb.append("</table>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String nullSafe(Object o) { return o == null ? "" : o.toString(); }
    private String escapeOrEmpty(String s) { return (s == null || s.isBlank()) ? "" : escape(s); }
    private String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    private void validateRequest(PrescriptionRequest req) {
        boolean hasItems = req.getItems() != null && !req.getItems().isEmpty();
        boolean hasDiagnosis = req.getDiagnosis() != null && !req.getDiagnosis().isBlank();
        boolean hasNotes = req.getNotes() != null && !req.getNotes().isBlank();
        if (!hasItems && !hasDiagnosis && !hasNotes) {
            throw new IllegalArgumentException("Prescription must have at least a diagnosis, notes, or one item");
        }
        if (hasItems) {
            for (PrescriptionItemRequest ir : req.getItems()) {
                if (ir.getMedicineName() == null || ir.getMedicineName().isBlank()) {
                    throw new IllegalArgumentException("Medicine name is required for each item");
                }
            }
        }
    }

    private Appointment loadAndValidateAppointmentForDoctor(UUID tenantId, UUID appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found"));
        if (!tenantId.equals(appt.getTenantId())) {
            throw new IllegalStateException("Tenant mismatch");
        }
        UUID currentDoctorId = resolveCurrentDoctorId();
        if (!appt.getDoctorId().equals(currentDoctorId)) {
            throw new IllegalStateException("Forbidden: appointment belongs to another doctor");
        }
        return appt;
    }

    private PrescriptionResponse toResponse(Prescription p, boolean exists) {
        PrescriptionResponse r = new PrescriptionResponse();
        r.setPrescriptionId(p.getId());
        r.setAppointmentId(p.getAppointmentId());
        r.setPatientUserId(p.getPatientUserId());
        r.setDoctorId(p.getDoctorId());
        r.setDiagnosis(p.getDiagnosis());
        r.setNotes(p.getNotes());
        r.setExists(exists);
        List<PrescriptionItemDto> items = (p.getItems() == null) ? List.of()
                : p.getItems().stream().map(it -> {
            PrescriptionItemDto dto = new PrescriptionItemDto();
            dto.setMedicineName(it.getMedicineName());
            dto.setDosage(it.getDosage());
            dto.setDuration(it.getDuration());
            dto.setInstructions(it.getInstructions());
            return dto;
        }).collect(Collectors.toList());
        r.setItems(items);
        return r;
    }

    private UUID requireTenant() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");
        return tenantId;
    }

    private UUID resolveCurrentDoctorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user");
        }
        String login;
        Object principal = auth.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User u) {
            login = u.getUsername();
        } else if (principal instanceof String s) {
            login = s;
        } else {
            throw new IllegalStateException("Unsupported principal type");
        }

        Optional<User> userOpt = userRepository.findFirstByMobile(login)
                .or(() -> userRepository.findFirstByUsername(login));
        User user = userOpt.orElseThrow(() -> new IllegalStateException("Doctor account not found"));
        if (!"DOCTOR".equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException("Current user is not a doctor");
        }
        return user.getId();
    }

    private byte[] htmlToPdf(String html) {
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(baos);
            builder.run();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF", e);
        }
    }

    // Helper: build XHTML-safe document for OpenHTMLtoPDF (self-close meta/img/br)
    private String buildXhtml(String header, String body, String footer) {
        String sanitizedHeader = header
                .replace("<br>", "<br/>")
                .replaceAll("<img([^>]*?)(?<!/)>", "<img$1/>");
        String sanitizedBody = body
                .replace("<br>", "<br/>")
                .replaceAll("<img([^>]*?)(?<!/)>", "<img$1/>");
        String sanitizedFooter = footer
                .replace("<br>", "<br/>")
                .replaceAll("<img([^>]*?)(?<!/)>", "<img$1/>");

        return "<html>" +
                "<head>" +
                "<meta charset='UTF-8'/>" +  // self-closing meta required by XHTML parser
                "</head>" +
                "<body>" +
                sanitizedHeader +
                sanitizedBody +
                sanitizedFooter +
                "</body>" +
                "</html>";
    }
}