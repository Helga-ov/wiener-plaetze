package at.ac.hcw;

public record Stop(String id, String name, double lat, double lon) {

    @Override
    public String toString() {
        return name;
    }
}
