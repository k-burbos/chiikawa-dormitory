public class Tenant extends Chiikawas {
    private Room roomNumber;
    private double bill;
    private int numberOfBeds;
    private int monthsLeft;
    private TransactionR transactionRecord;

    public Tenant(String name, Room roomNumber) {
        super(name);
        this.roomNumber = roomNumber;
        this.bill = 0;
        this.numberOfBeds = 1;
        this.monthsLeft = 0;
        this.transactionRecord = new TransactionR();
    }

    public Tenant(String name) {
        super(name);
    }

    public Tenant(String name, int numberOfBeds, int monthsLeft) {
        super(name);
        this.roomNumber = null;
        this.bill = 0;
        this.numberOfBeds = numberOfBeds;
        this.monthsLeft = monthsLeft;
        this.transactionRecord = new TransactionR();
    }

    public double getBill() {
        return bill;
    }

    public void receiveBill(double bill) {
        if (bill < 0) {
            throw new IllegalArgumentException("Bill cannot be negative.");
        }

        this.bill = bill;
    }

    public Room getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(Room roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getNumberOfBeds() {
        return numberOfBeds;
    }

    public void setNumberOfBeds(int numberOfBeds) {
        if (numberOfBeds <= 0) {
            throw new IllegalArgumentException(
                    "Number of beds must be greater than zero.");
        }

        this.numberOfBeds = numberOfBeds;
    }

    public int getMonthsLeft() {
        return monthsLeft;
    }

    public void setMonthsLeft(int monthsLeft) {
        if (monthsLeft < 0) {
            throw new IllegalArgumentException(
                    "Months left cannot be negative.");
        }

        this.monthsLeft = monthsLeft;
    }

    public TransactionR getTransactionRecord() {
        return transactionRecord;
    }

    public void setTransactionRecord(TransactionR transactionRecord) {
        this.transactionRecord = transactionRecord == null
                ? new TransactionR()
                : transactionRecord;
    }

    public void payRent(double amount) {
        payRent(amount, new Cash());
    }

    public void payRent(double amount, Payment payment) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be null.");
        }

        if (amount > bill) {
            throw new IllegalArgumentException(
                    "Payment cannot exceed the tenant's bill.");
        }

        bill -= amount;

        Transaction transaction =
                new Transaction(this, amount, payment);

        transactionRecord.addTransaction(transaction);
        transaction.processPayment();

        TenantCsvFileHandler.saveTransaction(
                getName(),
                numberOfBeds,
                monthsLeft,
                amount,
                payment.pay()
        );

        TenantCsvFileHandler.updateTenant(this);
    }

    // these are defaults
    public int getSpriteNumber() {
        return 1;
    }

    public String getTalkLine(String roomType) {
        return "Hi! I'd like a " + roomType + " room, please!";
    }

    public String getTransactionLine(String bedrooms, String months, boolean online) {
        String payment = online ? " I'll pay online." : " I'll pay in cash.";
        return "I want a " + bedrooms + " for " + months + "!" + payment;
    }

    public String getYesLine() {
        return "Yay!";
    }

    public String getNoLine() {
        return "Oh, okay...";
    }

    public String getThankLine() {
        return "Thank you!";
    }

    public String[] getRoommates(String roomType) {
        return new String[0]; // just means no one moves in
    }

    @Override
    public String toString() {
        return getName() + "," +
                numberOfBeds + "," +
                monthsLeft + "," +
                bill;
    }


    public static class Chiikawa extends Tenant {
        public Chiikawa() {
            super("Chiikawa");
        }

        public int getSpriteNumber() {
            return super.getSpriteNumber();
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Uuww... I'd like a room all to myself...!";
                case "Double" :
                    return "Uw.. I'd like to live with my best friend, Hachiware!";
                default:
                    return "I want to live with three of my friends: Usagi, Rakko, and Hachiware!";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " I'll pay online...!" : " Mhm! I'll pay cash!";
            return "I want " + bedrooms + " for " + months + "! Uwa!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Yay! Uwa!";
        }

        @Override
        public String getNoLine() {
            return "...uww...";
        }

        @Override
        public String getThankLine() {
            return "Thank you..!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Hachiware"};
                default:
                    return new String[]{"Hachiware", "Usagi", "Rakko"};
            }
        }
    }

    public static class Furuhonya extends Tenant {
        public Furuhonya() {
            super("Furuhonya");
        }

        public int getSpriteNumber() {
            return 5;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Hello..! I'd like one bedroom..!";
                case "Double" :
                    return "Hello... I'd like two bedrooms for me and Momonga..!";
                default:
                    return "Hello..! I'll stay with my friends: Momonga, Chiikawa, and Hachiware!";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " Yay! I'll pay online." : " O - Okay! I'll pay with cash..";
            return "I want " + bedrooms + " for " + months + "! Uwa!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Mmhm!";
        }

        @Override
        public String getNoLine() {
            return "O - oh...";
        }

        @Override
        public String getThankLine() {
            return "Thank you...!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Momonga"};
                default:
                    return new String[]{"Momonga", "Chiikawa", "Hachiware"};
            }
        }
    }

    public static class Rakko extends Tenant {
        public Rakko() {
            super("Rakko");
        }

        public int getSpriteNumber() {
            return 6;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Greetings, I'd like one bedroom for myself.";
                case "Double" :
                    return "Greetings, I would like two bedrooms for me and Hachiware.";
                default:
                    return "Greetings, I'd like four bedrooms for Usagi, Chiikawa, Hachiware, and me.";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " Thank you. I'll pay online." : " Thank you. I will pay cash.";
            return "I want " + bedrooms + " for " + months + "! Uwa!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Thank you.";
        }

        @Override
        public String getNoLine() {
            return "I understand.";
        }

        @Override
        public String getThankLine() {
            return "Again, thank you.";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Hachiware"};
                default:
                    return new String[]{"Usagi", "Chiikawa", "Hachiware"};
            }
        }
    }

    public static class Kurimanju extends Tenant {
        public Kurimanju() {
            super("Kurimanju");
        }

        public int getSpriteNumber() {
            return 8;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Hmh. (One bedroom)";
                case "Double" :
                    return "Haaahhh... (Two bedrooms, Shisa)";
                default:
                    return "*gulp* (four bedrooms, Chiikawa, Shisa, Hachiware)";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " *gulp* (online)" : " *gulp* (cash)";
            return "I want " + bedrooms + " for " + months + "! Uwa!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Hmh!";
        }

        @Override
        public String getNoLine() {
            return "..";
        }

        @Override
        public String getThankLine() {
            return "Haaa...!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Kurimanju"};
                default:
                    return new String[]{"Kurimanju", "Chiikawa", "Hachiware"};
            }
        }
    }

    public static class Shisa extends Tenant {
        public Shisa() {
            super("Shisa");
        }

        public int getSpriteNumber() {
            return 7;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Hi.. I'd like one room..";
                case "Double" :
                    return "Hello.. I would like a room for me and Kurimanju..";
                default:
                    return "Hello, I would... like a room for me, Kurimanju, Chiikawa, and Hachiware..";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " Thanks... I'll pay online." : " Thanks... I'll pay cash.";
            return "I want " + bedrooms + " for " + months + "! Uwa!" + payment;
        }

        @Override
        public String getYesLine() {
            return "!!";
        }

        @Override
        public String getNoLine() {
            return "Oh.. okay.";
        }

        @Override
        public String getThankLine() {
            return "Thank you...!!!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Kurimanju"};
                default:
                    return new String[]{"Kurimanju", "Chiikawa", "Hachiware"};
            }
        }
    }

    public static class Hachiware extends Tenant {
        public Hachiware() {
            super("Hachiware");
        }
        public int getSpriteNumber() {
            return 2;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Hehe, I'd like a room all to myself!";
                case "Double" :
                    return "Hi! I'd like to live with my bestfriend, Chiikawa!";
                default:
                    return "Hi, hi! I want to live with three of my friends, Chiikawa, Usagi and Rakko!";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " I will pay online..!" : " Yayay! I'll pay in cash!";
            return "I want " + bedrooms + " for " + months + "!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Aha!";
        }

        @Override
        public String getNoLine() {
            return "Oh, sorry...";
        }

        @Override
        public String getThankLine() {
            return "Ehe, thank you!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Chiikawa"};
                default:
                    return new String[]{"Chiikawa", "Usagi", "Rakko"};
            }
        }
    }

    public static class Usagi extends Tenant {
        public Usagi() {
            super("Usagi");
        }

        public int getSpriteNumber() {
            return 3;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Una yaha yaha! (One. For me)";
                case "Double" :
                    return "Prrttt yahha yahha! (Two. With Chiikawa)";
                default:
                    return "U u uyaha prrtya! (Four. With Chiikawa, Hachiware, and Rakko)";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " Una (online)" : " Yaha (cash)";
            return "Yaha yaha! " + bedrooms + " una (" + months + ")!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Nyahaaaaa!";
        }

        @Override
        public String getNoLine() {
            return "Una.";
        }

        @Override
        public String getThankLine() {
            return "Nya!";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Chiikawa"};
                default:
                    return new String[]{"Chiikawa", "Hachiware", "Rakko"};
            }
        }
    }

    public static class Momonga extends Tenant {
        public Momonga(){
            super("Momonga");
        }

        public int getSpriteNumber() {
            return 4;
        }

        @Override
        public String getTalkLine(String roomType) {
            switch(roomType) {
                case "Single" :
                    return "Mwehehe... give me one bedroom.";
                case "Double" :
                    return "Heh, call me cute. I want two bedrooms, with the crab one.";
                default:
                    return "Hmph, I'll stay with the hamster, cat, and that ... bunny.";
            }
        }

        @Override
        public String getTransactionLine(String bedrooms, String months, boolean online)  {
            String payment = online ? " Heh. I'll pay online." : " Hehe. I'll pay with these things..";
            return "Heh. I want  " + bedrooms + " for " + months + "!" + payment;
        }

        @Override
        public String getYesLine() {
            return "Mwehe.";
        }

        @Override
        public String getNoLine() {
            return "Shaaa...!!";
        }

        @Override
        public String getThankLine() {
            return "Hmph.";
        }

        @Override
        public String[] getRoommates(String roomType) {
            switch(roomType) {
                case "Single":
                    return new String[0];
                case "Double" :
                    return new String[]{"Furuhonya"};
                default:
                    return new String[]{"Chiikawa", "Hachiware", "Usagi"};
            }
        }
    }
}