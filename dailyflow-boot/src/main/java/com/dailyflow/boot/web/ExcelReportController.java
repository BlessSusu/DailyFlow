package com.dailyflow.boot.web;

import com.dailyflow.api.dto.ExcelBatchOptions;
import com.dailyflow.boot.excel.ExcelBatchService;
import com.dailyflow.core.domain.EngineType;
import jakarta.servlet.http.HttpServletRequest;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/reports/excel")
public class ExcelReportController {

    private final ExcelBatchService excelBatchService;

    public ExcelReportController(ExcelBatchService excelBatchService) {
        this.excelBatchService = excelBatchService;
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() throws IOException {
        byte[] body = excelBatchService.createTemplate();
        String filename = "dailyflow-batch-template.xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition(filename))
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
    }

    @PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> batchGenerate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "role", required = false) RoleType role,
            @RequestParam(value = "reportType", required = false) ReportType reportType,
            @RequestParam(value = "tone", required = false) ToneType tone,
            @RequestParam(value = "style", required = false) StyleType style,
            @RequestParam(value = "busyLevel", required = false) Integer busyLevel,
            @RequestParam(value = "engine", required = false) EngineType engine,
            HttpServletRequest httpRequest) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请上传 Excel 文件");
        }
        String name = file.getOriginalFilename();
        if (name != null && !name.toLowerCase().endsWith(".xlsx") && !name.toLowerCase().endsWith(".xls")) {
            throw new IllegalArgumentException("仅支持 .xlsx / .xls 文件");
        }
        ExcelBatchOptions options = new ExcelBatchOptions(role, reportType, tone, style, busyLevel, engine);
        byte[] result = excelBatchService.processAndExport(file, options, SessionIds.from(httpRequest));
        String outName = "dailyflow-filled-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition(outName))
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(result);
    }

    private static String contentDisposition(String filename) {
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        return "attachment; filename=\"" + filename + "\"; filename*=UTF-8''" + encoded;
    }
}
