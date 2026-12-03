import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        TenantCsvFileHandler.startFreshSession();

        SwingUtilities.invokeLater(
                startScreen::start
        );
    }
}