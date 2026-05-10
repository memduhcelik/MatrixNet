public class RouteState {
    public Host host;
    public long totalLatency;
    public int segmentCount;
    RouteState parent;

    public RouteState(Host host, long totalLatency, int segmentCount, RouteState parent) {
        this.host = host;
        this.totalLatency = totalLatency;
        this.segmentCount = segmentCount;
        this.parent = parent;
    }
}