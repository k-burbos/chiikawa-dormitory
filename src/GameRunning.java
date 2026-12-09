import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.ArrayList;
import java.io.InputStream; // need it for custom font
import java.util.Enumeration;
import java.util.Random; // makes each request for a room different

public class GameRunning extends JFrame{
    private static CardLayout cardLayout;
    private JPanel cardContainer;
    private JPanel baseScreen;
    private JPanel spriteEnter;
    private JPanel spriteTalks;
    private JPanel optionYesNo;
    private JLabel optnYes;
    private JLabel optnNo;
    private JLabel lblTalk;
    private JPanel noScreen;
    private JLabel lblNo;
    private JPanel yesScreen;
    private JLabel lblYes;
    private JPanel transactionScreen;
    private JLabel lblTransaction;
    private JPanel thankScreen;
    private JLabel lblThank;
    private JPanel rentScreen;
    private JLabel lblRent;
    private JPanel dayOverScreen;
    private boolean showOption = false;
    private boolean hoverYes = false;
    private boolean hoverNo = false;
    // This is the glide up function, so the kawas smoothly go up instead of suddenly appearing - BURBOS
    private static final double SPRITE_START_Y = 1.0; // starts off below screen
    private static final double SPRITE_END_Y = 0.209; // where they end up
    private static final int GLIDE_MS = 700; // how fast the kawas r going up
    private static final int POPUP_DELAY_MS = 2000;

    private double spriteYFrac = SPRITE_END_Y;
    private boolean gliding = false;
    private long glideStart;
    private Timer glideTimer;
    // glide down function for when they leave
    private double leaveYFrac = SPRITE_END_Y;
    private boolean leaving = false; // a flag so i know when to toggle off the speech bubble and stop clicking
    private Timer leaveTimer;
    private Font bakso;
    private boolean ending = false; // needs this flag cuz there was a bug where if chiikawa left after no option, they still come back for a second before gamescreen ends
    private final Random random = new Random(); // randomise the request
    private String requestedRoom;
    private int requestedMonths;
    private int randomPaymentOption;
    private Tenant visitor; // the sprite
    private ImageIcon askingSprite, sadSprite, happySprite;

    private ArrayList<Tenant> Chii;
    private ArrayList<Room> Rooms;


    public GameRunning(Tenant visitor, ArrayList<Tenant> tenants, ArrayList<Room> rooms) throws Exception{
        this.visitor = visitor;
        this.Chii = tenants;
        this.Rooms = rooms;

        askingSprite = loadSprite("Asking");
        sadSprite = loadSprite("Sad");
        happySprite = loadSprite("Happy");


        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        createUIComponents();
        cardContainer.add(baseScreen, "BaseScreen");
        cardContainer.add(spriteEnter, "SpriteEnter");
        cardContainer.add(spriteTalks, "SpriteTalks");
        cardContainer.add(optionYesNo, "OptionYesNo");
        cardContainer.add(noScreen, "NoScreen");
        cardContainer.add(yesScreen, "YesScreen");
        cardContainer.add(transactionScreen, "TransactionScreen");
        cardContainer.add(thankScreen, "ThankScreen");
        cardContainer.add(rentScreen, "RentScreen");
        cardContainer.add(dayOverScreen, "DayOverScreen");
        setContentPane(cardContainer);
//        setUndecorated(true);
//        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
//        GraphicsDevice device = env.getDefaultScreenDevice();
//        device.setFullScreenWindow(this);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setSize(1920, 1080);
        setResizable(false);
        setTitle("Chiikawa Dormitory");

        setFullScreen(true);
        enableEvents(AWTEvent.WINDOW_EVENT_MASK);
    }

    private enum WindowState { NORMAL, FULL_SCREEN }
    private WindowState windowState = WindowState.NORMAL;

    public void setFullScreen(boolean fullScreen)
    {
        GraphicsDevice device = GraphicsEnvironment
                .getLocalGraphicsEnvironment().getDefaultScreenDevice();

        if (fullScreen)
        {
            windowState = WindowState.FULL_SCREEN;   // set BEFORE going full screen
            dispose();
            setUndecorated(true);
            device.setFullScreenWindow(this);
        }
        else
        {
            device.setFullScreenWindow(null);
            dispose();
            setUndecorated(false);
            setVisible(true);
            windowState = WindowState.NORMAL;
        }
    }

