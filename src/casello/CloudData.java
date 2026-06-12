package casello;

import java.awt.image.BufferedImage;

public class CloudData {
    private String description;
    private BufferedImage image;
    private String imagePath;

    // Orbital parameters
    private double orbitRadius;
    private double orbitAngle;
    private double orbitSpeed;
    private double orbitCenterX;
    private double orbitCenterY;

    // Cloud size
    private int cloudWidth;
    private int cloudHeight;

    public CloudData(String description, BufferedImage image, String imagePath,
                     double orbitRadius, double orbitAngle, double orbitSpeed,
                     double orbitCenterX, double orbitCenterY,
                     int cloudWidth, int cloudHeight) {
        this.description = description;
        this.image = image;
        this.imagePath = imagePath;
        this.orbitRadius = orbitRadius;
        this.orbitAngle = orbitAngle;
        this.orbitSpeed = orbitSpeed;
        this.orbitCenterX = orbitCenterX;
        this.orbitCenterY = orbitCenterY;
        this.cloudWidth = cloudWidth;
        this.cloudHeight = cloudHeight;
    }

    public void updateAngle() {
        orbitAngle += orbitSpeed;
        if (orbitAngle > Math.PI * 2) {
            orbitAngle -= Math.PI * 2;
        }
    }

    public double getX() {
        return orbitCenterX + Math.cos(orbitAngle) * orbitRadius - cloudWidth / 2.0;
    }

    public double getY() {
        return orbitCenterY + Math.sin(orbitAngle) * orbitRadius * 0.4 - cloudHeight / 2.0;
    }

    // Getters
    public String getDescription() { return description; }
    public BufferedImage getImage() { return image; }
    public String getImagePath() { return imagePath; }
    public double getOrbitAngle() { return orbitAngle; }
    public int getCloudWidth() { return cloudWidth; }
    public int getCloudHeight() { return cloudHeight; }
    public double getOrbitRadius() { return orbitRadius; }
}
