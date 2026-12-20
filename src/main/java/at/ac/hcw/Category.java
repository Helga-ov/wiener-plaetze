package at.ac.hcw;

public enum Category {
    GRUEN("Grün", 8),
    KULTUR("Kultur & Lernen", 5),
    OEFFI("Öffi", 9),
    SPIELEN("Spielen", 6);

    private final String label;
    private final int targetCount;

    Category(String label, int targetCount) {
        this.label = label;
        this.targetCount = targetCount;
    }

    public String label() {
        return label;
    }

    public int targetCount() {
        return targetCount;
    }
}
