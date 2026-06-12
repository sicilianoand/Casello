package casello;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

public class AddCloudDialog extends JDialog {
    private boolean confirmed = false;
    private CloudPanel.CloudDataBuilder result;

    private JTextField descField;
    private JLabel imagePreview;
    private JLabel imagePathLabel;
    private File selectedFile;
    private BufferedImage loadedImage;
    private String savedImagePath;

    // CloudStorage.IMAGES_DIR is defined in CloudStorage

    public AddCloudDialog(JFrame parent) {
        super(parent, "Nuova Nuvoletta", true);
        setSize(420, 480);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        ensureImagesDir();
    }

    private void ensureImagesDir() {
        File dir = new File(CloudStorage.IMAGES_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(16, 25, 60));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 40, 90));
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("☁  Nuova Nuvoletta");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(200, 220, 255));
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(16, 25, 60));
        content.setBorder(BorderFactory.createEmptyBorder(20, 28, 10, 28));

        // Image section
        JLabel imgLabel = new JLabel("Immagine");
        imgLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        imgLabel.setForeground(new Color(160, 190, 240));
        imgLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(imgLabel);
        content.add(Box.createVerticalStrut(8));

        // Preview area
        imagePreview = new JLabel();
        imagePreview.setPreferredSize(new Dimension(120, 120));
        imagePreview.setMinimumSize(new Dimension(120, 120));
        imagePreview.setMaximumSize(new Dimension(120, 120));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);
        imagePreview.setVerticalAlignment(SwingConstants.CENTER);
        imagePreview.setBackground(new Color(30, 45, 100));
        imagePreview.setOpaque(true);
        imagePreview.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 200), 1, true));
        imagePreview.setText("<html><center><span style='color:#7090C0;font-size:24px'>☁</span><br>" +
                             "<span style='color:#5070A0;font-size:10px'>Nessuna immagine</span></center></html>");
        imagePreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel previewRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        previewRow.setBackground(new Color(16, 25, 60));
        previewRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewRow.add(imagePreview);

        JPanel previewRight = new JPanel();
        previewRight.setLayout(new BoxLayout(previewRight, BoxLayout.Y_AXIS));
        previewRight.setBackground(new Color(16, 25, 60));
        previewRight.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        JButton browseBtn = new JButton("Sfoglia...");
        styleButton(browseBtn, new Color(50, 80, 170));
        browseBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        browseBtn.addActionListener(e -> browseImage());

        imagePathLabel = new JLabel("Nessun file selezionato");
        imagePathLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        imagePathLabel.setForeground(new Color(120, 145, 195));

        JButton clearBtn = new JButton("Rimuovi");
        clearBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        clearBtn.setForeground(new Color(180, 100, 100));
        clearBtn.setBackground(new Color(16, 25, 60));
        clearBtn.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearImage());

        previewRight.add(browseBtn);
        previewRight.add(Box.createVerticalStrut(8));
        previewRight.add(imagePathLabel);
        previewRight.add(Box.createVerticalStrut(4));
        previewRight.add(clearBtn);

        previewRow.add(previewRight);
        content.add(previewRow);
        content.add(Box.createVerticalStrut(20));

        // Description section
        JLabel descLabel = new JLabel("Descrizione");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        descLabel.setForeground(new Color(160, 190, 240));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(descLabel);
        content.add(Box.createVerticalStrut(8));

        descField = new JTextField();
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descField.setForeground(new Color(220, 235, 255));
        descField.setBackground(new Color(28, 42, 90));
        descField.setCaretColor(new Color(150, 190, 255));
        descField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 100, 190), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        descField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        descField.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(descField);

        root.add(content, BorderLayout.CENTER);

        // Buttons bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnBar.setBackground(new Color(16, 25, 60));
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 70, 140)));

        JButton cancelBtn = new JButton("Annulla");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelBtn.setForeground(new Color(160, 185, 230));
        cancelBtn.setBackground(new Color(35, 50, 100));
        cancelBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 95, 170), 1, true),
            BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        JButton okBtn = new JButton("Aggiungi  ✦");
        styleButton(okBtn, new Color(55, 95, 200));
        okBtn.addActionListener(e -> confirm());

        btnBar.add(cancelBtn);
        btnBar.add(okBtn);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(okBtn);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.brighter(), 1, true),
            BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void browseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleziona un'immagine");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Immagini (jpg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"
        ));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            try {
                loadedImage = ImageIO.read(selectedFile);
                if (loadedImage == null) {
                    JOptionPane.showMessageDialog(this, "Impossibile leggere l'immagine.", "Errore", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                // Show preview
                Image scaled = loadedImage.getScaledInstance(118, 118, Image.SCALE_SMOOTH);
                imagePreview.setIcon(new ImageIcon(scaled));
                imagePreview.setText(null);

                // Truncate display path
                String name = selectedFile.getName();
                if (name.length() > 28) name = name.substring(0, 25) + "...";
                imagePathLabel.setText(name);
                imagePathLabel.setForeground(new Color(140, 200, 140));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Errore nel caricamento: " + ex.getMessage(),
                    "Errore", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearImage() {
        selectedFile = null;
        loadedImage = null;
        imagePreview.setIcon(null);
        imagePreview.setText("<html><center><span style='color:#7090C0;font-size:24px'>☁</span><br>" +
                             "<span style='color:#5070A0;font-size:10px'>Nessuna immagine</span></center></html>");
        imagePathLabel.setText("Nessun file selezionato");
        imagePathLabel.setForeground(new Color(120, 145, 195));
    }

    private void confirm() {
        String desc = descField.getText().trim();
        if (desc.isEmpty()) {
            descField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 80, 80), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            descField.requestFocus();
            return;
        }

        // Copy image to local dir
        if (selectedFile != null && loadedImage != null) {
            try {
                String ext = getExtension(selectedFile.getName());
                String destName = "cloud_" + System.currentTimeMillis() + "." + ext;
                Path destPath = Paths.get(CloudStorage.IMAGES_DIR, destName);
                Files.copy(selectedFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
                savedImagePath = destPath.toString();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Attenzione: impossibile copiare l'immagine.\nVerrà usata direttamente dal percorso originale.",
                    "Avviso", JOptionPane.WARNING_MESSAGE);
                savedImagePath = selectedFile.getAbsolutePath();
            }
        }

        result = new CloudPanel.CloudDataBuilder();
        result.description = desc;
        result.image = loadedImage;
        result.imagePath = savedImagePath;
        confirmed = true;
        dispose();
    }

    private String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        return (dot >= 0) ? name.substring(dot + 1).toLowerCase() : "png";
    }

    public boolean isConfirmed() { return confirmed; }
    public CloudPanel.CloudDataBuilder getCloudData() { return result; }
}
