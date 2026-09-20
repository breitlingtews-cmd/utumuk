package com.utum.transfer.domain.dto.boreholeLog;

import lombok.Data;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

@Data
public class DescriptionSkewLineInfo {

    private int x1;
    private int y1;
    private int x2;
    private int y2;
    private String description;
    private Font font;

    private int width;
    private int height;
    private int newHeight;
    private Graphics2D g2d;
    private ArrayList<String> descriptionList;

    private int wordHeight;

    private int xSkew = 5;

    private int spare;

    private int lastInfoSpare;

    /**
     * 构造函数：创建一个带有描述信息的倾斜线对象。
     *
     * @param x1          起点的 x 坐标
     * @param y1          起点的 y 坐标
     * @param x2          终点的 x 坐标
     * @param y2          终点的 y 坐标
     * @param description 线条的描述信息
     * @param font        描述信息使用的字体
     * @param g2d         用于绘制的 Graphics2D 对象
     */
    public DescriptionSkewLineInfo(int x1, int y1, int x2, int y2, String description, Font font, Graphics2D g2d) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.description = description;
        this.font = font;
        this.g2d = g2d;

        // 计算线条的宽度和高度
        this.width = Math.abs(x2 - x1) - xSkew * 2;
        this.height = Math.abs(y2 - y1);

