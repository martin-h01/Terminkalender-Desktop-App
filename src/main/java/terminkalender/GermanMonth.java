package terminkalender;

public enum GermanMonth {
    Januar(1),
    Februar(2),
    März(3),
    April(4),
    Mai(5),
    Juni(6),
    Juli(7),
    August(8),
    September(9),
    Oktober   (10),
    November(11),
    Dezember(12);

    private final int monthNumber;

    GermanMonth(int monthNumber) {
        this.monthNumber = monthNumber;
    }

    public int getMonthNumber() {
        return monthNumber;
    }

    // You can add more methods if needed

    public static GermanMonth fromMonthNumber(int number) {
        for (GermanMonth month : values()) {
            if (month.getMonthNumber() == number) {
                return month;
            }
        }
        throw new IllegalArgumentException("Invalid month number: " + number);
    }
}

