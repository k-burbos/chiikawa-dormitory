import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Random;

public class GameManager {
    private static final ArrayList<Tenant> tenants = new ArrayList<>();
    public static final ArrayList<Room> rooms = new ArrayList<>();
    private static final Random random = new Random();
    private static boolean running = true; // Richie, make ur exit button set this to false if pressed
    private static int points = 0;

    static {
        ChiikawaFactory cf = new ChiikawaFactory();
        tenants.add(cf.createChiikawa("Chiikawa"));
        tenants.add(cf.createChiikawa("Hachiware"));
        tenants.add(cf.createChiikawa("Usagi"));
        tenants.add(cf.createChiikawa("Momonga"));
        tenants.add(cf.createChiikawa("Rakko"));
        tenants.add(cf.createChiikawa("Kurimanju"));
        tenants.add(cf.createChiikawa("Shisa"));
        tenants.add(cf.createChiikawa("Furuhonya"));

        rooms.add(new Room.singleRoom());
        rooms.add(new Room.doubleRoom());
        rooms.add(new Room.quadRoom());
    }

    public static void start() {
        openNextScreen();
    }

    public static void stop() {
        running = false;
    }

    public static int getPoints() {
        return points;
    }

    public static void setPoints(int points) {
        GameManager.points = points;
    }

    public static int getRoom(String s){
        if(s == "Single") return 0;
        else if(s == "Double") return 1;
        else return 2;
    }

    public static Room findRoom(String typeName) {
        for(Room r : rooms) if(r.getTypeName().equals(typeName)) return r;
        return null;
    }

    public static void addTenants(Tenant t){
        tenants.add(t);
    }

    public static Tenant getTenant(int n){
        return tenants.get(n);
    }


    private static void openNextScreen() {
        if (!running) return;

        if (points < 0) {
            showGameOver();
            return;
        }

        try {
            JFrame screen = pickScreen();

            screen.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    openNextScreen();
                }
            });

            screen.setVisible(true);
        } catch (Exception e) {
        }

        System.out.println(String.format("Points: %d", points));
    }

    private static void showGameOver() {
        try {
            TenantCsvFileHandler.resetFiles();
            points = 0;

            JOptionPane.showMessageDialog(
                    null,
                    "Game Over!\nTenant and transaction records were cleared "
                            + "for a new game.",
                    "Game Over",
                    JOptionPane.PLAIN_MESSAGE
            );

            new startScreen().setVisible(true);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    null,
                    "Game Over, but the records could not be cleared: "
                            + exception.getMessage(),
                    "Could Not Reset Game",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private static JFrame pickScreen() throws Exception{
        Tenant visitor = tenants.get(random.nextInt(tenants.size()));
        return new GameRunning(visitor, tenants, rooms);
    }
}
