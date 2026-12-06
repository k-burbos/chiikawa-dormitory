import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.InputStream;
import java.net.URL;

public class startScreen extends JFrame {
    private JPanel panel1;
    private JLabel title;
    private JButton playButton;
    private JButton exitButton;
    private JButton creditButton;

    public startScreen() {
        TenantCsvFileHandler.resetFiles();
        title.setFont(loadFont("/Fonts/BaksoSapi.otf", 36f));
        title.setForeground(Color.BLACK);
        playButton.addActionListener(e -> {
            dispose();
            GameManager.start();
        });
        exitButton.addActionListener(e -> {
            dispose();
        });
        creditButton.addActionListener(e -> {
            dispose();
            CreditScreen.start();
        });
        setUndecorated(true);
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice device = env.getDefaultScreenDevice();
        device.setFullScreenWindow(this);



        setContentPane(panel1);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
//        setSize(1920, 1080);
        setTitle("Chiikawa Dormitory");
    }

    public static void main(String[] args) {
        TenantCsvFileHandler.startFreshSession();
        startScreen a = new startScreen();

//    a.setContentPane(a.panel1);
//    a.setDefaultCloseOperation(EXIT_ON_CLOSE);
//    a.setVisible(true);
//    a.setSize(1920, 1080);
//    a.setTitle("Chiikawa Dormitory");
    }

    private Font loadFont(String path, float size) { // alows using of custom fonts
        try (InputStream in = getClass().getResourceAsStream(path)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font.deriveFont(size);
        } catch (Exception e) {
            e.printStackTrace();
            return new Font("SansSerif", Font.BOLD, (int) size);
        }
    }

    private void createUIComponents() { // makes the background of the panel into a custom image
        URL url = getClass().getResource("/Images/bgbg.gif");
        final ImageIcon bgIcon = (url != null) ? new ImageIcon(url) : null;

        panel1 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(bgIcon == null) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int iw = bgIcon.getIconWidth();
                int ih = bgIcon.getIconHeight();
                double scale = Math.max((double) getWidth() / iw, (double)getHeight() / ih);
                int w = (int) (iw*scale);
                int h = (int) (ih*scale);
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;

                g2.drawImage(bgIcon.getImage(),x, y, w, h, this);
                g2.dispose();
            }
        };
    }
    public static void start(){
        new startScreen().setVisible(true);
    }
}
