package library.management.system.chart;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BarChartPanel extends JPanel {
    private Map<String, Integer> data;
    private Map<String, String> bookTitles;
    private String title;
    private Color barColor;
    private int maxBars;

    public BarChartPanel(Map<String, Integer> data, Map<String, String> bookTitles,
                         String title, Color barColor, int maxBars) {
        this.data = data;
        this.bookTitles = bookTitles;
        this.title = title;
        this.barColor = barColor;
        this.maxBars = maxBars;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        setPreferredSize(new Dimension(800, 500));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Create Graphics2D object for advanced rendering
        Graphics2D g2d = (Graphics2D) g.create();

        try {
            // Enable anti-aliasing for smoother graphics
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (data == null || data.isEmpty()) {
                drawNoDataMessage(g2d);
                return;
            }

            drawTitle(g2d);
            drawBars(g2d);
            drawAxes(g2d);
            drawLegend(g2d);

        } finally {
            g2d.dispose();
        }
    }

    private void drawTitle(Graphics2D g2d) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g2d.setColor(new Color(60, 60, 60));

        FontMetrics fm = g2d.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        int x = (getWidth() - titleWidth) / 2;
        int y = 40;

        // Draw title with shadow effect
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawString(title, x + 1, y + 1);
        g2d.setColor(new Color(60, 60, 60));
        g2d.drawString(title, x, y);
    }

    private void drawBars(Graphics2D g2d) {
        int leftPadding = 100;
        int rightPadding = 50;
        int topPadding = 80;
        int bottomPadding = 120;
        int availableHeight = getHeight() - topPadding - bottomPadding;
        int availableWidth = getWidth() - leftPadding - rightPadding;

        // Get limited data for display
        List<Map.Entry<String, Integer>> limitedData = data.entrySet().stream()
                .limit(maxBars)
                .collect(Collectors.toList());

        if (limitedData.isEmpty()) return;

        int barCount = limitedData.size();
        int barWidth = Math.min(50, (availableWidth / barCount) - 10);
        int maxValue = limitedData.stream()
                .mapToInt(Map.Entry::getValue)
                .max()
                .orElse(1);

        // Draw grid lines
        drawGridLines(g2d, leftPadding, topPadding, availableHeight, availableWidth, maxValue);

        // Draw bars with gradient and shadow effects
        for (int i = 0; i < limitedData.size(); i++) {
            Map.Entry<String, Integer> entry = limitedData.get(i);
            String bookId = entry.getKey();
            int value = entry.getValue();
            String bookTitle = bookTitles.getOrDefault(bookId, bookId);

            int x = leftPadding + i * (availableWidth / barCount) + 5;
            int barHeight = (int) ((double) value / maxValue * availableHeight);
            int y = topPadding + availableHeight - barHeight;

            // Draw bar shadow
            g2d.setColor(new Color(100, 100, 100, 50));
            g2d.fillRect(x + 3, y + 3, barWidth, barHeight);

            // Draw main bar with gradient
            GradientPaint gradient = new GradientPaint(
                    x, y, barColor.brighter(),
                    x, y + barHeight, barColor.darker()
            );
            g2d.setPaint(gradient);
            g2d.fillRect(x, y, barWidth, barHeight);

            // Draw bar border
            g2d.setColor(barColor.darker().darker());
            g2d.drawRect(x, y, barWidth, barHeight);

            // Draw value on top of bar
            drawValueLabel(g2d, value, x, y, barWidth);

            // Draw book title (rotated for better fit)
            drawBookTitle(g2d, bookTitle, x, topPadding + availableHeight, barWidth);
        }
    }

    private void drawGridLines(Graphics2D g2d, int leftPadding, int topPadding,
                               int availableHeight, int availableWidth, int maxValue) {
        g2d.setColor(new Color(220, 220, 220));
        g2d.setStroke(new BasicStroke(1));

        // Draw horizontal grid lines
        int gridLines = Math.min(10, maxValue);
        for (int i = 0; i <= gridLines; i++) {
            int y = topPadding + availableHeight - (i * availableHeight / gridLines);
            g2d.drawLine(leftPadding, y, leftPadding + availableWidth, y);

            // Draw Y-axis labels
            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            String label = String.valueOf(i * maxValue / gridLines);
            g2d.drawString(label, leftPadding - 25, y + 4);
            g2d.setColor(new Color(220, 220, 220));
        }
    }

    private void drawValueLabel(Graphics2D g2d, int value, int x, int y, int barWidth) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String valueStr = String.valueOf(value);
        FontMetrics fm = g2d.getFontMetrics();
        int valueWidth = fm.stringWidth(valueStr);

        // Draw value background
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillRect(x + (barWidth - valueWidth) / 2 - 2, y - 20, valueWidth + 4, 16);

        // Draw value text
        g2d.setColor(Color.BLACK);
        g2d.drawString(valueStr, x + (barWidth - valueWidth) / 2, y - 7);
    }

    private void drawBookTitle(Graphics2D g2d, String bookTitle, int x, int y, int barWidth) {
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2d.setColor(Color.DARK_GRAY);

        // Truncate long titles
        String displayTitle = bookTitle.length() > 20 ? bookTitle.substring(0, 17) + "..." : bookTitle;
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(displayTitle);

        // Save original transform
        AffineTransform original = g2d.getTransform();

        // Rotate text for better fit
        g2d.rotate(Math.toRadians(-45), x + barWidth / 2, y + 30);
        g2d.drawString(displayTitle, x + barWidth / 2 - textWidth / 2, y + 30);

        // Restore original transform
        g2d.setTransform(original);
    }

    private void drawAxes(Graphics2D g2d) {
        int leftPadding = 100;
        int topPadding = 80;
        int bottomPadding = 120;
        int availableHeight = getHeight() - topPadding - bottomPadding;
        int availableWidth = getWidth() - leftPadding - 50;

        // Draw axes with thicker lines
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        // Y-axis
        g2d.drawLine(leftPadding, topPadding, leftPadding, topPadding + availableHeight);

        // X-axis
        g2d.drawLine(leftPadding, topPadding + availableHeight, leftPadding + availableWidth, topPadding + availableHeight);

        // Draw axis labels
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Y-axis label (rotated)
        AffineTransform original = g2d.getTransform();
        g2d.rotate(Math.toRadians(-90), 30, topPadding + availableHeight / 2);
        g2d.drawString("Number of Times Issued", 30, topPadding + availableHeight / 2);
        g2d.setTransform(original);

        // X-axis label
        String xLabel = "Books (Most Popular → Least Popular)";
        FontMetrics fm = g2d.getFontMetrics();
        int xLabelWidth = fm.stringWidth(xLabel);
        g2d.drawString(xLabel, leftPadding + (availableWidth - xLabelWidth) / 2, getHeight() - 40);
    }

    private void drawLegend(Graphics2D g2d) {
        int legendX = getWidth() - 200;
        int legendY = 60;

        g2d.setColor(new Color(240, 240, 240));
        g2d.fillRect(legendX - 10, legendY - 20, 180, 60);
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawRect(legendX - 10, legendY - 20, 180, 60);

        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2d.drawString("Chart Legend", legendX, legendY);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2d.drawString("• Bars show issue frequency", legendX, legendY + 20);
        g2d.drawString("• Higher bars = more popular", legendX, legendY + 35);
    }

    private void drawNoDataMessage(Graphics2D g2d) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2d.setColor(Color.GRAY);

        String message = "No transaction data available for chart";
        FontMetrics fm = g2d.getFontMetrics();
        int messageWidth = fm.stringWidth(message);

        int x = (getWidth() - messageWidth) / 2;
        int y = getHeight() / 2;

        g2d.drawString(message, x, y);

        // Draw additional message
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        String subMessage = "Issue some books to see analytics";
        int subWidth = g2d.getFontMetrics().stringWidth(subMessage);
        g2d.drawString(subMessage, (getWidth() - subWidth) / 2, y + 30);
    }
}
