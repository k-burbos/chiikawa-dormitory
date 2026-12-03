import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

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
    private static final int[] ROOM_BEDS = {1, 2, 4};
    private static final String[] ROOM_TYPES = {"Single", "Double", "Quad"};

    private ImageIcon computerIcon;
    private ImageIcon greyBGIcon;
    private ImageIcon greyCircleIcon;
    private ImageIcon greyRectangleIcon;
    private final ImageIcon[] roomBookerIcons = new ImageIcon[3];
    private final List<List<Tenant>> tenantsByRoom = new ArrayList<>();

    public RoomsScreen() {
        bakso = loadBakso();
        loadImages();
        loadRoomTenants();

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        roomsScreen = createRoomsPanel();
        showRoomScreen(roomsScreen);

        RoomInfo1 = createInfoPanel();
        RoomInfo2 = createInfoPanel();
        RoomInfo3 = createInfoPanel();

        showRoomDetails(RoomInfo1, 1, ROOM_TYPES[0], tenantsByRoom.get(0));
        showRoomDetails(RoomInfo2, 2, ROOM_TYPES[1], tenantsByRoom.get(1));
        showRoomDetails(RoomInfo3, 3, ROOM_TYPES[2], tenantsByRoom.get(2));

        addBackButton(
                roomsScreen,
                () -> closeContainingWindow(roomsScreen)
        );

        addBackButton(
                RoomInfo1,
                () -> cardLayout.show(
                        container,
                        "RoomScreen"
                )
        );

        addBackButton(
                RoomInfo2,
                () -> cardLayout.show(
                        container,
                        "RoomScreen"
                )
        );

        addBackButton(
                RoomInfo3,
                () -> cardLayout.show(
                        container,
                        "RoomScreen"
                )
        );

        container.add(roomsScreen, "RoomScreen");
        container.add(RoomInfo1, "RoomInfo1");
        container.add(RoomInfo2, "RoomInfo2");
        container.add(RoomInfo3, "RoomInfo3");

        setContentPane(container);
        cardLayout.show(container, "RoomScreen");

        roomsScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (int i = 0; i < BOX_Y.length; i++) {
                    Rectangle box = scaled(roomsScreen, BOX_X, BOX_Y[i], BOX_W, BOX_H);
                    if (box.contains(e.getPoint())) {
                        cardLayout.show(container, BOX_CARDS[i]);
                        return;
                    }
                }
            }
        });

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1920, 1080);
        setResizable(false);
        setTitle("Chiikawa Dormitory");
    }
    public JPanel detachContentPanel() {
        setContentPane(new JPanel());
        container.setPreferredSize(
                new Dimension(1100, 620)
        );

        return container;
    }

    private void closeContainingWindow(JPanel panel) {
        Window window =
                SwingUtilities.getWindowAncestor(panel);

        if (window != null) {
            window.dispose();
        } else {
            dispose();
        }
    }

    private void addBackButton(
            JPanel panel,
            Runnable action
    ) {
        JButton backButton = new JButton("BACK");

        backButton.setFont(
                bakso.deriveFont(
                        Font.PLAIN,
                        20f
                )
        );

        backButton.setForeground(
                new Color(0x442B1B)
        );

        backButton.setBackground(
                new Color(0xF4E8D8)
        );

        backButton.setFocusPainted(false);

        backButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        backButton.addActionListener(
                e -> action.run()
        );

        panel.add(backButton);

        backButton.setBounds(
                scaled(
                        panel,
                        0.03,
                        0.03,
                        0.11,
                        0.06
                )
        );

        panel.addComponentListener(
                new ComponentAdapter() {
                    @Override
                    public void componentResized(
                            ComponentEvent e
                    ) {
                        backButton.setBounds(
                                scaled(
                                        panel,
                                        0.03,
                                        0.03,
                                        0.11,
                                        0.06
                                )
                        );
                    }
                }
        );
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

    private void loadImages() {
        URL computerUrl = getClass().getResource("/Images/Backgrounds/computerBG.png");
        computerIcon = (computerUrl != null) ? new ImageIcon(computerUrl) : null;

        URL greyBG = getClass().getResource("/Images/Elements/greyRectangle.png");
        greyBGIcon = (greyBG != null) ? new ImageIcon(greyBG) : null;

        URL greyCircle = getClass().getResource("/Images/Elements/greyCircle.png");
        greyCircleIcon = (greyCircle != null) ? new ImageIcon(greyCircle) : null;

        URL greyRectangle = getClass().getResource("/Images/Elements/greyRectangle.png");
        greyRectangleIcon = (greyRectangle != null) ? new ImageIcon(greyRectangle) : null;
    }

    private void loadRoomTenants() {
        tenantsByRoom.clear();
        for (int i = 0; i < ROOM_BEDS.length; i++) {
            tenantsByRoom.add(new ArrayList<>());
            roomBookerIcons[i] = null;
        }

        List<Tenant> allTenants;
        try {
            allTenants = TenantCsvFileHandler.loadTenants();
        } catch (RuntimeException e) {
            allTenants = new ArrayList<>();
        }

        for (Tenant tenant : allTenants) {
            int roomIndex = roomIndexForBeds(tenant.getNumberOfBeds());
            if (roomIndex >= 0) {
                tenantsByRoom.get(roomIndex).add(tenant);
            }
        }

        for (int i = 0; i < ROOM_BEDS.length; i++) {
            List<Tenant> occupants = tenantsByRoom.get(i);
            if (!occupants.isEmpty()) {
                roomBookerIcons[i] = loadTenantSprite(occupants.get(0).getName());
            }
        }
    }

    private int roomIndexForBeds(int beds) {
        for (int i = 0; i < ROOM_BEDS.length; i++) {
            if (ROOM_BEDS[i] == beds) {
                return i;
            }
        }
        return -1;
    }

    private ImageIcon loadTenantSprite(String tenantName) {
        if (tenantName == null || tenantName.trim().isEmpty()) {
            return null;
        }
        int spriteNumber = spriteNumberForName(tenantName);
        URL sprite = getClass().getResource(
                "/Images/ChiikawasSprites/chiikawaHappy_" + spriteNumber + ".png"
        );
        return (sprite != null) ? new ImageIcon(sprite) : null;
    }

    private int spriteNumberForName(String tenantName) {
        Tenant matched = new ChiikawaFactory().createChiikawa(tenantName.trim());
        if (matched != null) {
            return matched.getSpriteNumber();
        }
        switch (tenantName.trim().toLowerCase()) {
            case "chiikawa": return 1;
            case "hachiware": return 2;
            case "usagi": return 3;
            case "momonga": return 4;
            case "furuhonya": return 5;
            case "rakko": return 6;
            case "shisa": return 7;
            case "kurimanju": return 8;
            default: return 1;
        }
    }

    private String formatStay(int monthsLeft) {
        if (monthsLeft <= 0) {
            return "Last Day";
        }
        return monthsLeft + (monthsLeft == 1 ? " Month" : " Months");
    }

    private String formatRoommatesSummary(List<Tenant> occupants) {
        if (occupants.size() <= 1) {
            return "None";
        }
        if (occupants.size() == 2) {
            return occupants.get(1).getName();
        }
        return occupants.get(1).getName() + " +" + (occupants.size() - 2) + " more";
    }



    private JPanel createRoomsPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
//                drawImage(g, computerIcon, this, -0.15, -0.2, 1.3, 1.2);
                drawImage(g, greyBGIcon, this, 0.27, 0.1, 0.58, 0.21);
                drawImage(g, greyBGIcon, this, 0.27, 0.35, 0.58, 0.21);
                drawImage(g, greyBGIcon, this, 0.27, 0.6, 0.58, 0.21);
                drawImage(g, greyCircleIcon, this, 0.143, 0.1, 0.12, 0.21);
                drawImage(g, greyCircleIcon, this, 0.143, 0.35, 0.12, 0.21);
                drawImage(g, greyCircleIcon, this, 0.143, 0.6, 0.12, 0.21);
                drawImage(g, roomBookerIcons[0], this, 0.143, 0.1, 0.12, 0.21);
                drawImage(g, roomBookerIcons[1], this, 0.143, 0.35, 0.12, 0.21);
                drawImage(g, roomBookerIcons[2], this, 0.143, 0.6, 0.12, 0.21);

            }
        };
    }

    private JPanel createInfoPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