        // 处理描述信息，准备绘制
        handleDescription();
    }

    /**
     * 处理并格式化描述信息，将其分割成多行显示。
     * 该方法不接受参数，也不返回值，但会更新类内部的描述列表（descriptionList），
     * 以及根据描述计算出的行数和高度（rowCount和textHeight），和剩余空间（spare）。
     */
    private void handleDescription() {
        // 如果描述为空，则初始化为一个空格，避免后续计算出错
        if (description == null) {
            description = " ";
        }
        // 计算描述文本的边界，用于获取文本宽度和高度
        Rectangle2D stringBounds = font.getStringBounds(description, g2d.getFontRenderContext());
        // 获取文本总宽度
        double totalWidth = stringBounds.getWidth();
        // 计算每个单词的高度，并为行高添加额外的间距
        wordHeight = (int) (stringBounds.getHeight() + 2);
        // 计算每个字符的平均宽度
        int length = description.length();
        int perWordWidth = 0;
        if (length == 0) {
            perWordWidth = 1;
        } else {
            perWordWidth = (int) (totalWidth / length + 1);
        }

        // 根据可用宽度计算每行可以容纳的单词数量
        int rowWordCount = Math.max(1, (int) (width / perWordWidth + 1));

        // 初始化存储分割后描述的列表
        ArrayList<String> list = new ArrayList<>();

        // 将描述文本按显式换行和每行可容纳的单词数量进行分割
        String[] paragraphs = description.split("\\r?\\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.length() == 0) {
                list.add(" ");
                continue;
            }
            for (int i = 0; i < paragraph.length(); i += rowWordCount) {
                if (i + rowWordCount < paragraph.length()) {
                    list.add(paragraph.substring(i, i + rowWordCount));
                } else {
                    list.add(paragraph.substring(i));
                }
            }
        }

        // 更新类成员变量，存储分割后的描述列表
        this.descriptionList = list;
        // 计算分割后的行数
        int rowCount = list.size();
        // 根据行数和行高计算总高度
        int textHeight = rowCount * wordHeight;
        // 计算剩余空间，即总高度与文本高度的差值
        spare = height - textHeight;


    }

    /**
     * 在指定位置绘制字符串序列。
     *
     * @param lastInfo 上一个绘制信息，用于处理当前绘制信息的起始位置调整。
     */
    public void drawString(DescriptionSkewLineInfo lastInfo) {
        // 初始化起始绘制位置
        int startX = x1 + 5;
        int startY = y1 + wordHeight;
        lastInfoSpare = 0;
        // 如果存在上一个绘制信息，则使用其空余空间
        if (lastInfo != null) {
            lastInfoSpare = lastInfo.getSpare();
        }
        /**
         * 1.当前空余为负  上一条空余可以弥补此条信息
         *      startY 上移 spare位置 spare更新为0
         * 2.当前spare为负 上一条spare无法弥补
         *      startY 调节 spare更新数值
         * 3.当前spare为正 上一条spare为负
         *      start 调节 spare更新数值
         */
        // 根据当前和上一条的空余空间调整绘制起点和空余空间值
        if (spare < 0) {
            // 当前空余为负，需检查上一条空余是否足以弥补
            if (spare + lastInfoSpare > 0) {
                // 上一条空余可以完全弥补当前空余
                startY += spare;
                spare = 0;
            } else {
                // 上一条空余不足以弥补当前空余，调整起始位置和空余空间
                startY -= lastInfoSpare;
                spare += lastInfoSpare;
            }
        } else {
            // 当前空余为正，但上一条空余为负，需调整起始位置以适应
            if (lastInfoSpare < 0) {
                startY -= lastInfoSpare;
                spare += lastInfoSpare;
            }
        }

        // 绘制水平倾斜线
        drawHorizontalLineWithSkew(g2d, x1, x2, y1, startY - y1 - wordHeight);

        // 遍历并绘制字符串列表
        for (int index = 0, i = startY - 2; index < descriptionList.size(); i += wordHeight, index++) {
            drawStringWithSimulatedScript(descriptionList.get(index), x1 + xSkew, i);
        }

        // 释放图形上下文资源
        g2d.dispose();
    }


    public void drawString4StratumName(DescriptionSkewLineInfo lastInfo) {
        int startX = x1 + 5;
        int startY = y1 + wordHeight;
        lastInfoSpare = 0;
        if (lastInfo != null) {
            lastInfoSpare = lastInfo.getSpare();
        }


        /**
         * 1.当前空余为负  上一条空余可以弥补此条信息
         *      startY 上移 spare位置 spare更新为0
         * 2.当前spare为负 上一条spare无法弥补
         *      startY 调节 spare更新数值
         * 3.当前spare为正 上一条spare为负
         *      start 调节 spare更新数值
         */
        if (spare < 0) {
            if (spare + lastInfoSpare > 0) {
                startY += spare;
                spare = 0;
            } else {
                startY -= lastInfoSpare;
                spare += lastInfoSpare;
            }
        } else {
            if (lastInfoSpare < 0) {
                startY -= lastInfoSpare;
                spare += lastInfoSpare;
            }
        }

        //修正地层名称 使其上下居中
        if (spare > 0 && lastInfoSpare > 0) {
            //此时会画横线
            drawHorizontalLineWithSkew(g2d, x1, x2, y1, startY - y1 - wordHeight);
            //修改此处值 会画影响 文字位置
            startY += (spare / 2);
            spare /= 2;
        } else {
            drawHorizontalLineWithSkew(g2d, x1, x2, y1, startY - y1 - wordHeight);

        }


        for (int index = 0, i = startY - 2; index < descriptionList.size(); i += wordHeight, index++) {
            drawStringWithSimulatedScript(descriptionList.get(index), x1 + xSkew, i);
        }

        g2d.dispose();
    }

    private void drawStringWithSimulatedScript(String text, int x, int baselineY) {
        if (text == null || text.isEmpty()) {
            return;
        }
        Font baseFont = font;
        Font markerFont = baseFont.deriveFont(Math.max(3.2f, baseFont.getSize2D() - 1.5f));
        int superOffset = Math.max(1, Math.round(baseFont.getSize2D() * 0.45f));
        int subOffset = Math.max(1, Math.round(baseFont.getSize2D() * 0.18f));
        int drawX = x;
        for (int i = 0; i < text.length(); i++) {
            char originalChar = text.charAt(i);
            String displayChar = normalizeScriptChar(originalChar);
            boolean superscript = isSuperscriptChar(originalChar);
            boolean subscript = isSubscriptChar(originalChar);
            Font drawFont = superscript || subscript ? markerFont : baseFont;
            g2d.setFont(drawFont);
            FontMetrics fontMetrics = g2d.getFontMetrics(drawFont);
            int drawY = baselineY;
            if (superscript) {
                drawY -= superOffset;
            } else if (subscript) {
                drawY += subOffset;
            }
            g2d.drawString(displayChar, drawX, drawY);
            drawX += fontMetrics.stringWidth(displayChar);
        }
    }

    private boolean isSubscriptChar(char c) {
        return c == '₀'
                || c == '₁'
                || c == '₂'
                || c == '₃'
                || c == '₄'
                || c == '₅'
                || c == '₆'
                || c == '₇'
                || c == '₈'
                || c == '₉';
    }

    private boolean isSuperscriptChar(char c) {
        switch (c) {
            case '⁰':
            case '¹':
            case '²':
            case '³':
            case '⁴':
            case '⁵':
            case '⁶':
            case '⁷':
            case '⁸':
            case '⁹':
            case '⁺':
            case '⁻':
            case 'ᵃ':
            case 'ᵇ':
            case 'ᶜ':
            case 'ᵈ':
            case 'ᵉ':
            case 'ᶠ':
            case 'ᵍ':
            case 'ʰ':
            case 'ⁱ':
            case 'ʲ':
            case 'ᵏ':
            case 'ˡ':
            case 'ᵐ':
            case 'ⁿ':
            case 'ᵒ':
            case 'ᵖ':
            case 'ʳ':
            case 'ˢ':
            case 'ᵗ':
            case 'ᵘ':
            case 'ᵛ':
            case 'ʷ':
            case 'ˣ':
            case 'ʸ':
            case 'ᶻ':
                return true;
            default:
                return false;
        }
    }

    private String normalizeScriptChar(char c) {
        switch (c) {
            case '₀':
            case '⁰':
                return "0";
            case '₁':
            case '¹':
                return "1";
            case '₂':
            case '²':
                return "2";
            case '₃':
            case '³':
                return "3";
            case '₄':
            case '⁴':
                return "4";
            case '₅':
            case '⁵':
                return "5";
            case '₆':
            case '⁶':
                return "6";
            case '₇':
            case '⁷':
                return "7";
            case '₈':
            case '⁸':
                return "8";
            case '₉':
            case '⁹':
                return "9";
            case '⁺':
                return "+";
            case '⁻':
                return "-";
            case 'ᵃ':
                return "a";
            case 'ᵇ':
                return "b";
            case 'ᶜ':
                return "c";
            case 'ᵈ':
                return "d";
            case 'ᵉ':
                return "e";
            case 'ᶠ':
                return "f";
            case 'ᵍ':
                return "g";
            case 'ʰ':
                return "h";
            case 'ⁱ':
                return "i";
            case 'ʲ':
                return "j";
            case 'ᵏ':
                return "k";
            case 'ˡ':
                return "l";
            case 'ᵐ':
                return "m";
            case 'ⁿ':
                return "n";
            case 'ᵒ':
                return "o";
            case 'ᵖ':
                return "p";
            case 'ʳ':
                return "r";
            case 'ˢ':
                return "s";
            case 'ᵗ':
                return "t";
            case 'ᵘ':
                return "u";
            case 'ᵛ':
                return "v";
            case 'ʷ':
                return "w";
            case 'ˣ':
                return "x";
            case 'ʸ':
                return "y";
            case 'ᶻ':
                return "z";
            default:
                return String.valueOf(c);
        }
    }

    /**
     * 画带偏移的水平线
     *
     * @param g2d  Graphics2D对象，用于绘制线条
     * @param x1   起始x坐标
     * @param x2   终止x坐标
     * @param y    y坐标
     * @param skew 上下偏移像素 大于0向下偏移 小于0向上偏移
     */
    void drawHorizontalLineWithSkew(Graphics2D g2d, int x1, int x2, int y, int skew) {
        // 绘制偏移后的起始段
        g2d.drawLine(x1, y, x1 + xSkew, y + skew);
        // 绘制中间段，从偏移后的起始点到偏移后的终止点
        g2d.drawLine(x1 + xSkew, y + skew, x2 - xSkew, y + skew);
        // 绘制偏移后的终止段
        g2d.drawLine(x2 - xSkew, y + skew, x2, y);
        // 释放Graphics2D资源
        g2d.dispose();
    }


}
