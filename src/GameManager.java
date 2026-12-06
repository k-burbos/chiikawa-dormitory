import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Random;

public class GameManager {
    private static final ArrayList<Tenant> tenants = new ArrayList<>();
    private static final ArrayList<Room> rooms = new ArrayList<>();
    private static final Random random = new Random();
    private static boolean running = true; // Richie, make ur exit button set this to false if pressed
    private static int points = 0;
    private static boolean gameOverState = false;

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

    public static boolean isGameOverState() {
        return gameOverState;
    }

    public static ArrayList<Room> getRooms(){return rooms;}

    public static void setGameOverState(boolean gameOverState) {
        GameManager.gameOverState = gameOverState;
        stop();
    }

    public static void stop() {
        running = false;
    }

    public static int getPoints() {
        return points;
    }

    public static void setPoints(int points) {
        if(points <= 0) GameManager.points = 0;
        else GameManager.points = points;
    }

    public static int getRoom(String s){
        if(s == "Single") return 0;
        else if(s == "Double") return 1;
        else return 2;
    }

    public static void setTenants(String requestedRoom, ArrayList<Tenant> Chii){
        GameManager.rooms.get(GameManager.getRoom(requestedRoom)).setTenants(Chii);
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

    public static void start() {
        running = true;
        gameOverState = false;
        points = 0;

        for (Room room : rooms) {
            room.setTenants(new ArrayList<>());
        }

        openNextScreen();
    }

    private static void openNextScreen() {
        if (!running) return;

        if (points < 0) {
            showGameOver();
            return;
        }

        try {
            JFrame screen = pickScreen();
            screen.setVisible(true);
            screen.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {

                    if (running && !gameOverState) {
                        openNextScreen();
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    null,
                    "Could not start the game: "
                            + e.getMessage(),
                    "Game Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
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

//            new startScreen().setVisible(true);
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
