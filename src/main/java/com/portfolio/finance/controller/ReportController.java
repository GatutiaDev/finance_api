package com.portfolio.finance.controller;

import com.portfolio.finance.dto.response.SummaryResponseDTO;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/reports")
public class ReportController {

    private final ReportService service;

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponseDTO> listaRelatorio(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate to,
            @AuthenticationPrincipal User user
            ){
        return ResponseEntity.ok(service.summary(from, to, user));
    }

}
