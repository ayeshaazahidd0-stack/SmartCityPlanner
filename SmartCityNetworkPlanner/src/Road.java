public class Road implements Comparable<Road> {
    private final int u;
    private final int v;
    private final double weight;
    private boolean closed;

    public Road(int u, int v, double weight) {
        this.u = u;
        this.v = v;
        this.weight = weight;
        this.closed = false;
    }

    public int getU() {
        return u;
    }

    public int getV() {
        return v;
    }

    public double getWeight() {
        return weight;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public int other(int vertex) {
        return vertex == u ? v : u;
    }

    @Override
    public int compareTo(Road other) {
        return Double.compare(this.weight, other.weight);
    }
}