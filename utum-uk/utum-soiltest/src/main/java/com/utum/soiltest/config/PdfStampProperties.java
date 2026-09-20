package com.utum.soiltest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PDF导出签章配置。
 * 坐标单位为PDF point，按页面左上角直观配置：top表示距页面顶部距离。
 */
@Component
@ConfigurationProperties(prefix = "office.pdf.stamp")
public class PdfStampProperties {

    private boolean enabled = true;

    /**
     * 是否打印MA/CMA章。
     * 当前成果PDF默认只打印检验检测专用章，因此默认关闭。
     */
    private boolean maEnabled = false;

    /**
     * 是否打印检验检测专用章。
     */
    private boolean inspectionEnabled = true;

    /**
     * first: 只盖首页；all: 每页都盖。
     */
    private String pageMode = "all";

    /**
     * 签章整体透明度，取值0-1。
     */
    private float opacity = 0.8f;

    /**
     * 随机逆时针旋转角度下限。
     */
    private float rotateMinDegree = 0f;

    /**
     * 随机逆时针旋转角度上限。
     */
    private float rotateMaxDegree = 10f;

    private Map<String, StampLayout> layouts = new HashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isMaEnabled() {
        return maEnabled;
    }

    public void setMaEnabled(boolean maEnabled) {
        this.maEnabled = maEnabled;
    }

    public boolean isInspectionEnabled() {
        return inspectionEnabled;
    }

    public void setInspectionEnabled(boolean inspectionEnabled) {
        this.inspectionEnabled = inspectionEnabled;
    }

    public String getPageMode() {
        return pageMode;
    }

    public void setPageMode(String pageMode) {
        this.pageMode = pageMode;
    }

    public float getOpacity() {
        return opacity;
    }

    public void setOpacity(float opacity) {
        this.opacity = opacity;
    }

    public float getRotateMinDegree() {
        return rotateMinDegree;
    }

    public void setRotateMinDegree(float rotateMinDegree) {
        this.rotateMinDegree = rotateMinDegree;
    }

    public float getRotateMaxDegree() {
        return rotateMaxDegree;
    }

    public void setRotateMaxDegree(float rotateMaxDegree) {
        this.rotateMaxDegree = rotateMaxDegree;
    }

    public Map<String, StampLayout> getLayouts() {
        return layouts;
    }

    public void setLayouts(Map<String, StampLayout> layouts) {
        this.layouts = layouts;
    }

    public StampLayout getLayout(String layoutKey) {
        if (layoutKey == null || layouts == null) {
            return null;
        }
        return layouts.get(layoutKey);
    }

    public static class StampLayout {
        private StampPosition ma;
        private StampPosition inspection;

        public StampPosition getMa() {
            return ma;
        }

        public void setMa(StampPosition ma) {
            this.ma = ma;
        }

        public StampPosition getInspection() {
            return inspection;
        }

        public void setInspection(StampPosition inspection) {
            this.inspection = inspection;
        }
    }

    public static class StampPosition {
        private boolean enabled = true;
        private Float pdfLeft;
        private Float pdfRight;
        private Float pdfTop;
        private Float pdfBottom;
        private Float pdfWidth;
        private Float pdfHeight;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Float getPdfLeft() {
            return pdfLeft;
        }

        public void setPdfLeft(Float pdfLeft) {
            this.pdfLeft = pdfLeft;
        }

        public Float getPdfRight() {
            return pdfRight;
        }

        public void setPdfRight(Float pdfRight) {
            this.pdfRight = pdfRight;
        }

        public Float getPdfTop() {
            return pdfTop;
        }

        public void setPdfTop(Float pdfTop) {
            this.pdfTop = pdfTop;
        }

        public Float getPdfBottom() {
            return pdfBottom;
        }

        public void setPdfBottom(Float pdfBottom) {
            this.pdfBottom = pdfBottom;
        }

        public Float getPdfWidth() {
            return pdfWidth;
        }

        public void setPdfWidth(Float pdfWidth) {
            this.pdfWidth = pdfWidth;
        }

        public Float getPdfHeight() {
            return pdfHeight;
        }

        public void setPdfHeight(Float pdfHeight) {
            this.pdfHeight = pdfHeight;
        }
    }
}
