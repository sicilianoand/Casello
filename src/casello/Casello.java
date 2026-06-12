package casello;

import javax.swing.SwingUtilities;
import java.util.List;

public class Casello {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();

            // Load persisted clouds before showing the window
            List<CloudStorage.CloudRecord> records = CloudStorage.load();
            for (CloudStorage.CloudRecord rec : records) {
                CloudPanel.CloudDataBuilder b = new CloudPanel.CloudDataBuilder();
                b.description = rec.description;
                b.imagePath   = rec.imagePath;
                b.image       = CloudStorage.loadImage(rec.imagePath);
                frame.getCloudPanel().addCloud(b);
            }

            frame.setVisible(true);
        });
    }
}
