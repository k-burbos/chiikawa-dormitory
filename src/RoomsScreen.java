import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import java.net.URL;

public class RoomsScreen extends JFrame {
    private Font bakso;
    private CardLayout cardLayout;
    private JPanel container;
    private JPanel roomsScreen;
    private JPanel RoomInfo1;
    private JPanel RoomInfo2;
    private JPanel RoomInfo3;
    private static final double BOX_X = 0.27;
    private static final double BOX_W = 0.58;
    private static final double BOX_H = 0.21;
    private static final double[] BOX_Y = {0.1, 0.35, 0.6};
    private static final String[] BOX_CARDS = {"RoomInfo1", "RoomInfo2", "RoomInfo3"};
    private ImageIcon computerIcon;
    private ImageIcon greyBGIcon;
    private ImageIcon spriteIcon;

    public RoomsScreen() {
        setContentPane(container);

        cardLayout = (CardLayout) container.getLayout();
        container.add(RoomInfo1, "RoomInfo1");
        container.add(RoomInfo2, "RoomInfo2");
        container.add(RoomInfo3, "RoomInfo3");


        roomsScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for(int i=0; i<3;i++){
                    Rectangle box = scaled(roomsScreen, BOX_X, BOX_Y[i], BOX_W, BOX_H);
                    if (box.contains(e.getPoint())) {
                        cardLayout.show(container, BOX_CARDS[i]);
                        return;
                    }
                }

            }
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1920, 1080);
        setResizable(false);
        setTitle("Chiikawa Dormitory");
    }

    private Rectangle scaled(JComponent p, double x, double y, double w, double h){
        return new Rectangle(
                (int) (p.getWidth() * x), (int) (p.getHeight() * y), (int)(p.getWidth() * w), (int) (p.getHeight() * h));
    }

    private void drawImage(Graphics g, ImageIcon icon, JComponent p, double x, double y, double w, double h){
        if(icon==null) return;
        Rectangle r = scaled(p, x, y, w, h);
        g.drawImage(icon.getImage(), r.x, r.y, r.width, r.height, p);
    }

    private Font loadBakso() { // allows me to use the new font, used this in startScreen too
        try (InputStream is = getClass().getResourceAsStream("/Fonts/BaksoSapi.otf")) {
            if(is == null) throw new Exception("Font file not found");
            Font f = Font.createFont(Font.TRUETYPE_FONT, is);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            e.printStackTrace();
            return new Font("Arial",Font.BOLD, 24);
        }

    }


    private void showRoomScreen(JPanel panel) {
        panel.setLayout(null);

        JLabel Room1 = new JLabel("ROOM 1");
        Room1.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        Room1.setForeground(new Color(0x442B1B));
        panel.add(Room1);

        JLabel Room2 = new JLabel("ROOM 2");
        Room2.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        Room2.setForeground(new Color(0x442B1B));
        panel.add(Room2);

        JLabel Room3 = new JLabel("ROOM 3");
        Room3.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        Room3.setForeground(new Color(0x442B1B));
        panel.add(Room3);

        JLabel stayDuration1 = new JLabel("Stay Duration: 2 Months");
        stayDuration1.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        stayDuration1.setForeground(new Color(0x442B1B));
        panel.add(stayDuration1);

        JLabel stayDuration2 = new JLabel("Stay Duration: 2 Months");
        stayDuration2.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        stayDuration2.setForeground(new Color(0x442B1B));
        panel.add(stayDuration2);

        JLabel stayDuration3 = new JLabel("Stay Duration: 2 Months");
        stayDuration3.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        stayDuration3.setForeground(new Color(0x442B1B));
        panel.add(stayDuration3);

        JLabel booker1 = new JLabel("Booker: Chiikawa");
        booker1.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        booker1.setForeground(new Color(0x442B1B));
        panel.add(booker1);

        JLabel booker2 = new JLabel("Booker: Chiikawa");
        booker2.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        booker2.setForeground(new Color(0x442B1B));
        panel.add(booker2);

        JLabel booker3 = new JLabel("Booker: Chiikawa");
        booker3.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        booker3.setForeground(new Color(0x442B1B));
        panel.add(booker3);

        JLabel roomates1 = new JLabel("Roomates:...");
        roomates1.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        roomates1.setForeground(new Color(0x442B1B));
        panel.add(roomates1);

        JLabel roomates2 = new JLabel("Roomates:...");
        roomates2.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        roomates2.setForeground(new Color(0x442B1B));
        panel.add(roomates2);

        JLabel roomates3 = new JLabel("Roomates:...");
        roomates3.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        roomates3.setForeground(new Color(0x442B1B));
        panel.add(roomates3);

        JLabel seeDetails1 = new JLabel("Click here for more details");
        seeDetails1.setFont(bakso.deriveFont(Font.PLAIN, 20f));
        seeDetails1.setForeground(new Color(0x442B1B));
        panel.add(seeDetails1);

        JLabel seeDetails2 = new JLabel("Click here for more details");
        seeDetails2.setFont(bakso.deriveFont(Font.PLAIN, 20f));
        seeDetails2.setForeground(new Color(0x442B1B));
        panel.add(seeDetails2);

        JLabel seeDetails3 = new JLabel("Click here for more details");
        seeDetails3.setFont(bakso.deriveFont(Font.PLAIN, 20f));
        seeDetails3.setForeground(new Color(0x442B1B));
        panel.add(seeDetails3);


        // Update bounds on resizes
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Room1.setBounds(scaled(panel, 0.28, 0.05, 0.58, 0.21));
                Room2.setBounds(scaled(panel, 0.28, 0.30, 0.58, 0.21));
                Room3.setBounds(scaled(panel, 0.28, 0.55, 0.58, 0.21));
                stayDuration1.setBounds(scaled(panel, 0.58, 0.05, 0.58, 0.21));
                stayDuration2.setBounds(scaled(panel, 0.58, 0.30, 0.58, 0.21));
                stayDuration3.setBounds(scaled(panel, 0.58, 0.55, 0.58, 0.21));
                booker1.setBounds(scaled(panel, 0.28, 0.13, 0.58, 0.21));
                booker2.setBounds(scaled(panel, 0.28, 0.38, 0.58, 0.21));
                booker3.setBounds(scaled(panel, 0.28, 0.63, 0.58, 0.21));
                roomates1.setBounds(scaled(panel, 0.58, 0.13, 0.58, 0.21));
                roomates2.setBounds(scaled(panel, 0.58, 0.38, 0.58, 0.21));
                roomates3.setBounds(scaled(panel, 0.58, 0.63, 0.58, 0.21));
                seeDetails1.setBounds(scaled(panel, 0.65, 0.19, 0.58, 0.21));
                seeDetails2.setBounds(scaled(panel, 0.65, 0.44, 0.58, 0.21));
                seeDetails3.setBounds(scaled(panel, 0.65, 0.69, 0.58, 0.21));
            }
        });
    }


    private void createUIComponents() {
        bakso = loadBakso();

        URL sprite = getClass().getResource("/Images/ChiikawasSprites/chiikawaHappy_1.png");
        spriteIcon = (sprite != null) ? new ImageIcon(sprite) : null;

        URL computerUrl = getClass().getResource("/Images/Backgrounds/computerBG.png");
        computerIcon = (computerUrl != null) ? new ImageIcon(computerUrl) : null;

        URL greyBG = getClass().getResource("/Images/Elements/greyRectangle.png");
        greyBGIcon = (greyBG != null) ? new ImageIcon(greyBG) : null;

        URL greyCircle = getClass().getResource("/Images/Elements/greyCircle.png");
        ImageIcon greyCircleIcon = (greyCircle != null) ? new ImageIcon(greyCircle) : null;

        roomsScreen = new JPanel(){

            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                drawImage(g, computerIcon, this, -0.15, -0.2, 1.3, 1.2);
                drawImage(g, greyBGIcon, this, 0.27, 0.1, 0.58, 0.21);
                drawImage(g, greyBGIcon, this, 0.27, 0.35, 0.58, 0.21);
                drawImage(g, greyBGIcon, this, 0.27, 0.6, 0.58, 0.21);
                drawImage(g, greyCircleIcon,this, 0.143, 0.1, 0.12, 0.21);
                drawImage(g, greyCircleIcon,this, 0.143, 0.35, 0.12, 0.21);
                drawImage(g, greyCircleIcon,this, 0.143, 0.6, 0.12, 0.21);
                drawImage(g, spriteIcon, this, 0.143, 0.1, 0.12, 0.21);
                drawImage(g, spriteIcon, this, 0.143, 0.35, 0.12, 0.21);
                drawImage(g, spriteIcon, this, 0.143, 0.6, 0.12, 0.21);
            }
        };

        showRoomScreen(roomsScreen);

        RoomInfo1 = new JPanel(){

            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                drawImage(g, computerIcon, this, -0.15, -0.2, 1.3, 1.2);
//                drawImage(g, greyBGIcon, this, 0.27, 0.1, 0.58, 0.21);
//                drawImage(g, spriteIcon, this, 0.143, 0.1, 0.12, 0.21);
            }
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RoomsScreen window = new RoomsScreen();
            window.setVisible(true);
        });
    }
}