package com.dailyflow.boot.excel;

import com.dailyflow.api.dto.ExcelBatchOptions;
import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.boot.service.ReportGenerationService;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ExcelBatchService {

    private static final Logger log = LoggerFactory.getLogger(ExcelBatchService.class);
    private static final int MAX_ROWS = 200;

    private static final Map<String, String> HEADER_ALIASES = Map.ofEntries(
            Map.entry("关键词", "keywords"),
            Map.entry("keyword", "keywords"),
            Map.entry("keywords", "keywords"),
            Map.entry("角色", "role"),
            Map.entry("role", "role"),
            Map.entry("类型", "reportType"),
            Map.entry("汇报类型", "reportType"),
            Map.entry("reporttype", "reportType"),
            Map.entry("语气", "tone"),
            Map.entry("tone", "tone"),
            Map.entry("风格", "style"),
            Map.entry("style", "style"),
            Map.entry("生成内容", "output"),
            Map.entry("日报内容", "output"),
            Map.entry("周报内容", "output"),
            Map.entry("输出", "output"),
            Map.entry("output", "output"),
            Map.entry("姓名", "name"),
            Map.entry("name", "name"),
            Map.entry("备注", "remark"),
            Map.entry("remark", "remark")
    );

    private final ReportGenerationService reportGenerationService;

    public ExcelBatchService(ReportGenerationService reportGenerationService) {
        this.reportGenerationService = reportGenerationService;
    }

    public byte[] createTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("日报批量");
            Row header = sheet.createRow(0);
            String[] headers = {"姓名", "角色", "汇报类型", "关键词", "语气", "风格", "生成内容", "备注"};
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 18 * 256);
            }
            sheet.setColumnWidth(3, 32 * 256);
            sheet.setColumnWidth(6, 48 * 256);

            Row sample = sheet.createRow(1);
            sample.createCell(0).setCellValue("张三");
            sample.createCell(1).setCellValue("RD");
            sample.createCell(2).setCellValue("DAILY");
            sample.createCell(3).setCellValue("修复支付bug，联调订单接口");
            sample.createCell(4).setCellValue("OBJECTIVE");
            sample.createCell(5).setCellValue("NEUTRAL");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] processAndExport(MultipartFile file, ExcelBatchOptions options, String sessionId) throws IOException {
        try (InputStream in = file.getInputStream(); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                throw new IllegalArgumentException("Excel 文件中没有工作表");
            }
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel 缺少表头行");
            }
            ExcelColumnMapping mapping = resolveColumns(headerRow, sheet);
            int processed = 0;
            for (int rowIdx = 1; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
                if (processed >= MAX_ROWS) {
                    log.warn("已达到最大处理行数 {}", MAX_ROWS);
                    break;
                }
                Row row = sheet.getRow(rowIdx);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }
                String keywordsRaw = cellString(row.getCell(mapping.keywordCol()));
                if (!StringUtils.hasText(keywordsRaw)) {
                    continue;
                }
                GenerateReportRequest request = buildRequest(row, mapping, keywordsRaw, options);
                var response = reportGenerationService.generate(request, false, sessionId);
                Cell outputCell = getOrCreateCell(row, mapping.outputCol());
                outputCell.setCellValue(response.plainText());
                processed++;
            }
            if (processed == 0) {
                throw new IllegalArgumentException("未找到可处理的数据行（请填写「关键词」列）");
            }
            log.info("Excel batch processed {} rows", processed);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private GenerateReportRequest buildRequest(
            Row row, ExcelColumnMapping mapping, String keywordsRaw, ExcelBatchOptions options) {
        List<String> keywords = parseKeywords(keywordsRaw);
        RoleType role = parseEnum(cellString(row.getCell(mapping.roleCol())), RoleType.class, options.defaultRole());
        ReportType reportType = parseEnum(
                cellString(row.getCell(mapping.reportTypeCol())), ReportType.class, options.defaultReportType());
        ToneType tone = parseEnum(cellString(row.getCell(mapping.toneCol())), ToneType.class, options.defaultTone());
        StyleType style = parseEnum(cellString(row.getCell(mapping.styleCol())), StyleType.class, options.defaultStyle());
        return new GenerateReportRequest(role, reportType, keywords, tone, style, options.defaultBusyLevel(), options.defaultEngine());
    }

    private ExcelColumnMapping resolveColumns(Row headerRow, Sheet sheet) {
        int keywordCol = -1;
        int outputCol = -1;
        int roleCol = -1;
        int reportTypeCol = -1;
        int toneCol = -1;
        int styleCol = -1;
        int lastCol = headerRow.getLastCellNum() > 0 ? headerRow.getLastCellNum() - 1 : 0;

        for (int c = 0; c <= lastCol; c++) {
            String header = normalizeHeader(cellString(headerRow.getCell(c)));
            String field = HEADER_ALIASES.get(header);
            if (field == null) {
                continue;
            }
            switch (field) {
                case "keywords" -> keywordCol = c;
                case "output" -> outputCol = c;
                case "role" -> roleCol = c;
                case "reportType" -> reportTypeCol = c;
                case "tone" -> toneCol = c;
                case "style" -> styleCol = c;
                default -> { }
            }
        }
        if (keywordCol < 0) {
            throw new IllegalArgumentException("未找到「关键词」列，请使用模板或确保表头包含「关键词」");
        }
        boolean outputCreated = false;
        if (outputCol < 0) {
            outputCol = lastCol + 1;
            Cell headerCell = headerRow.createCell(outputCol);
            headerCell.setCellValue("生成内容");
            sheet.setColumnWidth(outputCol, 48 * 256);
            outputCreated = true;
        }
        return new ExcelColumnMapping(keywordCol, outputCol, roleCol, reportTypeCol, toneCol, styleCol, outputCreated);
    }

    private static List<String> parseKeywords(String raw) {
        List<String> list = new ArrayList<>();
        for (String part : raw.split("[,，;；\\n]")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
        if (list.isEmpty()) {
            throw new IllegalArgumentException("关键词不能为空");
        }
        return list.stream().limit(10).toList();
    }

    private static <E extends Enum<E>> E parseEnum(String value, Class<E> type, E defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    private static String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        return header.trim().toLowerCase(Locale.ROOT);
    }

    private static String cellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double num = cell.getNumericCellValue();
                if (num == Math.floor(num)) {
                    yield String.valueOf((long) num);
                }
                yield String.valueOf(num);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private static boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            if (StringUtils.hasText(cellString(row.getCell(c)))) {
                return false;
            }
        }
        return true;
    }

    private static Cell getOrCreateCell(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) {
            cell = row.createCell(col);
        }
        return cell;
    }
}
