package com.example.budget.service.budget;

import com.example.budget.entity.budget.BudgetItem;
import com.example.budget.entity.budget.BudgetTemplateRel;
import com.example.budget.entity.template.Template;
import com.example.budget.mapper.budget.BudgetItemMapper;
import com.example.budget.mapper.budget.BudgetTemplateRelMapper;
import com.example.budget.mapper.template.TemplateMapper;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;


@Service
public class BudgetServiceImpl implements BudgetService {

    private static final Logger logger = LoggerFactory.getLogger(BudgetServiceImpl.class);

    @Autowired
    private BudgetItemMapper budgetItemMapper;

    @Autowired
    private BudgetTemplateRelMapper budgetTemplateRelMapper;

    @Autowired
    private TemplateMapper templateMapper;

    private static final List<String> FIELD_ORDER = Arrays.asList(
            "code", "name", "deptCode", "deptName", "budgetYear",
            "budgetMonth", "itemCategory", "amount", "currency", "description", "status"
    );

    @Override
    public List<BudgetItem> getBudgetItemsByPage(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? (Integer) params.get("pageNum") : 1;
        int pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : 10;
        params.put("offset", (pageNum - 1) * pageSize);
        params.put("size", pageSize);
        return budgetItemMapper.findByPage(params);
    }

    @Override
    public int getBudgetCount(Map<String, Object> params) {
        return budgetItemMapper.count(params);
    }

    @Override
    public BudgetItem getBudgetById(Long id) {
        return budgetItemMapper.findById(id);
    }

    @Override
    public BudgetItem getBudgetByCode(String code) {
        return budgetItemMapper.findByCode(code);
    }

    @Override
    @Transactional
    public BudgetItem createBudget(BudgetItem budgetItem) {
        if (budgetItemMapper.existsByCode(budgetItem.getCode())) {
            throw new RuntimeException("预算编码已存在");
        }

        if (budgetItem.getStatus() == null) {
            budgetItem.setStatus(1);
        }

        budgetItemMapper.insert(budgetItem);
        return budgetItem;
    }

    @Override
    @Transactional
    public BudgetItem updateBudget(BudgetItem budgetItem) {
        BudgetItem existing = budgetItemMapper.findById(budgetItem.getId());
        if (existing == null) {
            throw new RuntimeException("预算不存在");
        }

        if (budgetItemMapper.existsByCodeAndIdNot(budgetItem.getCode(), budgetItem.getId())) {
            throw new RuntimeException("预算编码已存在");
        }

        budgetItemMapper.update(budgetItem);
        return budgetItem;
    }

    @Override
    @Transactional
    public void deleteBudget(Long id) {
        BudgetItem budget = budgetItemMapper.findById(id);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        budgetItemMapper.deleteById(id);
    }

    @Override
    @Transactional
    public BudgetItem updateBudgetStatus(Long id, Integer status) {
        BudgetItem budget = budgetItemMapper.findById(id);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        budget.setStatus(status);
        budgetItemMapper.update(budget);
        return budget;
    }

    @Override
    @Transactional
    public void associateTemplate(String functionCode, String functionName, String templateCode) {
        Template template = templateMapper.findByCode(templateCode);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        if (budgetTemplateRelMapper.existsByFunctionCode(functionCode)) {
            budgetTemplateRelMapper.updateByFunctionCode(functionCode, functionName, templateCode);
        } else {
            BudgetTemplateRel rel = new BudgetTemplateRel();
            rel.setFunctionCode(functionCode);
            rel.setFunctionName(functionName);
            rel.setTemplateCode(templateCode);
            budgetTemplateRelMapper.insert(rel);
        }
    }

    @Override
    public BudgetTemplateRel getAssociatedTemplate(String functionCode) {
        return budgetTemplateRelMapper.findByFunctionCode(functionCode);
    }

    @Override
    public void exportToExcel(Long budgetId, HttpServletResponse response) {
        BudgetItem budget = budgetItemMapper.findById(budgetId);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }

        String functionCode = "BUDGET_CREATE";
        BudgetTemplateRel rel = getAssociatedTemplate(functionCode);
        if (rel == null) {
            throw new RuntimeException("未关联模板，请先选择模板");
        }

        String templateCode = rel.getTemplateCode();
        Template template = templateMapper.findByCode(templateCode);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        String templatePath = template.getFilePath();
        File templateFile = new File(templatePath);

        if (!templateFile.exists()) {
            throw new RuntimeException("模板文件不存在");
        }

        String originalFileName = template.getFileName();
        String fileExtension = getFileExtension(originalFileName);

