package com.saucedemo.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ExcelUtils — Utility class for reading test data from Excel (.xlsx) files.
 *
 * <p>Built on top of Apache POI. Provides methods to read Excel data
 * at different levels of granularity — single cells, full rows, or entire sheets.
 *
 * <p>All methods are static — this class is never instantiated.
 *
 * <p><b>Excel structure expected:</b>
 * <ul>
 *   <li>Row 0 — header row (column names)</li>
 *   <li>Row 1 onwards — data rows</li>
 * </ul>
 *
 * <p><b>Note:</b> JUnit 5 {@code Arguments} conversion is handled separately
 * in {@code src/test/java} — keeping this class free of test dependencies.
 *
 */
public class ExcelUtils {

    /**
     * Private constructor — prevents instantiation.
     * All methods are static; this class is a utility holder only.
     */
    private ExcelUtils() {}

    // ── Private Helpers ────────────────────────────────────────────────────────

    /**
     * Opens the Excel file at the given path and returns an {@link XSSFWorkbook}.
     *
     * <p>Called internally before any sheet-level operation.
     *
     * @param filePath absolute or relative path to the .xlsx file
     * @return an {@link XSSFWorkbook} representing the opened Excel file
     * @throws RuntimeException if the file cannot be found or opened
     */
    private static XSSFWorkbook getWorkbook(String filePath) {
        try {
            FileInputStream fis = new FileInputStream(filePath);
            return new XSSFWorkbook(fis);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to open Excel file at path: " + filePath, e
            );
        }
    }

    /**
     * Retrieves a specific sheet by name from the Excel file.
     *
     * <p>Called internally by all sheet-level reading methods.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName name of the sheet to retrieve
     * @return the {@link XSSFSheet} matching the given name
     * @throws RuntimeException if the sheet name does not exist in the file
     */
    private static XSSFSheet getSheet(String filePath, String sheetName) {
        XSSFSheet sheet = getWorkbook(filePath).getSheet(sheetName);
        if (sheet == null) {
            throw new RuntimeException(
                    "Sheet '" + sheetName + "' not found in file: " + filePath
            );
        }
        return sheet;
    }

    /**
     * Reads a single cell and returns its value as a String.
     *
     * <p>Handles all Apache POI cell types:
     * <ul>
     *   <li>{@code NUMERIC} — returns integer if whole number, decimal otherwise</li>
     *   <li>{@code STRING}  — returns the string value directly</li>
     *   <li>{@code BOOLEAN} — returns "true" or "false"</li>
     *   <li>{@code FORMULA} — returns the cached formula result as string</li>
     *   <li>{@code BLANK}   — returns empty string</li>
     * </ul>
     *
     * @param cell the {@link Cell} to read
     * @return the cell value as a {@link String}, never null
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {

            case NUMERIC:
                // Check if the numeric value is actually a date
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                // Return as integer if whole number, decimal if not
                double value = cell.getNumericCellValue();
                if (value == Math.floor(value)) {
                    return String.valueOf((long) value); // e.g. 12345 not 12345.0
                }
                return String.valueOf(value);

            case STRING:
                return cell.getStringCellValue().trim();

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                return cell.getCachedFormulaResultType() == CellType.NUMERIC
                        ? String.valueOf((long) cell.getNumericCellValue())
                        : cell.getStringCellValue();

            case BLANK:
            default:
                return "";
        }
    }

    // ── Public Methods ─────────────────────────────────────────────────────────

    /**
     * Returns the number of data rows in the given sheet.
     *
     * <p>Excludes the header row — a sheet with a header and 5 data rows returns 5.
     *
     * <p><b>Use for:</b> knowing how many test iterations will run before
     * executing a parameterized test, or validating that test data exists.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName name of the sheet to count rows in
     * @return number of data rows excluding the header row
     */
    public static int getRowCount(String filePath, String sheetName) {
        XSSFSheet sheet = getSheet(filePath, sheetName);
        return sheet.getLastRowNum(); // zero based, header is row 0 so this = data row count
    }

    /**
     * Returns the value of a single cell as a String.
     *
     * <p>Both row and column indices are zero-based:
     * row 0 is the header, row 1 is the first data row.
     *
     * <p><b>Use for:</b> reading a specific known cell by exact position.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName name of the sheet containing the cell
     * @param rowIndex  zero-based row index (0 = header row)
     * @param colIndex  zero-based column index (0 = first column)
     * @return the cell value as a String, empty string if cell is blank
     */
    public static String getCellValue(
            String filePath, String sheetName, int rowIndex, int colIndex) {

        XSSFSheet sheet = getSheet(filePath, sheetName);
        XSSFRow row     = sheet.getRow(rowIndex);

        if (row == null) return "";

        Cell cell = row.getCell(colIndex);
        return getCellValueAsString(cell);
    }

    /**
     * Reads the entire sheet and returns all data rows as a list of maps.
     *
     * <p>Row 0 is treated as the header row — its values become the map keys.
     * Every subsequent row becomes a {@link Map} where:
     * <ul>
     *   <li>Key   = column header from row 0</li>
     *   <li>Value = cell value from that row</li>
     * </ul>
     *
     * <p><b>Example — given this sheet:</b>
     * <pre>
     *   username       | password      | expected
     *   standard_user  | secret_sauce  | success
     *   locked_user    | secret_sauce  | locked
     * </pre>
     *
     * <p><b>Returns:</b>
     * <pre>
     *   [
     *     { "username": "standard_user", "password": "secret_sauce", "expected": "success" },
     *     { "username": "locked_user",   "password": "secret_sauce", "expected": "locked"  }
     *   ]
     * </pre>
     *
     * <p><b>Use for:</b> reading all test data upfront and accessing values
     * by column name — the most flexible reading method.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName name of the sheet to read
     * @return list of maps where each map represents one data row
     */
    public static List<Map<String, String>> getSheetData(
            String filePath, String sheetName) {

        XSSFSheet sheet                 = getSheet(filePath, sheetName);
        List<Map<String, String>> data  = new ArrayList<>();

        // Row 0 is the header row — read column names first
        XSSFRow headerRow = sheet.getRow(0);
        int colCount      = headerRow.getLastCellNum();

        // Read each data row starting from row 1
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            XSSFRow currentRow         = sheet.getRow(rowIndex);
            Map<String, String> rowMap = new LinkedHashMap<>();

            // Map each cell value to its column header
            for (int colIndex = 0; colIndex < colCount; colIndex++) {
                String header = getCellValueAsString(headerRow.getCell(colIndex));
                String value  = getCellValueAsString(currentRow.getCell(colIndex));
                rowMap.put(header, value);
            }

            data.add(rowMap);
        }

        return data;
    }
}