import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.InputStream;
import java.net.URL;

public class startScreen extends JFrame {
    private JPanel panel1;
    private JButton playButton;
    private JButton exitButton;
    private JButton creditButton;


    public startScreen() {
        TenantCsvFileHandler.resetFiles();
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

        styleImageButton(playButton,   "/Images/Elements/bsPinkButton.png", "/Images/Elements/bsPinkHoverButton.png", 300, 90);
        styleImageButton(exitButton,   "/Images/Elements/bsPinkButton.png", "/Images/Elements/bsPinkHoverButton.png", 300, 90);
        styleImageButton(creditButton, "/Images/Elements/bsPinkButton.png", "/Images/Elements/bsPinkHoverButton.png", 300, 90);

        panel1.setLayout(null);          // turn off the automatic layout
        panel1.add(playButton);
        panel1.add(creditButton);
        panel1.add(exitButton);

        panel1.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                playButton.setBounds(scaled(panel1, 0.37, 0.45, 0.26, 0.10));
                creditButton.setBounds(scaled(panel1, 0.37, 0.58, 0.26, 0.10));
                exitButton.setBounds(scaled(panel1, 0.37, 0.71, 0.26, 0.10));
            }
        });

        setContentPane(panel1);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
//        setSize(1920, 1080);
        setTitle("Chiikawa Dormitory");
    }



    private ImageIcon loadScaledIcon(String path, int w, int h) {
        URL url = getClass().getResource(path);
        if (url == null) return null;
        Image img = new ImageIcon(url).getImage()
                .getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private void styleImageButton(JButton b, String normalPath, String hoverPath, int w, int h) {
        b.setIcon(loadScaledIcon(normalPath, w, h));
        b.setRolloverIcon(loadScaledIcon(hoverPath, w, h));   // image shown on hover
        b.setPressedIcon(loadScaledIcon(hoverPath, w, h));    // image shown while clicking

        b.setHorizontalTextPosition(SwingConstants.CENTER);   // keeps "Play" text on top of the image
        b.setVerticalTextPosition(SwingConstants.CENTER);
        b.setForeground(Color.WHITE);

        b.setContentAreaFilled(false);   // removes the gray Swing background
        b.setBorderPainted(false);       // removes the border
        b.setFocusPainted(false);        // removes the dotted focus box
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void setGlobalFont(String path, float size) {
        try (InputStream in = startScreen.class.getResourceAsStream(path)) {
            if (in == null) return;
            Font baseFont = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);

            javax.swing.plaf.FontUIResource uiFont =
                    new javax.swing.plaf.FontUIResource(baseFont.deriveFont(Font.PLAIN, size));

            java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof javax.swing.plaf.FontUIResource) {
                    UIManager.put(key, uiFont);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        TenantCsvFileHandler.startFreshSession();
        setGlobalFont("/Fonts/PixelifySans-Bold.ttf", 25f);
        startScreen a = new startScreen();

//    a.setContentPane(a.panel1);
//    a.setDefaultCloseOperation(EXIT_ON_CLOSE);
//    a.setVisible(true);
//    a.setSize(1920, 1080);
//    a.setTitle("Chiikawa Dormitory");
    }
    private void drawImage(Graphics g, ImageIcon icon, JComponent p, double x, double y, double w, double h){
        if(icon==null) return;
        Rectangle r = scaled(p, x, y, w, h);
        g.drawImage(icon.getImage(), r.x, r.y, r.width, r.height, p);
    }
    private Rectangle scaled(JComponent p, double x, double y, double w, double h){
        return new Rectangle(
                (int) (p.getWidth() * x), (int) (p.getHeight() * y), (int)(p.getWidth() * w), (int) (p.getHeight() * h));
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
        URL logo = getClass().getResource("/Images/chiikawa-dormitory-logo.png");
        final ImageIcon startLogo = (logo != null) ? new ImageIcon(logo) : null;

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
                if (startLogo != null) {
                    Rectangle r = scaled(
                            this,
                            0.25, 0.08,
                            0.50, 0.30
                    );

                    g2.drawImage(
                            startLogo.getImage(),
                            r.x, r.y,
                            r.width, r.height,
                            this
                    );
                }

                g2.dispose();
            }
        };
    }
    public static void start(){
        setGlobalFont("/Fonts/PixelifySans-Bold.ttf", 25f);
        new startScreen().setVisible(true);
    }
}
