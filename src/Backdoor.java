public class Backdoor {
    public Host host1;
    public Host host2;

    public int baseLatency;
    public int bandwidth;
    public int firewallLevel;

    public boolean isSealed;

    public Backdoor(Host h1, Host h2, int latency, int bw, int fw) {
        if (h1.hostId.compareTo(h2.hostId) < 0) {
            this.host1 = h1;
            this.host2 = h2;
        } else {
            this.host1 = h2;
            this.host2 = h1;
        }
        this.baseLatency = latency;
        this.bandwidth = bw;
        this.firewallLevel = fw;
        this.isSealed = false;
    }

    public Host getOtherHost(Host host) {
        if (host.equals(host1)) {
            return host2;
        } else if (host.equals(host2)) {
            return host1;
        }
        return null;
    }
}