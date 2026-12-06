public class ChiikawaFactory {
    public Tenant createChiikawa(String name) {
        return switch (name) {
            case "Chiikawa" -> new Tenant.Chiikawa();
            case "Furuhonya" -> new Tenant.Furuhonya();
            case "Hachiware" -> new Tenant.Hachiware();
            case "Momonga" -> new Tenant.Momonga();
            case "Rakko" -> new Tenant.Rakko();
            case "Shisa" -> new Tenant.Shisa();
            case "Usagi" -> new Tenant.Usagi();
            case "Kurimanju" -> new Tenant.Kurimanju();
            default -> null;
        };
    }
}
