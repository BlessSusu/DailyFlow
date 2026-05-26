package com.dailyflow.boot.export;

import com.dailyflow.boot.history.GenerationHistoryEntity;
import com.dailyflow.boot.history.GenerationHistoryRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

@Service
public class ReportExportService {

    private final GenerationHistoryRepository historyRepository;

    public ReportExportService(GenerationHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public byte[] exportPdf(String sessionId, String historyId) {
        GenerationHistoryEntity entity = historyRepository.findByIdAndSessionId(historyId, sessionId)
                .orElseThrow(() -> new IllegalArgumentException("历史记录不存在"));
        String html = """
                <!DOCTYPE html><html><head><meta charset="UTF-8"/>
                <style>body{font-family:sans-serif;padding:24px;line-height:1.6;}
                h1,h2,h3{color:#1a1a2e;} pre{background:#f4f6fb;padding:12px;}</style>
                </head><body>%s</body></html>
                """.formatted(markdownToSimpleHtml(entity.getMarkdown()));
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("PDF 导出失败: " + e.getMessage(), e);
        }
    }

    public byte[] exportMarkdown(String sessionId, String historyId) {
        return historyRepository.findByIdAndSessionId(historyId, sessionId)
                .map(e -> e.getMarkdown().getBytes(StandardCharsets.UTF_8))
                .orElseThrow(() -> new IllegalArgumentException("历史记录不存在"));
    }

    private String markdownToSimpleHtml(String markdown) {
        String escaped = markdown
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        StringBuilder html = new StringBuilder();
        for (String line : escaped.split("\n")) {
            if (line.startsWith("### ")) {
                html.append("<h3>").append(line.substring(4)).append("</h3>");
            } else if (line.startsWith("## ")) {
                html.append("<h2>").append(line.substring(3)).append("</h2>");
            } else if (line.startsWith("# ")) {
                html.append("<h1>").append(line.substring(2)).append("</h1>");
            } else if (line.startsWith("- ")) {
                html.append("<li>").append(line.substring(2)).append("</li>");
            } else if (line.isBlank()) {
                html.append("<br/>");
            } else {
                html.append("<p>").append(line).append("</p>");
            }
        }
        return html.toString();
    }
}
