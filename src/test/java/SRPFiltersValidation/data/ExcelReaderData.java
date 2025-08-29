package SRPFiltersValidation.data;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import ConstantsGeneric.ConstantsGenericData;

public class ExcelReaderData {

	public static List<Map<String, Object>> extractQueryParamsWithExpectedValues(String filePath) {
        List<Map<String, Object>> allQueryParams = new ArrayList<>();

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(file)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row currentRow = sheet.getRow(rowIndex);
                if (currentRow == null) continue;

                Map<String, String> queryParams = new HashMap<>();
                Map<String, Object> rowData = new HashMap<>();

                for (int cellIndex = 0; cellIndex < headerRow.getLastCellNum(); cellIndex++) {
                    Cell headerCell = headerRow.getCell(cellIndex);
                    Cell valueCell = currentRow.getCell(cellIndex);

                    if (headerCell == null || valueCell == null) continue;

                    headerCell.setCellType(CellType.STRING);
                    valueCell.setCellType(CellType.STRING);

                    String key = headerCell.getStringCellValue().replace("\"", "").trim();
                    String value = valueCell.getStringCellValue().replace("\"", "").trim();

                    if (!value.isEmpty()) {
                        queryParams.put(key, value);

                        // Expected fields
                        if (key.equalsIgnoreCase("city")) {
                            rowData.put("expected_ct", value);
                        } else if (key.equalsIgnoreCase("localityName")) {
                            rowData.put("expected_lt", value);
                        } else if (key.equalsIgnoreCase("category")) {
                            rowData.put("expected_cg", value.equalsIgnoreCase("S") ? "b" : "r");
                        } else if (key.equalsIgnoreCase("inputListings")) {
                            rowData.put("expected_pp", value);
                        }else if (key.equalsIgnoreCase("ac")) {
                            rowData.put("expected_ac", value);
                        }
                        else if (key.equals("propertyType")) {
                            rowData.put("expected_propertyType", value);
                        }
                        else if (key.equals("furnished")) {
                            rowData.put("expected_furnished", value);
                        }
                        else if (key.equals("bedrooms")) {
                            rowData.put("expected_bedrooms", value);
                        }
                        
                    }
                }

                if (!queryParams.isEmpty()) {
                    rowData.put("queryParams", queryParams);
                    allQueryParams.add(rowData);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return allQueryParams;
    }

}
