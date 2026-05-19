package com.uniora.shared_library.utils;

import com.uniora.shared_library.utils.common.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Component
public class ExcelUtil {

    public static <C, T> byte[] generateExcel(List<C> data, String sheetName, Class<T> clazz) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            SXSSFSheet sheet = workbook.createSheet(sheetName);

            // Header Row
            Field[] fields = clazz.getDeclaredFields();
            Row headerRow = sheet.createRow(0);

            // S.N. column
            Cell snHeader = headerRow.createCell(0);
            snHeader.setCellValue("S.N.");

            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                Cell cell = headerRow.createCell(i + 1);
                cell.setCellValue(StringUtils.toTitleSpaced(fields[i].getName()));
            }

            // Data Rows
            for (int rowNum = 1; rowNum <= data.size(); rowNum++) {
                Row row = sheet.createRow(rowNum);
                row.createCell(0).setCellValue(rowNum);

                T item = (T) data.get(rowNum - 1);
                for (int colNum = 0; colNum < fields.length; colNum++) {
                    Field field = fields[colNum];
                    field.setAccessible(true);
                    Object value = field.get(item);

                    Cell cell = row.createCell(colNum + 1);
                    setCellValue(cell, value);
                }

                if (rowNum % 500 == 0) sheet.flushRows(500);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IOException("Failed to generate Excel file", e);
        }
    }

    private static void setCellValue(Cell cell, Object value) {
        switch (value) {
            case null -> cell.setCellValue("");
            case Number number -> cell.setCellValue(number.doubleValue());
            case Boolean b -> cell.setCellValue(b);
            case Date date -> cell.setCellValue(date);
            case LocalDateTime ldt -> {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                cell.setCellValue(ldt.format(fmt));
            }
            default -> cell.setCellValue(value.toString());
        }
    }
}

