package at.ac.hcw;

public enum Template {
    AUSGEWOGEN("Ausgewogen", "je 25 %", Weights.equal()),
    STUDENT("Student:in", "Kultur, Lernen, Öffis", Weights.of(20, 40, 30, 10)),
    FAMILIE("Familie", "Parks, Spielplätze", Weights.of(30, 10, 20, 40)),
    RUHESUCHENDE("Ruhesuchende:r", "Viel Grün, wenig Trubel", Weights.of(55, 20, 15, 10));

    private final String label;
    private final String description;
    private final Weights weights;

    Template(String label, String description, Weights weights) {
        this.label = label;
        this.description = description;
        this.weights = weights;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }

    public Weights weights() {
        return weights;
    }
}
