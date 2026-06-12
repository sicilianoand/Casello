package casello;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class CloudDetailDialog extends JDialog {

    public CloudDetailDialog(JFrame parent, CloudData cloud) {
        super(parent, "Dettagli Nuvoletta", true);
        setSize(380, 380);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI(cloud);
    }

    private void buildUI(CloudData cloud) {
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(12, 22, 55), 0, getHeight(), new Color(22, 40, 100));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 35, 85));
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("☁  Nuvoletta");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(200, 220, 255));
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(24, 30, 16, 30));

        // Image
        BufferedImage img = cloud.getImage();
        JLabel imgLabel;
        if (img != null) {
            int size = 160;
            // Circular crop
            BufferedImage circled = makeCircular(img, size);
            imgLabel = new JLabel(new ImageIcon(circled));
        } else {
            imgLabel = new JLabel("☁");
            imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
            imgLabel.setForeground(new Color(140, 170, 230));
        }
        imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(imgLabel);
        content.add(Box.createVerticalStrut(20));

        // Description
        JLabel descTitle = new JLabel("Descrizione");
        descTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        descTitle.setForeground(new Color(120, 155, 210));
        descTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(descTitle);
        content.add(Box.createVerticalStrut(6));

        JLabel descText = new JLabel("<html><div style='text-align:center;width:280px'>" + cloud.getDescription() + "</div></html>");
        descText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descText.setForeground(new Color(210, 225, 255));
        descText.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(descText);

        if (cloud.getImagePath() != null) {
            content.add(Box.createVerticalStrut(14));
            JLabel pathLabel = new JLabel("<html><i style='color:#6080B0'>📁 " + cloud.getImagePath() + "</i></html>");
            pathLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            pathLabel.setForeground(new Color(90, 120, 175));
            pathLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(pathLabel);
        }

        root.add(content, BorderLayout.CENTER);

        // Close button
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        btnBar.setOpaque(false);
        JButton closeBtn = new JButton("Chiudi");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBackground(new Color(55, 90, 185));
        closeBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 140, 230), 1, true),
            BorderFactory.createEmptyBorder(7, 28, 7, 28)
        ));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());
        btnBar.add(closeBtn);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(closeBtn);
    }

    private BufferedImage makeCircular(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new Ellipse2D.Float(0, 0, size, size));
        g2.drawImage(src, 0, 0, size, size, null);
        g2.setClip(null);
        // Border
        g2.setColor(new Color(150, 190, 255, 200));
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(new Ellipse2D.Float(1, 1, size - 2, size - 2));
        g2.dispose();
        return out;
    }
}
