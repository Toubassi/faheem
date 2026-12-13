package com.axsos.faheem.controllers;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.services.AdminDataService;
import com.axsos.faheem.services.AdminDataService.Dataset;
import com.axsos.faheem.services.AdminErrorService;
import com.axsos.faheem.services.CashLedgerService;
import com.axsos.faheem.services.CashLedgerService.EntryType;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final AdminDataService data;
    private final AdminErrorService errors;
    private final CashLedgerService cash;
    private final CurriculumFileRepository curriculum;
    private final QuestionReportRepository reports;
    private final Clock clock;

    public AdminDashboardController(AdminDataService data, AdminErrorService errors, CashLedgerService cash,
            CurriculumFileRepository curriculum, QuestionReportRepository reports, Clock clock) {
        this.data = data;
        this.errors = errors;
        this.cash = cash;
        this.curriculum = curriculum;
        this.reports = reports;
        this.clock = clock;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("overview", data.overview());
        model.addAttribute("totals", cash.totals());
        model.addAttribute("incidents", errors.recent());
        model.addAttribute("datasets", Dataset.values());
        if (!model.containsAttribute("cashId")) model.addAttribute("cashId", UUID.randomUUID());
        LocalDate today = LocalDate.now(clock);
        if (!model.containsAttribute("cashDate")) model.addAttribute("cashDate", today);
        model.addAttribute("today", today);
        return "admin-dashboard";
    }

    @GetMapping("/data")
    public String data(@RequestParam Dataset dataset, @RequestParam(defaultValue = "0") int page, Model model) {
        if (page < 0 || page >= Integer.MAX_VALUE / AdminDataService.PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var rows = data.rows(dataset, page);
        model.addAttribute("dataset", dataset);
        model.addAttribute("pageNumber", page);
        model.addAttribute("hasMore", rows.size() > AdminDataService.PAGE_SIZE);
        model.addAttribute("rows", rows.subList(0, Math.min(rows.size(), AdminDataService.PAGE_SIZE)));
        return "admin-data";
    }

    @PostMapping("/cash")
    public String recordCash(@RequestParam UUID id, @RequestParam LocalDate date, @RequestParam String currency,
            @RequestParam String amount, @RequestParam EntryType type,
            @RequestParam(defaultValue = "") String note, RedirectAttributes redirect) {
        try {
            cash.record(id, date, currency, amount, type, note);
            redirect.addFlashAttribute("cashStatus", "Cash transaction recorded.");
        } catch (IllegalArgumentException invalid) {
            redirect.addFlashAttribute("cashError", invalid.getMessage());
            redirect.addFlashAttribute("cashId", id);
            redirect.addFlashAttribute("cashDate", date);
            if (currency.length() <= 3) redirect.addFlashAttribute("cashCurrency", currency);
            if (amount.length() <= 19) redirect.addFlashAttribute("cashAmount", amount);
            redirect.addFlashAttribute("cashType", type.name());
            if (note.length() <= 200) redirect.addFlashAttribute("cashNote", note);
        } catch (DataIntegrityViolationException failure) {
            if (!cash.contains(id)) throw failure;
            redirect.addFlashAttribute("cashStatus", "This cash form was already submitted.");
        }
        return "redirect:/admin/dashboard#cash";
    }

    @GetMapping("/curriculum/{id}")
    public ResponseEntity<byte[]> downloadCurriculum(@PathVariable Long id) {
        var file = curriculum.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String extension = switch (file.getMediaType()) {
            case "application/pdf" -> ".pdf";
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "image/webp" -> ".webp";
            default -> ".bin";
        };
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("curriculum-" + id + extension).build().toString())
                .body(file.getContent());
    }

    @PostMapping("/reports/{id}/resolve")
    public String resolveReport(@PathVariable Long id) {
        var report = reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        report.setResolved(true);
        reports.save(report);
        return "redirect:/admin/data?dataset=REPORTS";
    }

    @PostMapping("/errors/{reference}/acknowledge")
    public String acknowledge(@PathVariable UUID reference) {
        errors.acknowledge(reference);
        return "redirect:/admin/dashboard#errors";
    }
}
