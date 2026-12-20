package at.ac.hcw;

public enum Rating {
    SEHR_GUT(80),
    GUT(60),
    MITTEL(40),
    WENIG(20),
    KAUM(0);

    private final int minimum;

    Rating(int minimum) {
        this.minimum = minimum;
    }

    public static Rating of(int total) {
        for (Rating rating : values()) {
            if (total >= rating.minimum) {
                return rating;
            }
        }
        return KAUM;
    }
}
