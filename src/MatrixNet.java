import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MatrixNet {
    private CustomHashMap hosts = new CustomHashMap();
    private LinkedList<Backdoor> allBackdoors = new LinkedList<>();
    private IndexMap hostIndexMap;
    private Host[] hostArray;

    private int[] dfsStack;
    private boolean[] dfsVisBuffer;



    private BufferedWriter outputWriter;

    public MatrixNet(BufferedWriter writer) {
        this.outputWriter = writer;
    }

    private void writeLine(String format, Object... args) {
        try {
            String content = String.format(format, args);
            // Satırı yaz
            outputWriter.write(content);
            outputWriter.write('\n');
        } catch (IOException e) {
        }
    }

    private Backdoor getBackdoor(Host h1, Host h2) {
        for (Backdoor b : h1.adjacencies) {
            Host other = b.getOtherHost(h1);
            if (other != null && other.equals(h2)) {
                return b;
            }
        }
        return null;
    }
    public void processCommand(String line) {
        String[] parts = line.split(" ");
        String command = parts[0];

        try {
            switch (command) {
                case "spawn_host":
                    spawnHost(parts[1], Integer.parseInt(parts[2]));
                    break;
                case "link_backdoor":
                    linkBackdoor(parts[1], parts[2], Integer.parseInt(parts[3]),
                            Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
                    break;
                case "seal_backdoor":
                    sealBackdoor(parts[1], parts[2]);
                    break;
                case "trace_route":
                    traceRoute(parts[1], parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
                    break;
                case "scan_connectivity":
                    scanConnectivity();
                    break;
                case "simulate_breach":
                    if (parts.length == 2) simulateBreachHost(parts[1]);
                    else simulateBreachBackdoor(parts[1], parts[2]);
                    break;
                case "oracle_report":
                    oracleReport();
                    break;

            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
        }
    }

    private boolean isValidHostId(String hostId) {
        if (hostId == null || hostId.length() == 0) {
            return false;
        }
        for (char c : hostId.toCharArray()) {
            if (!((c >= 'A' && c <= 'Z') ||
                    (c >= '0' && c <= '9') ||
                    c == '_')) {
                return false;
            }
        }
        return true;
    }

    public void spawnHost(String hostId, int clearanceLevel) {
        if (!isValidHostId(hostId)) {
            writeLine("Some error occurred in spawn_host.");
            return;
        }
        if (hosts.containsKey(hostId)) {
            writeLine("Some error occurred in spawn_host.");
            return;
        }

        Host newHost = new Host(hostId, clearanceLevel);
        hosts.put(hostId, newHost);

        writeLine("Spawned host %s with clearance level %d.", hostId, clearanceLevel);
    }
    public void linkBackdoor(String id1, String id2, int latency, int bandwidth, int firewallLevel) {
        Host host1 = hosts.get(id1);
        Host host2 = hosts.get(id2);

        if (id1.equals(id2) || host1 == null || host2 == null) {
            writeLine("Some error occurred in link_backdoor.");
            return;
        }

        if (getBackdoor(host1, host2) != null) {
            writeLine("Some error occurred in link_backdoor.");
            return;
        }

        Backdoor newBackdoor = new Backdoor(host1, host2, latency, bandwidth, firewallLevel);
        host1.adjacencies.add(newBackdoor);
        host2.adjacencies.add(newBackdoor);

        allBackdoors.add(newBackdoor);

        writeLine("Linked %s <-> %s with latency %dms, bandwidth %dMbps, firewall %d.",
                id1, id2, latency, bandwidth, firewallLevel);
    }

    public void sealBackdoor(String id1, String id2) {
        Host host1 = hosts.get(id1);
        Host host2 = hosts.get(id2);

        if (host1 == null || host2 == null) {
            writeLine("Some error occurred in seal_backdoor.");
            return;
        }

        Backdoor backdoor = getBackdoor(host1, host2);

        if (backdoor == null) {
            writeLine("Some error occurred in seal_backdoor.");
            return;
        }

        if (backdoor.isSealed) {
            backdoor.isSealed = false;
            writeLine("Backdoor %s <-> %s unsealed.", id1, id2);
        } else {
            backdoor.isSealed = true;
            writeLine("Backdoor %s <-> %s sealed.", id1, id2);
        }
    }


    public void traceRoute(String sourceId, String destId, int minBandwidth, int lambda) {

        Host source = hosts.get(sourceId);
        Host dest = hosts.get(destId);

        if (source == null || dest == null) {
            writeLine("Some error occurred in trace_route.");
            return;
        }
        if (sourceId.equals(destId)) {
            writeLine("Optimal route %s -> %s: %s (Latency = 0ms)", sourceId, destId, sourceId);
            return;
        }

        RouteStateListMap bestRoutes = new RouteStateListMap();
        CustomPriorityQueue pq = new CustomPriorityQueue();

        RouteState initial = new RouteState(source, 0L, 0, null);
        java.util.ArrayList<RouteState> initList = new java.util.ArrayList<>();
        initList.add(initial);

        bestRoutes.put(sourceId, initList);
        pq.add(initial);

        RouteState finalState = null;

        while (!pq.isEmpty()) {
            RouteState cur = pq.poll();
            Host h = cur.host;

            if (h.hostId.equals(destId)) {
                finalState = cur;
                break;
            }

            for (Backdoor b : h.adjacencies) {
                Host nx = b.getOtherHost(h);
                if (nx == null) continue;

                if (b.isSealed ||
                        b.bandwidth < minBandwidth ||
                        h.clearanceLevel < b.firewallLevel) {
                    continue;
                }

                int seg = cur.segmentCount + 1;
                long eff = (long)b.baseLatency + (long)lambda*(seg - 1);
                long tot = cur.totalLatency + eff;

                RouteState cand = new RouteState(nx, tot, seg, cur);

                java.util.ArrayList<RouteState> list = bestRoutes.getOrCreate(nx.hostId);

                if (addIfUseful(list, cand,lambda)) {
                    pq.add(cand);
                }
            }
        }

        if (finalState != null) {
            LinkedList<String> path = reconstructPath(finalState);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                sb.append(path.get(i));
                if (i < path.size() - 1) sb.append(" -> ");
            }

            writeLine("Optimal route %s -> %s: %s (Latency = %dms)",
                    sourceId, destId, sb.toString(), finalState.totalLatency);

        } else {
            writeLine("No route found from %s to %s", sourceId, destId);
        }
    }


    private LinkedList<String> reconstructPath(RouteState state) {
        LinkedList<String> path = new LinkedList<>();
        RouteState cur = state;
        while (cur != null) {
            path.addFirst(cur.host.hostId);  // başa ekle
            cur = cur.parent;
        }
        return path;
    }

    private int compareStates(RouteState a, RouteState b) {
        if (a.totalLatency != b.totalLatency) {
            return Long.compare(a.totalLatency, b.totalLatency);
        }

        if (a.segmentCount != b.segmentCount) {
            return Integer.compare(a.segmentCount, b.segmentCount);
        }

        LinkedList<String> pathA = reconstructPath(a);
        LinkedList<String> pathB = reconstructPath(b);
        return comparePaths(pathA, pathB);
    }
    private boolean dominates(RouteState a, RouteState b) {
        boolean latOK = a.totalLatency <= b.totalLatency;
        boolean segOK = a.segmentCount <= b.segmentCount;
        boolean strict = (a.totalLatency < b.totalLatency) || (a.segmentCount < b.segmentCount);
        return latOK && segOK && strict;
    }

    private boolean addIfUseful(ArrayList<RouteState> list, RouteState cand, int lambda) {

        if (lambda == 0) {

            if (list.isEmpty()) {
                list.add(cand);
                return true;
            }

            RouteState best = list.get(0);

            if (cand.totalLatency >= best.totalLatency) {
                return false;
            }

            list.set(0, cand);
            return true;
        }

        for (RouteState x : list) {
            if (dominates(x, cand)) return false;
        }

        for (int i = list.size() - 1; i >= 0; i--) {
            if (dominates(cand, list.get(i))) list.remove(i);
        }

        if (list.size() >= 2) {

            int worstIndex = 0;
            for (int i = 1; i < list.size(); i++) {
                if (compareStates(list.get(worstIndex), list.get(i)) < 0) {
                    worstIndex = i;
                }
            }

            if (compareStates(cand, list.get(worstIndex)) >= 0) return false;

            list.remove(worstIndex);
        }

        list.add(cand);
        return true;
    }


    private int comparePaths(LinkedList<String> pathA, LinkedList<String> pathB) {
        int n = Math.min(pathA.size(), pathB.size());
        for (int i = 0; i < n; i++) {
            int cmp = pathA.get(i).compareTo(pathB.get(i));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(pathA.size(), pathB.size());
    }

    private void scanConnectivity() {
        LinkedList<Host> list = hosts.values();
        int n = list.size();
        if (n <= 1) {
            writeLine("Network is fully connected.");
            return;
        }

        buildHostIndexMaps();

        int comps = countComponents();
        if (comps == 1) {
            writeLine("Network is fully connected.");
        } else {
            writeLine("Network has %d disconnected components.", comps);
        }
    }
    private void buildHostIndexMaps() {
        LinkedList<Host> list = hosts.values();
        hostArray = list.toArray(new Host[0]);
        hostIndexMap = new IndexMap();

        for (int i = 0; i < hostArray.length; i++) {
            hostIndexMap.put(hostArray[i].hostId, i);
        }
        dfsStack = new int[hostArray.length];
        dfsVisBuffer = new boolean[hostArray.length];
    }

    private int countComponents() {
        int n = hostArray.length;
        for (int i = 0; i < n; i++) dfsVisBuffer[i] = false;

        int comp = 0;
        for (int i = 0; i < n; i++) {
            if (!dfsVisBuffer[i]) {
                comp++;
                dfs(i, dfsVisBuffer);
            }
        }
        return comp;
    }



    private void dfs(int start, boolean[] vis) {
        int top = 0;
        dfsStack[top] = start;
        vis[start] = true;

        while (top >= 0) {
            int idx = dfsStack[top--];
            Host h = hostArray[idx];

            for (Backdoor b : h.adjacencies) {
                if (!b.isSealed) {
                    int j = hostIndexMap.get(b.getOtherHost(h).hostId);
                    if (!vis[j]) {
                        vis[j] = true;
                        dfsStack[++top] = j;
                    }
                }
            }
        }
    }



    private void dfsIgnoring(int start, boolean[] vis, int ignoreIdx) {
        int top = 0;
        dfsStack[top] = start;
        vis[start] = true;

        while (top >= 0) {
            int idx = dfsStack[top--];
            Host h = hostArray[idx];

            for (Backdoor b : h.adjacencies) {
                if (b.isSealed) continue;

                int j = hostIndexMap.get(b.getOtherHost(h).hostId);
                if (j == ignoreIdx) continue;

                if (!vis[j]) {
                    vis[j] = true;
                    dfsStack[++top] = j;
                }
            }
        }
    }

    private int countComponentsIgnoringHost(Host ignore) {

        int n = hostArray.length;

        for (int i = 0; i < n; i++) dfsVisBuffer[i] = false;

        int ignoreIdx = hostIndexMap.get(ignore.hostId);
        if (ignoreIdx >= 0) dfsVisBuffer[ignoreIdx] = true;

        int comp = 0;

        for (int i = 0; i < n; i++) {

            if (!dfsVisBuffer[i]) {
                comp++;

                int top = 0;
                dfsStack[top] = i;
                dfsVisBuffer[i] = true;

                while (top >= 0) {
                    int idx = dfsStack[top--];
                    Host h = hostArray[idx];

                    for (Backdoor b : h.adjacencies) {
                        if (b.isSealed) continue;

                        Host nx = b.getOtherHost(h);
                        int j = hostIndexMap.get(nx.hostId);

                        if (j == ignoreIdx) continue;
                        if (!dfsVisBuffer[j]) {
                            dfsVisBuffer[j] = true;
                            dfsStack[++top] = j;
                        }
                    }
                }
            }
        }

        return comp;
    }




    private void simulateBreachHost(String id) {
        Host target = hosts.get(id);
        if (target == null) {
            writeLine("Some error occurred in simulate_breach.");
            return;
        }

        buildHostIndexMaps();
        int currentHostNeighbors = hosts.get(id).adjacencies.size();

        if (currentHostNeighbors <= 1) {
            writeLine("Host %s is NOT an articulation point. Network remains the same.", id);
            return;
        }

        int before = countComponents();

        int after = countComponentsIgnoringHost(target);

        if (after > before) {
            writeLine("Host %s IS an articulation point.\nFailure results in %d disconnected components.",
                    id, after);
        } else {
            writeLine("Host %s is NOT an articulation point. Network remains the same.", id);
        }
    }


    private boolean connectedWithoutEdge(Host a, Host b, Backdoor block) {
        boolean[] vis = new boolean[hostArray.length];

        int ai = hostIndexMap.get(a.hostId);
        int bi = hostIndexMap.get(b.hostId);

        int[] stack = new int[hostArray.length];
        int top = -1;

        stack[++top] = ai;
        vis[ai] = true;

        while (top >= 0) {
            int idx = stack[top--];
            Host h = hostArray[idx];

            if (h == b) return true; // hala bağlı

            for (Backdoor x : h.adjacencies) {
                if (x == block) continue;  // edge yokmuş gibi
                if (!x.isSealed) {
                    int j = hostIndexMap.get(x.getOtherHost(h).hostId);
                    if (!vis[j]) {
                        vis[j] = true;
                        stack[++top] = j;
                    }
                }
            }
        }
        return false;
    }

    private void simulateBreachBackdoor(String a, String b) {
        Host ha = hosts.get(a);
        Host hb = hosts.get(b);

        if (ha == null || hb == null) {
            writeLine("Some error occurred in simulate_breach.");
            return;
        }

        Backdoor bd = getBackdoor(ha, hb);
        if (bd == null || bd.isSealed) {
            writeLine("Some error occurred in simulate_breach.");
            return;
        }

        buildHostIndexMaps();
        if (connectedWithoutEdge(ha, hb, bd)) {
            writeLine("Backdoor %s <-> %s is NOT a bridge. Network remains the same.", a, b);
            return;
        }

        bd.isSealed = true;
        int after = countComponents();
        bd.isSealed = false;

        writeLine("Backdoor %s <-> %s IS a bridge.\nFailure results in %d disconnected components.",
                a, b, after);
    }

    public void oracleReport() {
        LinkedList<Host> list = hosts.values();
        int totalHosts = list.size();

        int unsealed = 0;
        long bwSum = 0;
        int bwCount = 0;
        long clrSum = 0;

        for (Host h : list) clrSum += h.clearanceLevel;

        for (Backdoor b : allBackdoors) {
            if (!b.isSealed) {
                unsealed++;
                bwSum += b.bandwidth;
                bwCount++;
            }
        }

        buildHostIndexMaps();
        int comps = countComponents();

        boolean connected = (comps == 1) && (totalHosts > 0);
        boolean cyclic = containsCycle();

        double rawAvgBw = bwCount == 0 ? 0 : (double) bwSum / bwCount;
        double rawAvgClr = totalHosts == 0 ? 0 : (double) clrSum / totalHosts;

        double avgBw = roundHalfUp(rawAvgBw);
        double avgClr = roundHalfUp(rawAvgClr);

        writeLine("--- Resistance Network Report ---");
        writeLine("Total Hosts: %d", totalHosts);
        writeLine("Total Unsealed Backdoors: %d", unsealed);
        writeLine("Network Connectivity: %s", connected ? "Connected" : "Disconnected");
        writeLine("Connected Components: %d", comps);
        writeLine("Contains Cycles: %s", cyclic ? "Yes" : "No");
        writeLine("Average Bandwidth: %.1fMbps", avgBw);
        writeLine("Average Clearance Level: %.1f", avgClr);
    }

    private boolean containsCycle() {

        Host[] arr = hostArray;
        int n = arr.length;

        boolean[] vis = new boolean[n];

        for (int i = 0; i < n; i++) {
            if (!vis[i]) {
                if (dfsCycle(arr, vis, i, -1)) return true;
            }
        }
        return false;
    }

    private boolean dfsCycle(Host[] arr, boolean[] vis, int i, int parentIdx) {
        vis[i] = true;
        Host h = arr[i];

        for (Backdoor b : h.adjacencies) {
            if (!b.isSealed) {
                Host nx = b.getOtherHost(h);

                int j = hostIndexMap.get(nx.hostId);

                if (!vis[j]) {
                    if (dfsCycle(arr, vis, j, i)) return true;
                } else if (j != parentIdx) {
                    return true;
                }
            }
        }
        return false;
    }
    private double roundHalfUp(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(1, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}