//                drawImage(g, computerIcon, this, -0.15, -0.2, 1.3, 1.2);
                drawImage(g, greyRectangleIcon, this, 0.15, 0.1, 0.7, 0.69);

            }
        };
    }

    private void showRoomDetails(JPanel panel, int roomNumber, String roomType, List<Tenant> occupants) {
        panel.setLayout(null);

        boolean occupied = !occupants.isEmpty();
        String booker = occupied ? occupants.get(0).getName() : "Vacant";
        String stay = occupied ? formatStay(occupants.get(0).getMonthsLeft()) : "None";
        ImageIcon bookerSprite = occupied ? loadTenantSprite(booker) : null;

        JLabel title = new JLabel("ROOM " + roomNumber + " (" + roomType + ")");
        title.setFont(bakso.deriveFont(Font.PLAIN, 35f));
        title.setForeground(new Color(0x442B1B));
        panel.add(title);

        JLabel stayLbl = new JLabel("Stay Duration: " + stay);
        stayLbl.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        stayLbl.setForeground(new Color(0x442B1B));
        panel.add(stayLbl);

        JLabel bookerLbl = new JLabel("Booker: " + booker);
        bookerLbl.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        bookerLbl.setForeground(new Color(0x442B1B));
        panel.add(bookerLbl);
        JLabel bookerIcon = new JLabel(scaledSprite(bookerSprite, 100));
        panel.add(bookerIcon);

        JLabel roommatesLbl = new JLabel("Roommates:");
        roommatesLbl.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        roommatesLbl.setForeground(new Color(0x442B1B));
        panel.add(roommatesLbl);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        if (!occupied) {
            JLabel emptyRow = new JLabel("No tenants in this room.");
            emptyRow.setFont(bakso.deriveFont(Font.PLAIN, 26f));
            emptyRow.setForeground(new Color(0x6B5A4D));
            emptyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyRow.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            list.add(emptyRow);
        } else {
            for (Tenant tenant : occupants) {
                ImageIcon tenantSprite = loadTenantSprite(tenant.getName());
                JLabel row = new JLabel(
                        tenant.getName() + " (" + formatStay(tenant.getMonthsLeft()) + ")",
                        scaledSprite(tenantSprite, 140),
                        SwingConstants.LEFT
                );
                row.setFont(bakso.deriveFont(Font.PLAIN, 30f));
                row.setForeground(new Color(0x442B1B));
                row.setIconTextGap(30);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
                row.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
                list.add(row);
            }
        }

        JScrollPane scroll = new JScrollPane(list,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll);

        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                title.setBounds(scaled(panel, 0.18, 0.05, 0.64, 0.21));
                bookerIcon.setBounds(scaled(panel, 0.18, 0.165, 0.08, 0.2));
                bookerLbl.setBounds(scaled(panel, occupied ? 0.3 : 0.18, 0.20, occupied ? 0.52 : 0.64, 0.1));
                stayLbl.setBounds(scaled(panel, 0.18, 0.35, 0.64, 0.1));
                roommatesLbl.setBounds(scaled(panel, 0.18, 0.44, 0.6, 0.08));
                scroll.setBounds(scaled(panel, 0.2, 0.55, 0.6, 0.2));
            }
        });
    }

    private Icon scaledSprite(ImageIcon icon, int size) {
        if (icon == null) return null;
        return new ImageIcon(icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    private void showRoomScreen(JPanel panel) {
        panel.setLayout(null);

        JLabel[] roomLabels = new JLabel[3];
        JLabel[] stayLabels = new JLabel[3];
        JLabel[] bookerLabels = new JLabel[3];
        JLabel[] roommatesLabels = new JLabel[3];
        JLabel[] detailLabels = new JLabel[3];

        for (int i = 0; i < 3; i++) {
            List<Tenant> occupants = tenantsByRoom.get(i);
            boolean occupied = !occupants.isEmpty();

            roomLabels[i] = new JLabel("ROOM " + (i + 1) + " (" + ROOM_TYPES[i] + ")");
            roomLabels[i].setFont(bakso.deriveFont(Font.PLAIN, 28f));
            roomLabels[i].setForeground(new Color(0x442B1B));
            panel.add(roomLabels[i]);

            String stayText = occupied
                    ? "Stay Duration: " + formatStay(occupants.get(0).getMonthsLeft())
                    : "Stay Duration: None";
            stayLabels[i] = new JLabel(stayText);
            stayLabels[i].setFont(bakso.deriveFont(Font.PLAIN, 28f));
            stayLabels[i].setForeground(new Color(0x442B1B));
            panel.add(stayLabels[i]);

            String bookerText = occupied
                    ? "Booker: " + occupants.get(0).getName()
                    : "Booker: Vacant";
            bookerLabels[i] = new JLabel(bookerText);
            bookerLabels[i].setFont(bakso.deriveFont(Font.PLAIN, 28f));
            bookerLabels[i].setForeground(new Color(0x442B1B));
            panel.add(bookerLabels[i]);

            String roommatesText = "Roommates: " + formatRoommatesSummary(occupants);
            roommatesLabels[i] = new JLabel(roommatesText);
            roommatesLabels[i].setFont(bakso.deriveFont(Font.PLAIN, 28f));
            roommatesLabels[i].setForeground(new Color(0x442B1B));
            panel.add(roommatesLabels[i]);

            detailLabels[i] = new JLabel(
                    occupied ? "Click here for more details" : "Room is vacant",
                    SwingConstants.RIGHT
            );
            detailLabels[i].setFont(bakso.deriveFont(Font.PLAIN, 20f));
            detailLabels[i].setForeground(new Color(0x442B1B));
            panel.add(detailLabels[i]);
        }
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                for (int i = 0; i < 3; i++) {
                    double yOffset = i * 0.25;
                    roomLabels[i].setBounds(scaled(panel, 0.28, 0.05 + yOffset, 0.23, 0.21));
                    stayLabels[i].setBounds(scaled(panel, 0.52, 0.05 + yOffset, 0.31, 0.21));
                    bookerLabels[i].setBounds(scaled(panel, 0.28, 0.13 + yOffset, 0.23, 0.21));
                    roommatesLabels[i].setBounds(scaled(panel, 0.52, 0.13 + yOffset, 0.31, 0.21));
                    detailLabels[i].setBounds(scaled(panel, 0.52, 0.19 + yOffset, 0.31, 0.21));
                }
            }
        });
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RoomsScreen window = new RoomsScreen();
            window.setVisible(true);
        });
    }
}