    @Override
    protected void processWindowEvent(WindowEvent e)
    {
        if (e.getID() == WindowEvent.WINDOW_DEACTIVATED
                && windowState == WindowState.FULL_SCREEN)
        {
            return;   // swallow the event
        }

        super.processWindowEvent(e);   // everything else behaves normally
    }



    private void showGameOver() {
        try {
            TenantCsvFileHandler.resetFiles();

            String gameOver =
                    "Game Over!"
                            + "\n"
                            + "Total points: "
                            + GameManager.getPoints()
                            + "\n\n"
                            + "Thank you for playing Seratokawa! Uwa!";

            JOptionPane.showMessageDialog(
                    this,
                    gameOver,
                    "Game Over",
                    JOptionPane.PLAIN_MESSAGE
            );

            GameManager.setGameOverState(true);

            dispose();
            startScreen.start();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Game Over, but the CSV files could not be cleared: "
                            + exception.getMessage(),
                    "Could Not Reset Records",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void noOptionPoints(){
        ArrayList<String> guests = new ArrayList<>();
        guests.add(visitor.getName());
        for(String roommate : visitor.getRoommates(requestedRoom)) guests.add(roommate);
        if(roomIsTaken() || anyTenantAlreadyExists(guests.toArray(new String[0]))){
            GameManager.setPoints(GameManager.getPoints() + 1000);
        } else {
            JOptionPane.showMessageDialog(this, "There is an available room. \n-2000 Points");
            GameManager.setPoints(GameManager.getPoints() - 2000);
        }
        if(GameManager.getPoints() == 0) showGameOver();
    }

    private void showTransactionDialog() throws Exception{
        ButtonGroup bedrooms = new ButtonGroup();
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Choose number of bedrooms:"));
        for(Room r : GameManager.getRooms()) {
            JRadioButton button = new JRadioButton(r.getTypeName());
            bedrooms.add(button);
            panel.add(button);
        }

        panel.add(new JLabel("How many months?"));
        JTextField tf = new JTextField();
        panel.add(tf);

        JRadioButton cash = new JRadioButton("Cash");
        JRadioButton online = new JRadioButton("Online");
        ButtonGroup payments = new ButtonGroup();
        payments.add(cash);
        payments.add(online);

        panel.add(new JLabel("Payment method:"));
        panel.add(cash);
        panel.add(online);

        String requestedPayment = (randomPaymentOption == 1) ? "Online" : "Cash";

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    cardContainer,
                    panel,
                    "Transaction",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if(result != JOptionPane.OK_OPTION) return;
            String monthsText = tf.getText().trim();
            String roomChoice = getSelectedButtonText(bedrooms);
            String paymentChoice = getSelectedButtonText(payments);

            if(monthsText.isEmpty() || roomChoice == null || paymentChoice == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please fill in everything: rooms, months, and payment method."
                        );
                continue;
            }

            int months;
            try {
                months = Integer.parseInt(monthsText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Months must be a whole number.");
                continue;
            }

            if(months != requestedMonths
               || !roomChoice.equals(requestedRoom)
               || !paymentChoice.equals(requestedPayment)) {
                JOptionPane.showMessageDialog(this, "That is not what " + visitor.getName() + " asked for. Try again!");
                tf.setText("");
                bedrooms.clearSelection();
                payments.clearSelection();
                continue;
            }

            ArrayList<String> guests = new ArrayList<>();
            guests.add(visitor.getName());
            for(String roommate : visitor.getRoommates(requestedRoom)) guests.add(roommate);

            if(anyTenantAlreadyExists(guests.toArray(new String[0]))) {
                JOptionPane.showMessageDialog(
                        this,
                        "The Chiikawa/s already have a room. Your points have been deducted.\n-2000 Points",
                        "Already Checked In",
                        JOptionPane.PLAIN_MESSAGE
                );
                GameManager.setPoints(GameManager.getPoints() - 2000);
                if(GameManager.getPoints() == 0) showGameOver();
                cardLayout.show(cardContainer, "NoScreen");
                return;
            }

            if(roomIsTaken()){
                JOptionPane.showMessageDialog(
                        this,
                        "The room is already occupied. Your points have been deducted.\n-2000 Points",
                        "Room Occupied",
                        JOptionPane.PLAIN_MESSAGE
                );
                GameManager.setPoints(GameManager.getPoints() - 2000);
                if(GameManager.getPoints() == 0) showGameOver();
                cardLayout.show(cardContainer, "NoScreen");
                return;
            }

            GameManager.setTenants(requestedRoom, Chii);
            GameManager.setPoints(GameManager.getPoints() + 1000);

            boolean allCheckedIn = true;
            for(String name : guests) {
                boolean ok = Admin.checkInTenant(this, name, roomChoice, months, getTotalRent(), paymentChoice);
                if(!ok) allCheckedIn = false;
            }
            if(allCheckedIn) cardLayout.show(cardContainer, "ThankScreen");
            return;
        }
    }

    private String getSelectedButtonText(ButtonGroup buttonGroup) {
        for(Enumeration<AbstractButton> buttons = buttonGroup.getElements(); buttons.hasMoreElements();) {
            AbstractButton button = buttons.nextElement();

            if(button.isSelected()) return button.getText();
        }
        return null;
    }

    private boolean anyTenantAlreadyExists(String... names) {
        for(String name : names) {
            if(TenantCsvFileHandler.findTenantByName(name) != null) return true;
        }
        return false;
    }

    private boolean roomIsTaken() {
        int beds = GameManager.findRoom(requestedRoom).getNoOfBed();
        for(Tenant t : TenantCsvFileHandler.loadTenants()) {
            if(t.getNumberOfBeds() == beds) return true;
        }
        return false;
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

    private void startSpriteGlide() { // this changes the y of the sprite every 16ms
        if(glideTimer != null) glideTimer.stop(); // in case players keeps clicking so timer will not start twice
        spriteYFrac = SPRITE_START_Y;
        gliding = true;
        glideStart = System.currentTimeMillis();

        glideTimer = new Timer(16, e -> { // every 16ms, runs this code
            double t = (System.currentTimeMillis() - glideStart) / (double) GLIDE_MS;
            if(t >= 1) { // keeps it from overshooting and stops the timer
                t = 1;
                gliding = false;
                glideTimer.stop();
            }
            double eased = 1 - Math.pow(1 - t, 3);
            spriteYFrac = SPRITE_START_Y + (SPRITE_END_Y - SPRITE_START_Y) * eased;
            spriteEnter.repaint(); // makes it so that the sprite reappears, otherwise, visually, nothing happens
        });
        glideTimer.start();
    }

    private void startSpriteLeave(JPanel screen, JLabel label, String nextCard) {
        if(leaving) return; // if its already leaving, ignore any clicks
        leaving = true;
        label.setVisible(false); // Rich's thank you text disappears
        long start = System.currentTimeMillis();

        leaveTimer = new Timer(16, e -> {
            double t = (System.currentTimeMillis() - start) / (double) GLIDE_MS;
            if (t > 1) t = 1;
            double eased = t * t * t; // basically the transition, just makes it speed up
            leaveYFrac = SPRITE_END_Y + (SPRITE_START_Y - SPRITE_END_Y) * eased;
            screen.repaint();

            if (t >= 1) {
                leaveTimer.stop();
                leaving = false;
                leaveYFrac = SPRITE_END_Y;
                label.setVisible(true);
                cardLayout.show(cardContainer, nextCard); // had to change this one kasi they leave at no and after thank you

                ending = true;
                Timer popupTimer = new Timer(POPUP_DELAY_MS,ev -> {
                    lblRent.setVisible(false);
                    JOptionPane.showMessageDialog(
                            this,
                            Admin.endDay(),
                            "Record of Tenants",
                            JOptionPane.PLAIN_MESSAGE
                    );
                    dispose();
                });
                popupTimer.setRepeats(false);
                popupTimer.start();
            }
        });
        leaveTimer.start();
    }

    private int getTotalRent(){
        return GameManager.findRoom(requestedRoom).getTotalRent(requestedMonths);
    }

    int chooseRandomPayment() {
        switch (random.nextInt(2)){
            case 0 : return 0;
            default: return 1;
        }
    }

    private void pickRandomRequest() {
        requestedMonths = random.nextInt(6) + 1;
        String monthText = (requestedMonths == 1) ? "1 month" : requestedMonths + " months";
        randomPaymentOption = chooseRandomPayment();

        Room room = GameManager.getRooms().get(random.nextInt(GameManager.getRooms().size()));
        requestedRoom = room.getTypeName();
        String bedrooms = numberWord(room.getNoOfBed()) + (room.getNoOfBed() == 1 ? " bedroom" : " bedrooms");

        lblTalk.setText(bubbleText(visitor.getTalkLine(requestedRoom)));
        lblTransaction.setText(bubbleText(visitor.getTransactionLine(bedrooms, monthText,randomPaymentOption == 1)));
        lblYes.setText(bubbleText(visitor.getYesLine()));
        lblNo.setText(bubbleText(visitor.getNoLine()));
        lblThank.setText(bubbleText(visitor.getThankLine()));
        lblRent.setText(visitor.getName() + " has paid PHP " + getTotalRent() + " for rent.");
    }

    private ImageIcon loadSprite(String mood) {
        URL url = getClass().getResource("/Images/ChiikawasSprites/chiikawa" + mood + "_" + visitor.getSpriteNumber() + ".png");
        return (url != null) ? new ImageIcon(url) : null;
    }

    private String numberWord(int n) {
        switch (n) {
            case 1: return "one";
            case 2: return "two";
            case 4: return "four";
            default: return String.valueOf(n);
        }
    }
    private Font loadBakso() { // allows me to use the new font, used this in startScreen too
        try (InputStream is = getClass().getResourceAsStream("/Fonts/PixelifySans-Bold.ttf")) {
            if(is == null) throw new Exception("Font file not found");
            Font f = Font.createFont(Font.TRUETYPE_FONT, is);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            e.printStackTrace();
            return new Font("Arial",Font.BOLD, 24);
        }
    }
    private Rectangle bubbleBounds(JComponent p) { // making this so that there's a box around the speech bubble, text won't go anywhere but there
        return scaled(p, 0.335, 0.10, 0.215, 0.20);
    }

    private String bubbleText(String s) {
        return "<html><center>" + s + "</center></html>"; // wraps the text so the text won't cut off
    }

    private Rectangle xBtnBounds(JPanel p){
        return new Rectangle(
                (int) (p.getWidth()  * 0.95),
                (int) (p.getHeight() * 0.02),
                (int) (p.getWidth()  * 0.03),
                (int) (p.getHeight() * 0.05));
    }

    private void addXClick(
            JPanel panel,
            Runnable action
    ) {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (xBtnBounds(panel).contains(e.getPoint())) {
                    try {
                        // clear tenants.csv and transactions.cs
                        showGameOver();
                        action.run();
                    } catch (RuntimeException exception) {
                        JOptionPane.showMessageDialog(
                                GameRunning.this,
                                "Could not clear the game records: "
                                        + exception.getMessage(),
                                "Could Not Exit Game",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        });
    }

    private void showOption(JPanel panel) {
        panel.setLayout(null);

        JLabel lblOptionsLocal = new JLabel("OPTIONS");
        lblOptionsLocal.setFont(bakso.deriveFont(Font.PLAIN, 30f));
        lblOptionsLocal.setForeground(Color.BLACK);
        panel.add(lblOptionsLocal);

        JLabel lblShowRecordsLocal = new JLabel("Show Records");
        lblShowRecordsLocal.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblShowRecordsLocal.setForeground(Color.BLACK);
        lblShowRecordsLocal.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        panel.add(lblShowRecordsLocal);

        JLabel lblShowRoomsLocal = new JLabel("Show Rooms");
        lblShowRoomsLocal.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblShowRoomsLocal.setForeground(Color.BLACK);
        lblShowRoomsLocal.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        panel.add(lblShowRoomsLocal);

        // Opens the records popup when "Show Records" is clicked.
        lblShowRecordsLocal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showRecordsDialog();
            }
        });

        // Opens the existing RoomsScreen when "Show Rooms" is clicked.
        lblShowRoomsLocal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showRoomsDialog();
            }
        });

        // Initial positions.
        lblOptionsLocal.setBounds(
                scaled(panel, 0.13, 0.50, 0.10, 0.04)
        );
        lblShowRecordsLocal.setBounds(
                scaled(panel, 0.19, 0.52, 0.23, 0.06)
        );
        lblShowRoomsLocal.setBounds(
                scaled(panel, 0.19, 0.59, 0.23, 0.06)
        );

        // Update positions when the window size changes.
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblOptionsLocal.setBounds(
                        scaled(panel, 0.13, 0.55, 0.10, 0.04)
                );
                lblShowRecordsLocal.setBounds(
                        scaled(panel, 0.11, 0.62, 0.23, 0.06)
                );
                lblShowRoomsLocal.setBounds(
                        scaled(panel, 0.11, 0.69, 0.23, 0.06)
                );
            }
        });
    }

    private void showRecordsDialog() {
        try {
            java.util.List<Tenant> tenants =
                    TenantCsvFileHandler.loadTenants();

            java.util.List<TenantCsvFileHandler.TransactionEntry>
                    transactions =
                    TenantCsvFileHandler.loadTransactions();

            Object[][] tenantRows =
                    new Object[Math.max(tenants.size(), 1)][4];

            if (tenants.isEmpty()) {
                tenantRows[0] = new Object[]{
                        "No current tenants",
                        "-",
                        "-",
                        "-"
                };
            } else {
                for (int index = 0; index < tenants.size(); index++) {
                    Tenant tenant = tenants.get(index);

                    tenantRows[index] = new Object[]{
                            tenant.getName(),

                            tenant.getNumberOfBeds()
                                    + (tenant.getNumberOfBeds() == 1
                                    ? " bed"
                                    : " beds"),

                            tenant.getMonthsLeft()
                                    + (tenant.getMonthsLeft() == 1
                                    ? " month"
                                    : " months"),

                            String.format(
                                    "PHP %.2f",
                                    tenant.getBill()
                            )
                    };
                }
            }

            Object[][] transactionRows =
                    new Object[Math.max(transactions.size(), 1)][6];

            if (transactions.isEmpty()) {
                transactionRows[0] = new Object[]{
                        "No transactions yet",
                        "-",
                        "-",
                        "-",
                        "-",
                        "-"
                };
            } else {
                for (
                        int index = 0;
                        index < transactions.size();
                        index++
                ) {
                    TenantCsvFileHandler.TransactionEntry transaction =
                            transactions.get(index);

                    transactionRows[index] = new Object[]{
                            transaction.getTenantName(),

                            transaction.getNumberOfBeds()
                                    + (transaction.getNumberOfBeds() == 1
                                    ? " bed"
                                    : " beds"),

                            transaction.getMonthsLeft()
                                    + (transaction.getMonthsLeft() == 1
                                    ? " month"
                                    : " months"),

                            String.format(
                                    "PHP %.2f",
                                    transaction.getAmount()
                            ),

                            transaction.getPaymentMethod(),

                            transaction.getDateTime()
                                    .toString()
                                    .replace('T', ' ')
                    };
                }
            }

            JTable tenantTable = createRecordsTable(
                    tenantRows,
                    new String[]{
                            "Tenant",
                            "Room",
                            "Stay Left",
                            "Balance"
                    }
            );

            JTable transactionTable = createRecordsTable(
                    transactionRows,
                    new String[]{
                            "Tenant",
                            "Room",
                            "Stay",
                            "Amount",
                            "Payment",
                            "Date"
                    }
            );


            JTabbedPane tabs = new JTabbedPane();

            tabs.setFont(
                    bakso.deriveFont(Font.PLAIN, 18f)
            );

            tabs.addTab(
                    "Current Tenants (" + tenants.size() + ")",
                    createRecordsPanel(
                            tenantTable,
                            "Tenants currently staying in the dormitory"
                    )
            );

            tabs.addTab(
                    "Transactions (" + transactions.size() + ")",
                    createRecordsPanel(
                            transactionTable,
                            "Complete rent payment history"
                    )
            );

            tabs.setPreferredSize(
                    new Dimension(950, 520)
            );

            JOptionPane.showMessageDialog(
                    this,
                    tabs,
                    "Dormitory Records",
                    JOptionPane.PLAIN_MESSAGE
            );
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load the records: "
                            + exception.getMessage(),
                    "Records Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showRoomsDialog() {
        RoomsScreen roomsScreen = new RoomsScreen();
        JPanel roomsPanel =
                roomsScreen.detachContentPanel();

        JDialog dialog = new JDialog(
                this,
                "Dormitory Rooms",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        try {
            dialog.setDefaultCloseOperation(
                    WindowConstants.DISPOSE_ON_CLOSE
            );

            dialog.setContentPane(roomsPanel);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } finally {
            dialog.dispose();
            roomsScreen.dispose();
        }
    }

    private JTable createRecordsTable(
            Object[][] rows,
            String[] columns
    ) {
        JTable table = new JTable(
                new javax.swing.table.DefaultTableModel(
                        rows,
                        columns
                ) {
                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                }
        );

        table.setFont(bakso.deriveFont(Font.PLAIN, 16f));

        table.getTableHeader().setFont(bakso.deriveFont(Font.PLAIN, 16f));

        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xE6DDD3));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setFillsViewportHeight(true);

        table.getTableHeader()
                .setReorderingAllowed(false);

        return table;
    }

    private JPanel createRecordsPanel(
            JTable table,
            String description
    ) {
        JPanel panel = new JPanel(
                new BorderLayout(0, 12)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        16,
                        12,
                        12,
                        12
                )
        );

        JLabel descriptionLabel =
                new JLabel(description);

        descriptionLabel.setFont(bakso.deriveFont(Font.PLAIN, 15f));

        descriptionLabel.setForeground(
                new Color(0x6B5A4D)
        );

        JScrollPane scrollPane =
                new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(0xD7C7B8)
                )
        );

        panel.add(
                descriptionLabel,
                BorderLayout.NORTH
        );

        panel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        return panel;
    }

    private boolean onX(JPanel p, MouseEvent e){
        return xBtnBounds(p).contains(e.getPoint());
    }

    private void createUIComponents() throws Exception{
        // font
        bakso = loadBakso();
        // background
        URL bg = getClass().getResource("/Images/Backgrounds/bgBaseScreen.png");
        ImageIcon bgIcon = (bg != null) ? new ImageIcon(bg) : null;

        //sprite
        URL tableUrl = getClass().getResource("/Images/Elements/bsTable.png");
        ImageIcon tableIcon = (tableUrl != null) ? new ImageIcon(tableUrl) : null;

        URL computerUrl = getClass().getResource("/Images/Elements/bsComputer.png");
        ImageIcon computerIcon = (computerUrl != null) ? new ImageIcon(computerUrl) : null;

        URL chatHead = getClass().getResource("/Images/Elements/bsChatHead.png");
        ImageIcon chatHeadIcon = (chatHead != null) ? new ImageIcon(chatHead) : null;

        URL optionBtn = getClass().getResource("/Images/Elements/bsButton.png");
        ImageIcon optionBtnIcon = (optionBtn != null) ? new ImageIcon(optionBtn) : null;

        URL Xbtn = getClass().getResource("/Images/X.png");
        ImageIcon XbtnIcon = (Xbtn != null) ? new ImageIcon(Xbtn) : null;

        URL pcBtnOptions = getClass().getResource("/Images/Elements/pcBtnOption.png");
        ImageIcon pcBtnIcon = (pcBtnOptions != null) ? new ImageIcon(pcBtnOptions) : null;

        URL optionBtnHover = getClass().getResource("/Images/Elements/bsButtonHover.png");
        ImageIcon optionBtnHoverIcon = (optionBtnHover != null) ? new ImageIcon(optionBtnHover) : null;

        baseScreen = new JPanel(){

            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);

            }
        };


        baseScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(onX(baseScreen, e)) return;
                if(ending) return; // fixed the bug of chiikawa gliding up if you say no
                pickRandomRequest();
                cardLayout.show(cardContainer, "SpriteEnter");
                startSpriteGlide();
            }
        });

        spriteEnter = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, askingSprite, this, 0.457, spriteYFrac, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);

            }
        };


