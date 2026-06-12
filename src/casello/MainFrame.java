package casello;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {
    private final CloudPanel cloudPanel;

    public MainFrame() {
        setTitle("☁ Casello delle Nuvolette");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(700, 500));

        setLayout(new BorderLayout());

        cloudPanel = new CloudPanel();
        add(cloudPanel, BorderLayout.CENTER);

        JPanel bottomBar = createBottomBar();
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JPanel createBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bar.setBackground(new Color(20, 30, 55));
        bar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(80, 120, 200)));

        JButton addBtn = new JButton("✦  Aggiungi Nuvoletta");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setForeground(Color.WHITE);
        addBtn.setBackground(new Color(60, 100, 200));
        addBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 160, 255), 1, true),
                BorderFactory.createEmptyBorder(8, 22, 8, 22)
        ));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                addBtn.setBackground(new Color(80, 130, 230));
            }

            public void mouseExited(MouseEvent e) {
                addBtn.setBackground(new Color(60, 100, 200));
            }
        });

        addBtn.addActionListener(e -> {
            AddCloudDialog dialog = new AddCloudDialog(MainFrame.this);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                cloudPanel.addCloud(dialog.getCloudData());
            }
        });

        JLabel hint = new JLabel("Clicca su una nuvoletta per vedere i dettagli");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hint.setForeground(new Color(160, 185, 230));

        bar.add(addBtn);
        bar.add(Box.createHorizontalStrut(30));
        bar.add(hint);

        return bar;
    }

    public CloudPanel getCloudPanel() {
        return cloudPanel;
    }
}
