package com.utum.soiltest.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 成果表结构化预览数据。
 *
 * 数值使用工作簿最终显示文本，保证与导出的成果表公式和数字格式一致。
 */
@Data
public class ReportDataPreview {

    private String businessType;
    private String title;
    private List<Field> headerFields = new ArrayList<>();
    private List<Section> sections = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Field {
        private String label;
        private String value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Section {
        private String title;
        private List<String> columns = new ArrayList<>();
        private List<Row> rows = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Row {
        private String group;
        private String label;
        private List<String> values = new ArrayList<>();
        private boolean total;
    }
}