//
        spriteEnter.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(gliding) return;
                cardLayout.show(cardContainer, "SpriteTalks");
            }
        });
//
//
        spriteTalks = new JPanel(){
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, askingSprite, this, 0.457, 0.209, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                if (showOption) {
                    drawImage(g, hoverYes ? optionBtnHoverIcon : optionBtnIcon, this, 0.224, 0.827, 0.200, 0.110);
                    drawImage(g, hoverNo  ? optionBtnHoverIcon : optionBtnIcon, this, 0.526, 0.827, 0.200, 0.110);
                }
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };



        spriteTalks.setLayout(null);

        lblTalk = new JLabel(bubbleText("Uuww... I'd like to live with Momonga!"));
        lblTalk.setHorizontalAlignment(SwingConstants.CENTER);
        lblTalk.setVerticalAlignment(SwingConstants.CENTER);
        lblTalk.setFont(bakso.deriveFont(Font.PLAIN, 28f));
        lblTalk.setForeground(Color.BLACK);
        spriteTalks.add(lblTalk);

        optnYes = new JLabel("YES", SwingConstants.CENTER);
        optnYes.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblTalk.setForeground(new Color(0x301B1E));
        optnYes.setVisible(false);
        spriteTalks.add(optnYes);

        optnNo = new JLabel("NO", SwingConstants.CENTER);
        optnNo.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblTalk.setForeground(new Color(0x301B1E));
        optnNo.setVisible(false);
        spriteTalks.add(optnNo);

        optnYes.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hoverYes = true;  spriteTalks.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hoverYes = false; spriteTalks.repaint(); }
        });

        //change color txt when hovered
        optnYes.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                optnYes.setForeground(Color.WHITE);   // hover color
            }
            @Override public void mouseExited(MouseEvent e) {
                optnYes.setForeground(new Color(0x301B1E));           // back to normal
            }
        });


        optnNo.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hoverNo = true;  spriteTalks.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hoverNo = false; spriteTalks.repaint(); }
        });

        optnNo.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                optnNo.setForeground(Color.WHITE);   // hover color
            }
            @Override public void mouseExited(MouseEvent e) {
                optnNo.setForeground(new Color(0x301B1E));           // back to normal
            }
        });


        spriteTalks.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblTalk.setBounds(bubbleBounds(spriteTalks));
                optnYes.setBounds(scaled(optionYesNo, 0.224, 0.787, 0.200, 0.180));
                optnNo.setBounds(scaled(optionYesNo, 0.526, 0.787, 0.200, 0.180));
            }
        });

        spriteTalks.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(!showOption){
                    showOption = true;
                    optnNo.setVisible(true);
                    optnYes.setVisible(true);
                    spriteTalks.repaint();
                }
            }
        });

        //no screen
        optnNo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showOption = false;
                optnNo.setVisible(false);
                optnYes.setVisible(false);
                cardLayout.show(cardContainer, "NoScreen");
                noOptionPoints();
            }
        });

        noScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, sadSprite, this, 0.457, leaveYFrac, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);

                drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                if(!leaving) drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);

            }
        };



        noScreen.setLayout(null);
        lblNo = new JLabel(bubbleText("...uww..."));
        lblNo.setHorizontalAlignment(SwingConstants.CENTER);
        lblNo.setVerticalAlignment(SwingConstants.CENTER);
        lblNo.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblNo.setForeground(Color.BLACK);
        noScreen.add(lblNo);

        noScreen.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblNo.setBounds(bubbleBounds(noScreen));
            }
        });

        noScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                startSpriteLeave(noScreen, lblNo, "BaseScreen");
            }
        });
        //yes screen

        optnYes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showOption = false;
                optnNo.setVisible(false);
                optnYes.setVisible(false);
                cardLayout.show(cardContainer, "YesScreen");
            }
        });

        yesScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, happySprite, this, 0.457, 0.209, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };

        yesScreen.setLayout(null);
        lblYes = new JLabel(bubbleText("yay uwa!"));
        lblYes.setHorizontalAlignment(SwingConstants.CENTER);
        lblYes.setVerticalAlignment(SwingConstants.CENTER);
        lblYes.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblYes.setForeground(Color.BLACK);
        yesScreen.add(lblYes);

        yesScreen.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblYes.setBounds(bubbleBounds(yesScreen));
            }
        });


        //transaction screen
        yesScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardContainer, "TransactionScreen");
            }
        });

        transactionScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, happySprite, this, 0.457, 0.209, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };

        transactionScreen.setLayout(null);
        lblTransaction = new JLabel(bubbleText("i want two bedrooms for 2 months! uwa"));
        lblTransaction.setHorizontalAlignment(SwingConstants.CENTER);
        lblTransaction.setVerticalAlignment(SwingConstants.CENTER);
        lblTransaction.setFont(bakso.deriveFont(Font.PLAIN, 20f));
        lblTransaction.setForeground(Color.BLACK);
        transactionScreen.add(lblTransaction);

        transactionScreen.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblTransaction.setBounds(bubbleBounds(transactionScreen));
            }
        });

        transactionScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    showTransactionDialog();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        thankScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, happySprite, this, 0.457, leaveYFrac, 0.463, 0.747);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);

                if (!leaving) drawImage(g, chatHeadIcon, this, 0.136, -0.074, 0.585, 0.644);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };

        thankScreen.setLayout(null);
        lblThank = new JLabel(bubbleText("Thank you!"));
        lblThank.setHorizontalAlignment(SwingConstants.CENTER);
        lblThank.setVerticalAlignment(SwingConstants.CENTER);
        lblThank.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblThank.setForeground(Color.BLACK);
        thankScreen.add(lblThank);

        thankScreen.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblThank.setBounds(bubbleBounds(thankScreen));
            }
        });

        thankScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                startSpriteLeave(thankScreen, lblThank, "RentScreen");
            }
        });

        rentScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };

        rentScreen.setLayout(null);
        lblRent = new JLabel("Chiikawa has paid [totalfee] for rent."); // temporary
        lblRent.setFont(bakso.deriveFont(Font.PLAIN, 24f));
        lblRent.setForeground(Color.BLACK);
        rentScreen.add(lblRent);

        rentScreen.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblRent.setBounds(scaled(rentScreen,0, -0.450, 1, 1));
            }
        });

        rentScreen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(ending)return; // fixes chiikawa bug too
                cardLayout.show(cardContainer, "DayOverScreen");
            }
        });

        dayOverScreen = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawImage(g, bgIcon, this, 0, 0, 1, 1);
                drawImage(g, tableIcon, this, 0, 0, 1, 1);
                drawImage(g, computerIcon, this, 0, 0, 1, 1);
                drawImage(g, XbtnIcon, this, 0.95, 0.02, 0.03, 0.05);
                drawImage(g, pcBtnIcon, this, 0.06, 0.62, 0.23, 0.06);
                drawImage(g, pcBtnIcon, this, 0.06, 0.69, 0.23, 0.06);
            }
        };

        JPanel[] screens = {baseScreen, spriteEnter, spriteTalks, noScreen,
                yesScreen, transactionScreen, thankScreen, rentScreen, dayOverScreen};

        for(JPanel sc: screens){
            showOption(sc);
        }

        for(JPanel s:screens){
            addXClick(s, ()-> {
                for (java.awt.event.WindowListener wl : getWindowListeners()) {
                    removeWindowListener(wl);   // stops GameManager from opening the next screen
                }
//                new startScreen().setVisible(true);
                dispose();
            });
        }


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

}
