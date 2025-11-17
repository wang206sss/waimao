package com.instrument.service.impl;

import com.instrument.entity.AntiCounterfeit;
import com.instrument.repository.AntiCounterfeitRepository;
import com.instrument.service.AntiCounterfeitService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AntiCounterfeitServiceImpl implements AntiCounterfeitService {

    private final AntiCounterfeitRepository antiCounterfeitRepository;

    @Override
    public Page<AntiCounterfeit> findWithFilters(Map<String, Object> params, Pageable pageable) {
        // 为了解决ERR_INCOMPLETE_CHUNKED_ENCODING错误，避免加载所有数据到内存
        // 创建基础的Example查询
        AntiCounterfeit probe = new AntiCounterfeit();
        ExampleMatcher matcher = ExampleMatcher.matchingAll()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        // 安全地设置基本查询条件（只处理字符串类型参数）
        try {
            if (params.containsKey("code") && params.get("code") != null) {
                probe.setCode(String.valueOf(params.get("code")));
            }
            if (params.containsKey("productName") && params.get("productName") != null) {
                probe.setProductName(String.valueOf(params.get("productName")));
            }
            if (params.containsKey("brand") && params.get("brand") != null) {
                probe.setBrand(String.valueOf(params.get("brand")));
            }
        } catch (Exception e) {
            // 如果参数转换出错，记录日志但不抛出异常，继续执行基本查询
        }

        Example<AntiCounterfeit> example = Example.of(probe, matcher);
        
        // 先进行基本的分页查询
        Page<AntiCounterfeit> pageResult = antiCounterfeitRepository.findAll(example, pageable);
        
        // 检查是否有查询次数范围过滤条件
        Integer minQueries = null;
        Integer maxQueries = null;
        
        // 尝试解析minQueries参数
        if (params.containsKey("minQueries") && params.get("minQueries") != null) {
            try {
                minQueries = Integer.parseInt(String.valueOf(params.get("minQueries")));
            } catch (NumberFormatException e) {
                // 解析失败，保持null
            }
        }
        
        // 尝试解析maxQueries参数
        if (params.containsKey("maxQueries") && params.get("maxQueries") != null) {
            try {
                maxQueries = Integer.parseInt(String.valueOf(params.get("maxQueries")));
            } catch (NumberFormatException e) {
                // 解析失败，保持null
            }
        }
        
        // 如果没有有效的范围过滤条件，直接返回分页结果
        if (minQueries == null && maxQueries == null) {
            return pageResult;
        }
        
        // 使用final变量供lambda表达式使用
        final Integer finalMin = (minQueries != null) ? minQueries : 0;
        final Integer finalMax = (maxQueries != null) ? maxQueries : Integer.MAX_VALUE;
        
        // 在当前页的数据上进行过滤
        List<AntiCounterfeit> filteredContent = new ArrayList<>();
        for (AntiCounterfeit item : pageResult.getContent()) {
            Integer queryCount = item.getQueryCount();
            if (queryCount != null && queryCount >= finalMin && queryCount <= finalMax) {
                filteredContent.add(item);
            }
        }
        
        // 返回过滤后的结果
        return new org.springframework.data.domain.PageImpl<>(filteredContent, pageable, pageResult.getTotalElements());
    }

    @Override
    public AntiCounterfeit findById(Long id) {
        return antiCounterfeitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid anti-counterfeit ID: " + id));
    }

    @Override
    @Transactional
    public AntiCounterfeit save(AntiCounterfeit antiCounterfeit) {
        // 检查防伪号是否已存在（新增时）
        if (antiCounterfeit.getId() == null && antiCounterfeitRepository.existsByCode(antiCounterfeit.getCode())) {
            throw new IllegalArgumentException("防伪号已存在: " + antiCounterfeit.getCode());
        }
        return antiCounterfeitRepository.save(antiCounterfeit);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!antiCounterfeitRepository.existsById(id)) {
            throw new IllegalArgumentException("防伪数据不存在: ID = " + id);
        }
        antiCounterfeitRepository.deleteById(id);
    }

    @Override
    public long getTodayQueryCount() {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return antiCounterfeitRepository.countByQueryCountGreaterThanAndCreateTimeAfter(0, startOfDay);
    }

    @Override
    public long getAbnormalItemCount() {
        return antiCounterfeitRepository.countByStatus(AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL);
    }

    @Override
    public void exportData(HttpServletResponse response, Map<String, Object> params) throws IOException {
        // 查询所有符合条件的数据
        List<AntiCounterfeit> dataList = antiCounterfeitRepository.findAll();

        // 创建Excel工作簿
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("防伪数据");
            int rowNum = 0;

            // 创建表头
            Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"数据ID", "创建时间", "防伪号", "产品名称", "姓名", "品牌", "查询次数", "状态", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置表头样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            for (AntiCounterfeit item : dataList) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(item.getId() != null ? item.getId() : 0);
                row.createCell(1).setCellValue(item.getCreateTime() != null ? item.getCreateTime().toString() : "");
                row.createCell(2).setCellValue(item.getCode());
                row.createCell(3).setCellValue(item.getProductName());
                row.createCell(4).setCellValue(item.getUsername() != null ? item.getUsername() : "");
                row.createCell(5).setCellValue(item.getBrand());
                row.createCell(6).setCellValue(item.getQueryCount() != null ? item.getQueryCount() : 0);
                row.createCell(7).setCellValue(item.getStatus() != null ? item.getStatus().getDisplayName() : "");
                row.createCell(8).setCellValue(item.getRemarks() != null ? item.getRemarks() : "");
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" +
                    URLEncoder.encode("防伪数据_" + LocalDate.now() + ".xlsx", "UTF-8") + "\"");

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            }
        }
    }

    @Override
    @Transactional
    public int importData(MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls")) {
            throw new IllegalArgumentException("请上传Excel文件");
        }

        int importedCount = 0;

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Excel文件中没有工作表");
            }

            // 从第二行开始读取数据（第一行为表头）
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

                // 验证关键列是否有数据
                Cell codeCell = row.getCell(2);
                Cell productNameCell = row.getCell(3);
                if (codeCell == null || productNameCell == null) continue;

                String code = getCellValue(codeCell);
                String productName = getCellValue(productNameCell);
                if (code.isEmpty() || productName.isEmpty()) continue;

                // 创建实体对象
                AntiCounterfeit item = new AntiCounterfeit();
                item.setCode(code);
                item.setProductName(productName);
                item.setUsername(getCellValue(row.getCell(4)));
                item.setBrand(getCellValue(row.getCell(5)));
                item.setQueryCount(parseIntCellValue(row.getCell(6)));
                item.setRemarks(getCellValue(row.getCell(8)));

                // 设置状态
                String statusValue = getCellValue(row.getCell(7));
                if (statusValue.contains("异常")) {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL);
                } else if (statusValue.contains("关注")) {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.WARNING);
                } else {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.NORMAL);
                }

                // 保存数据（如果防伪号不存在）
                if (!antiCounterfeitRepository.existsByCode(code)) {
                    antiCounterfeitRepository.save(item);
                    importedCount++;
                }
            }
        }

        return importedCount;
    }

    // 辅助方法：获取单元格值
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    // 辅助方法：解析整数单元格值
    private Integer parseIntCellValue(Cell cell) {
        if (cell == null) return 0;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (int) cell.getNumericCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                return Integer.parseInt(cell.getStringCellValue().trim());
            }
        } catch (NumberFormatException e) {
            // 忽略格式错误，默认为0
        }
        return 0;
    }
}