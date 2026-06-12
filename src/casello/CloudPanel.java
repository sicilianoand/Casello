package casello;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class CloudPanel extends JPanel {
    private List<CloudData> clouds = new ArrayList<>();
    private Timer animTimer;
    private Random random = new Random();
    private int hoveredCloud = -1;
    private int clickedCloud = -1;

    // Background stars
    private int[][] stars;
    private float[] starBrightness;

    public CloudPanel() {
        setBackground(new Color(8, 15, 40));
        initStars();

        animTimer = new Timer(30, e -> {
            for (CloudData c : clouds) c.updateAngle();
            repaint();
        });
        animTimer.start();

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int prev = hoveredCloud;
                hoveredCloud = findCloudAt(e.getX(), e.getY());
                if (prev != hoveredCloud) repaint();
                setCursor(hoveredCloud >= 0
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int idx = findCloudAt(e.getX(), e.getY());
                if (idx >= 0) {
                    clickedCloud = idx;
                    showCloudDetail(clouds.get(idx));
                }
            }
        });
    }

    private void initStars() {
        stars = new int[120][2];
        starBrightness = new float[120];
        Random r = new Random(42);
        for (int i = 0; i < stars.length; i++) {
            stars[i][0] = r.nextInt(900);
            stars[i][1] = r.nextInt(400);
            starBrightness[i] = 0.3f + r.nextFloat() * 0.7f;
        }
    }

    public void addCloud(CloudData cloud) {
        // Assign orbit parameters based on number of clouds
        clouds.add(cloud);
        repaint();
    }

    private int findCloudAt(int mx, int my) {
        for (int i = clouds.size() - 1; i >= 0; i--) {
            CloudData c = clouds.get(i);
            int cx = (int) c.getX();
            int cy = (int) c.getY();
            int w = c.getCloudWidth();
            int h = c.getCloudHeight();
            if (mx >= cx && mx <= cx + w && my >= cy && my <= cy + h) return i;
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int W = getWidth(), H = getHeight();

        // Sky gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(8, 15, 40),
                                               0, H * 0.7f, new Color(20, 40, 100));
        g2.setPaint(sky);
        g2.fillRect(0, 0, W, H);

        // Ground
        GradientPaint ground = new GradientPaint(0, (float)(H * 0.7), new Color(15, 55, 30),
                                                  0, H, new Color(8, 30, 15));
        g2.setPaint(ground);
        g2.fillRect(0, (int)(H * 0.7), W, H);

        // Horizon glow
        RadialGradientPaint glow = new RadialGradientPaint(
            new Point2D.Float(W / 2f, (float)(H * 0.7f)),
            W * 0.6f,
            new float[]{0f, 1f},
            new Color[]{new Color(60, 100, 200, 60), new Color(0, 0, 0, 0)}
        );
        g2.setPaint(glow);
        g2.fillRect(0, 0, W, H);

        // Stars
        long tick = System.currentTimeMillis();
        for (int i = 0; i < stars.length; i++) {
            int sx = stars[i][0] * W / 900;
            int sy = stars[i][1] * H / 500;
            float twinkle = (float)(0.5 + 0.5 * Math.sin(tick / 800.0 + i * 1.7));
            float alpha = starBrightness[i] * twinkle;
            g2.setColor(new Color(1f, 1f, 1f, alpha));
            int sz = (i % 5 == 0) ? 2 : 1;
            g2.fillOval(sx - sz/2, sy - sz/2, sz, sz);
        }

        // Moon
        drawMoon(g2, W);

        // Orbit centers: spread across the panel
        double cx = W / 2.0, cy = H * 0.42;

        // Sort clouds by Y for depth effect
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < clouds.size(); i++) order.add(i);
        order.sort((a, b) -> Double.compare(clouds.get(a).getY(), clouds.get(b).getY()));

        for (int idx : order) {
            CloudData cloud = clouds.get(idx);
            drawCloud(g2, cloud, idx == hoveredCloud);
        }

        // Empty state
        if (clouds.isEmpty()) {
            drawEmptyState(g2, W, H);
        }
    }

    private void drawMoon(Graphics2D g2, int W) {
        int mx = W - 100, my = 60, mr = 35;
        // Glow
        RadialGradientPaint moonGlow = new RadialGradientPaint(
            new Point2D.Float(mx, my), mr * 2.5f,
            new float[]{0f, 1f},
            new Color[]{new Color(220, 230, 255, 60), new Color(0, 0, 0, 0)}
        );
        g2.setPaint(moonGlow);
        g2.fillOval(mx - mr * 2, my - mr * 2, mr * 4, mr * 4);

        // Moon body
        g2.setColor(new Color(235, 240, 255));
        g2.fillOval(mx - mr, my - mr, mr * 2, mr * 2);
        // Shadow crescent
        g2.setColor(new Color(15, 25, 70));
        g2.fillOval(mx - mr + 10, my - mr, mr * 2, mr * 2);
    }

    private void drawCloud(Graphics2D g2, CloudData cloud, boolean hovered) {
        int x = (int) cloud.getX();
        int y = (int) cloud.getY();
        int w = cloud.getCloudWidth();
        int h = cloud.getCloudHeight();

        // Shadow
        g2.setColor(new Color(0, 0, 0, 30));
        drawCloudShape(g2, x + 4, y + 6, w, h, true);

        // Cloud body
        Color cloudColor = hovered ? new Color(230, 240, 255, 230) : new Color(210, 225, 255, 210);
        g2.setColor(cloudColor);
        drawCloudShape(g2, x, y, w, h, true);

        // Cloud border
        g2.setColor(hovered ? new Color(150, 190, 255, 200) : new Color(180, 210, 255, 150));
        g2.setStroke(new BasicStroke(1.5f));
        drawCloudShape(g2, x, y, w, h, false);

        // Inner content area (image + text)
        int imgSize = Math.min(w - 20, h - 30);
        int innerX = x + (w - imgSize) / 2;
        int innerY = y + 8;

        // Image area
        BufferedImage img = cloud.getImage();
        if (img != null) {
            // Circular clip for image
            Shape oldClip = g2.getClip();
            Ellipse2D circle = new Ellipse2D.Float(innerX, innerY, imgSize - 4, imgSize - 4);
            g2.setClip(circle);
            g2.drawImage(img, innerX, innerY, imgSize - 4, imgSize - 4, null);
            g2.setClip(oldClip);
            // Image border
            g2.setColor(new Color(180, 210, 255, 180));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(circle);
        } else {
            // Placeholder
            g2.setColor(new Color(150, 175, 220, 120));
            g2.fillOval(innerX, innerY, imgSize - 4, imgSize - 4);
            g2.setColor(new Color(100, 130, 200, 180));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            g2.drawString("☁", innerX + imgSize/2 - 9, innerY + imgSize/2 + 6);
        }

        // Description label
        String desc = cloud.getDescription();
        if (desc != null && !desc.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String shortDesc = desc.length() > 14 ? desc.substring(0, 13) + "…" : desc;
            int textX = x + (w - fm.stringWidth(shortDesc)) / 2;
            int textY = y + h - 6;
            g2.setColor(new Color(30, 50, 110, 180));
            g2.drawString(shortDesc, textX + 1, textY + 1);
            g2.setColor(new Color(40, 70, 160));
            g2.drawString(shortDesc, textX, textY);
        }

        // Hover tooltip
        if (hovered) {
            drawTooltip(g2, x + w / 2, y - 10, cloud.getDescription());
        }
    }

    private void drawCloudShape(Graphics2D g2, int x, int y, int w, int h, boolean fill) {
        // Compose cloud from overlapping ovals
        Area cloud = new Area();
        // Main body
        cloud.add(new Area(new Ellipse2D.Float(x + w * 0.15f, y + h * 0.35f, w * 0.7f, h * 0.6f)));
        // Left bump
        cloud.add(new Area(new Ellipse2D.Float(x + w * 0.05f, y + h * 0.45f, w * 0.32f, h * 0.5f)));
        // Right bump
        cloud.add(new Area(new Ellipse2D.Float(x + w * 0.58f, y + h * 0.4f, w * 0.36f, h * 0.52f)));
        // Top-center bump
        cloud.add(new Area(new Ellipse2D.Float(x + w * 0.28f, y + h * 0.1f, w * 0.44f, h * 0.55f)));
        // Top-left bump
        cloud.add(new Area(new Ellipse2D.Float(x + w * 0.12f, y + h * 0.22f, w * 0.3f, h * 0.45f)));

        if (fill) g2.fill(cloud);
        else g2.draw(cloud);
    }

    private void drawTooltip(Graphics2D g2, int cx, int ty, String text) {
        if (text == null || text.isEmpty()) return;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(text) + 16;
        int th = 22;
        int tx = cx - tw / 2;
        int ttop = ty - th - 4;

        RoundRectangle2D bg = new RoundRectangle2D.Float(tx, ttop, tw, th, 10, 10);
        g2.setColor(new Color(20, 35, 80, 210));
        g2.fill(bg);
        g2.setColor(new Color(100, 150, 255, 180));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(bg);
        g2.setColor(new Color(220, 235, 255));
        g2.drawString(text, tx + 8, ttop + 15);
    }

    private void drawEmptyState(Graphics2D g2, int W, int H) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        String line1 = "Il cielo è vuoto...";
        String line2 = "Aggiungi una nuvoletta usando il tasto in basso ✦";
        g2.setColor(new Color(120, 155, 210, 180));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(line1, (W - fm.stringWidth(line1)) / 2, H / 2 - 14);
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        fm = g2.getFontMetrics();
        g2.drawString(line2, (W - fm.stringWidth(line2)) / 2, H / 2 + 12);
    }

    private void showCloudDetail(CloudData cloud) {
        CloudDetailDialog dlg = new CloudDetailDialog((JFrame) SwingUtilities.getWindowAncestor(this), cloud);
        dlg.setVisible(true);
    }

    // Called from outside to add cloud with computed orbit params
    public void addCloud(CloudDataBuilder builder) {
        int W = getWidth() > 0 ? getWidth() : 900;
        int H = getHeight() > 0 ? getHeight() : 600;

        double cx = W / 2.0;
        double cy = H * 0.42;
        Random r = new Random();

        // Vary orbit radius and speed per cloud
        int count = clouds.size();
        double baseRadius = 160 + (count % 3) * 90 + r.nextDouble() * 50;
        double startAngle = r.nextDouble() * Math.PI * 2;
        double speed = 0.003 + r.nextDouble() * 0.004;
        if (r.nextBoolean()) speed = -speed; // random direction

        int cw = 110 + r.nextInt(40);
        int ch = 80 + r.nextInt(25);

        CloudData cd = new CloudData(
            builder.description, builder.image, builder.imagePath,
            baseRadius, startAngle, speed, cx, cy, cw, ch
        );
        clouds.add(cd);
        CloudStorage.save(clouds);
        repaint();
    }

    public List<CloudData> getClouds() {
        return clouds;
    }

    public static class CloudDataBuilder {
        public String description;
        public java.awt.image.BufferedImage image;
        public String imagePath;
    }
}