        try {
            File inputFile = File.createTempFile("budget_export_in_", "." + fileExtension);
            File outputFile = File.createTempFile("budget_export_out_", "." + fileExtension);
            Files.copy(templateFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            FileInputStream fis = new FileInputStream(inputFile);
            XSSFWorkbook workbook = new XSSFWorkbook(fis);
            fis.close();

            Sheet sheet = workbook.getSheetAt(0);

            int headerRowIndex = 0;
            int maxNonEmptyCells = 0;
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    int nonEmptyCount = 0;
                    for (int j = 0; j < row.getLastCellNum(); j++) {
                        Cell cell = row.getCell(j);
                        String cellValue = getCellStringValue(cell);
                        if (cellValue != null && !cellValue.trim().isEmpty()) {
                            nonEmptyCount++;
                        }
                    }
                    if (nonEmptyCount > maxNonEmptyCells) {
                        maxNonEmptyCells = nonEmptyCount;
                        headerRowIndex = i;
                    }
                }
            }

            int dataStartRowIndex = headerRowIndex + 1;

            Map<String, Integer> headerMapping = buildHeaderMapping(sheet.getRow(headerRowIndex));

            Row dataRow = sheet.createRow(dataStartRowIndex);
            fillDataRow(dataRow, budget, headerMapping);

            FileOutputStream fos = new FileOutputStream(outputFile);
            workbook.write(fos);
            fos.close();
            workbook.close();

