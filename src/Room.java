import java.util.ArrayList;
import java.util.List;

public abstract class Room {

    private static int nextRoomNumber = 1;
    //    TransactionR tRecord;
    private final int roomNumber;
    private List<Tenant> isAvailable = new ArrayList<>();
    private int noOfBed;

    public Room(int noOfBed){
        this.noOfBed = noOfBed;
        this.roomNumber = nextRoomNumber++;
    }

    public int getRoomNumber(){
        return roomNumber;
    }

    public abstract String getTypeName();
    public abstract int getBaseFee();
    public abstract int getMonthlyFee();

    public int getTotalRent(int months) {
        return getBaseFee() + getMonthlyFee() * months;
    }

    public int getTenantSize(){
        return isAvailable.size();
    }

    public int getNoOfBed() {
        return noOfBed;
    }

    public void setTenants(List<Tenant> l){
        isAvailable = l;
    }

    public static class singleRoom extends Room {
        public singleRoom() {
            super(1);
        }
        public String getTypeName() { return "Single"; }
        public int getBaseFee() { return 40; }
        public int getMonthlyFee() { return 70; }
    }
    public static class doubleRoom extends Room {
        public doubleRoom(){
            super(2);
        }
        public String getTypeName() { return "Double"; }
        public int getBaseFee() { return 50; }
        public int getMonthlyFee() { return 80; }
    }
    public static class quadRoom extends Room {
        public quadRoom(){
            super(4);
        }
        public String getTypeName() { return "Quad"; }
        public int getBaseFee() { return 80; }
        public int getMonthlyFee() { return 120; }
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        for(Tenant p : isAvailable){
            sb.append(p.getName()+",");
        }
        return roomNumber + "," + noOfBed + "LDK,"+sb;
    }
}
