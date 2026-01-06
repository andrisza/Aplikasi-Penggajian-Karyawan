import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.JPanel; 
import javax.swing.BorderFactory;

public class SimpleBarChart extends JPanel {

    private final Map<String, Double> data;
    // Warna untuk tiap batang (Total, Sudah, Belum)
    private final Color[] COLORS = {
        new Color(52, 152, 219), // Biru (Total)
        new Color(46, 204, 113), // Hijau (Sudah Gaji)
        new Color(231, 76, 60)   // Merah (Belum Gaji)
    };

    public SimpleBarChart(Map<String, Double> data) {
        this.data = data;
        // Set ukuran default grafik agar terlihat pas di panel
        setPreferredSize(new Dimension(400, 250)); 
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Penting agar background ter-render
        
        if (data == null || data.isEmpty()) {
            g.drawString("Belum ada data", 20, 100);
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        // Haluskan gambar (Anti-Aliasing) agar tidak bergerigi
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 40; 

        // Cari nilai maksimum untuk skala
        double maxVal = 0;
        for (Double val : data.values()) {
            if (val > maxVal) maxVal = val;
        }
        if (maxVal == 0) maxVal = 1;

        // Gambar Garis Sumbu X (Bawah)
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(padding, height - padding, width - padding, height - padding);

        int barWidth = (width - 2 * padding) / data.size();
        int x = padding;
        int colorIndex = 0;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double val = entry.getValue();
            // Hitung tinggi batang sesuai nilai (proporsional)
            int barHeight = (int) ((val / maxVal) * (height - 2 * padding));

            // Pilih Warna Batang
            g2d.setColor(COLORS[colorIndex % COLORS.length]);
            
            // --- PERUBAHAN DI SINI ---
            // Kode lama (HAPUS): g2d.fillRoundRect(x + 20, height - padding - barHeight, barWidth - 40, barHeight, 10, 10);
            
            // Kode BARU (Gunakan fillRect agar SUDUT LANCIP/SIKU):
            g2d.fillRect(x + 20, height - padding - barHeight, barWidth - 40, barHeight);
            // -------------------------

            // Label Kategori (Di Bawah Garis)
            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(entry.getKey());
            g2d.drawString(entry.getKey(), x + (barWidth - labelWidth) / 2, height - padding + 20);

            // Nilai Angka (Di Atas Batang)
            String valueText = String.format("%.0f", val); // Format angka bulat
            int valWidth = fm.stringWidth(valueText);
            g2d.setColor(Color.BLACK);
            g2d.drawString(valueText, x + (barWidth - valWidth) / 2, height - padding - barHeight - 5);

            x += barWidth;
            colorIndex++;
        }
    }
}