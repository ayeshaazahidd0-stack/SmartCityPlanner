public class Location {
    private final String name;
    private final char type; // 'H' = Hospital, 'N' = Normal

    public Location(String name, char type) {
        this.name = name;
        this.type = Character.toUpperCase(type);
    }

    public String getName() {
        return name;
    }

    public char getType() {
        return type;
    }

    public boolean isHospital() {
        return type == 'H';
    }

    @Override
    public String toString() {
        return name + " (" + (isHospital() ? "Hospital" : "Normal") + ")";
    }
}