import java.util.LinkedList;

public class Host {
    public String hostId; // [cite: 83]
    public int clearanceLevel; // [cite: 83]
    public LinkedList<Backdoor> adjacencies;

    public Host(String hostId, int clearanceLevel) {
        this.hostId = hostId;
        this.clearanceLevel = clearanceLevel;
        this.adjacencies = new LinkedList<>();
    }
}