            String exportFileName;
            if ("xlsm".equalsIgnoreCase(fileExtension)) {
                exportFileName = "预算导出_" + budget.getCode() + "_" + System.currentTimeMillis() + ".xlsm";
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.macroEnabled.main+xml");
            } else {
                exportFileName = "预算导出_" + budget.getCode() + "_" + System.currentTimeMillis() + ".xlsx";
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            }

            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(exportFileName, "UTF-8"));
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            BufferedInputStream bis = new BufferedInputStream(new FileInputStream(outputFile));
            BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            bos.flush();
            bis.close();
            bos.close();
            
            inputFile.delete();
            outputFile.delete();

        } catch (IOException e) {
            logger.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    private int findHeaderRow(Sheet sheet) {
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = getCellStringValue(cell);
                    if (cellValue != null && (cellValue.contains("预算") || cellValue.contains("名称") || cellValue.contains("金额"))) {
                        return i;
                    }
                }
            }
        }
        return 0;
    }

    private int findFirstEmptyRow(Sheet sheet, int startRow) {
        for (int i = startRow; i <= sheet.getLastRowNum() + 1; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                return i;
            }
            boolean isEmpty = true;
            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j);
                if (cell != null && cell.getCellType() != CellType.BLANK) {
                    String value = getCellStringValue(cell);
                    if (value != null && !value.trim().isEmpty()) {
                        isEmpty = false;
                        break;
                    }
                }
            }
            if (isEmpty) {
                return i;
            }
        }
        return sheet.getLastRowNum() + 1;
    }

    private Map<String, Integer> buildHeaderMapping(Row headerRow) {
        Map<String, Integer> mapping = new HashMap<>();
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            String header = getCellStringValue(cell);
            if (header != null) {
                header = header.trim();
                String fieldName = mapHeaderToField(header);
                if (fieldName != null) {
                    mapping.put(fieldName, i);
                }
            }
        }
        return mapping;
    }

    private String mapHeaderToField(String header) {
        if (header == null) return null;
        String lowerHeader = header.toLowerCase();
        if (lowerHeader.contains("编码") || lowerHeader.contains("code")) return "code";
        if (lowerHeader.contains("名称") || lowerHeader.contains("name")) return "name";
        if (lowerHeader.contains("部门编码") || lowerHeader.contains("deptcode")) return "deptCode";
        if (lowerHeader.contains("部门名称") || lowerHeader.contains("deptname")) return "deptName";
        if (lowerHeader.contains("预算年度") || lowerHeader.contains("year")) return "budgetYear";
        if (lowerHeader.contains("预算月份") || lowerHeader.contains("month")) return "budgetMonth";
        if (lowerHeader.contains("类别") || lowerHeader.contains("category")) return "itemCategory";
        if (lowerHeader.contains("金额") || lowerHeader.contains("amount")) return "amount";
        if (lowerHeader.contains("币种") || lowerHeader.contains("currency")) return "currency";
        if (lowerHeader.contains("描述") || lowerHeader.contains("description")) return "description";
        if (lowerHeader.contains("状态") || lowerHeader.contains("status")) return "status";
        return null;
    }

    private void fillDataRow(Row row, BudgetItem budget, Map<String, Integer> headerMapping) {
        if (headerMapping.isEmpty()) {
            fillDataRowByColumnOrder(row, budget);
        } else {
            for (String fieldName : FIELD_ORDER) {
                Integer colIndex = headerMapping.get(fieldName);
                if (colIndex != null) {
                    Cell cell = row.createCell(colIndex);
                    Object value = getFieldValue(budget, fieldName);
                    setCellValue(cell, value);
                }
            }
        }
    }
    
    private void fillDataRowByColumnOrder(Row row, BudgetItem budget) {
        Object[] values = {
            budget.getCode(),
            budget.getName(),
            budget.getDeptCode(),
            budget.getDeptName(),
            budget.getBudgetYear(),
            budget.getBudgetMonth(),
            budget.getItemCategory(),
            budget.getAmount(),
            budget.getCurrency(),
            budget.getDescription(),
            getStatusText(budget.getStatus())
        };
        
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            setCellValue(cell, values[i]);
        }
    }

    private Object getFieldValue(BudgetItem budget, String fieldName) {
        switch (fieldName) {
            case "code": return budget.getCode();
            case "name": return budget.getName();
            case "deptCode": return budget.getDeptCode();
            case "deptName": return budget.getDeptName();
            case "budgetYear": return budget.getBudgetYear();
            case "budgetMonth": return budget.getBudgetMonth();
            case "itemCategory": return budget.getItemCategory();
            case "amount": return budget.getAmount();
            case "currency": return budget.getCurrency();
            case "description": return budget.getDescription();
            case "status": return getStatusText(budget.getStatus());
            default: return null;
        }
    }

    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof BigDecimal) {
            cell.setCellValue(((BigDecimal) value).doubleValue());
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BLANK:
                return "";
            default:
                return null;
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "xlsx";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "草稿";
            case 2: return "提交审核";
            case 3: return "审核通过";
            case 4: return "审核驳回";
            default: return "未知";
        }
    }

    @Override
    public void exportAllToExcel(Map<String, Object> params, HttpServletResponse response) {
        String functionCode = "BUDGET_CREATE";
        BudgetTemplateRel rel = getAssociatedTemplate(functionCode);
        if (rel == null) {
            throw new RuntimeException("未关联模板，请先选择模板");
        }

        String templateCode = rel.getTemplateCode();
        Template template = templateMapper.findByCode(templateCode);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        String templatePath = template.getFilePath();
        File templateFile = new File(templatePath);

        if (!templateFile.exists()) {
            throw new RuntimeException("模板文件不存在");
        }

        String originalFileName = template.getFileName();
        String fileExtension = getFileExtension(originalFileName);

        try {
            File inputFile = File.createTempFile("budget_export_in_", "." + fileExtension);
            File outputFile = File.createTempFile("budget_export_out_", "." + fileExtension);
            Files.copy(templateFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            FileInputStream fis = new FileInputStream(inputFile);
            XSSFWorkbook workbook = new XSSFWorkbook(fis);
            fis.close();

            Sheet sheet = workbook.getSheetAt(0);

            int headerRowIndex = 0;
            int maxNonEmptyCells = 0;
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    int nonEmptyCount = 0;
                    for (int j = 0; j < row.getLastCellNum(); j++) {
                        Cell cell = row.getCell(j);
                        String cellValue = getCellStringValue(cell);
                        if (cellValue != null && !cellValue.trim().isEmpty()) {
                            nonEmptyCount++;
                        }
                    }
                    if (nonEmptyCount > maxNonEmptyCells) {
                        maxNonEmptyCells = nonEmptyCount;
                        headerRowIndex = i;
                    }
                }
            }

            int dataStartRowIndex = headerRowIndex + 1;

            Map<String, Integer> headerMapping = buildHeaderMapping(sheet.getRow(headerRowIndex));

            List<BudgetItem> budgets = budgetItemMapper.findAllByParams(params);

            int currentRowIndex = dataStartRowIndex;
            for (BudgetItem budget : budgets) {
                Row dataRow = sheet.createRow(currentRowIndex++);
                fillDataRow(dataRow, budget, headerMapping);
            }

            FileOutputStream fos = new FileOutputStream(outputFile);
            workbook.write(fos);
            fos.close();
            workbook.close();

            String exportFileName;
            if ("xlsm".equalsIgnoreCase(fileExtension)) {
                exportFileName = "预算批量导出_" + System.currentTimeMillis() + ".xlsm";
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.macroEnabled.main+xml");
            } else {
                exportFileName = "预算批量导出_" + System.currentTimeMillis() + ".xlsx";
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            }

            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(exportFileName, "UTF-8"));
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            BufferedInputStream bis = new BufferedInputStream(new FileInputStream(outputFile));
            BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            bos.flush();
            bis.close();
            bos.close();
            
            inputFile.delete();
            outputFile.delete();

        } catch (IOException e) {
            logger.error("批量导出Excel失败", e);
            throw new RuntimeException("批量导出Excel失败: " + e.getMessage());
        }
    }
}
