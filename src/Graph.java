public class Graph {
    private static class Edge {
        int to;
        int weight;
        Edge next;

        Edge(int to, int weight, Edge next) {
            this.to = to;
            this.weight = weight;
            this.next = next;
        }
    }

    private static class Node extends HeapItem<Node> {
        int id;
        int dist;

        Node(int id, int dist) {
            this.id = id;
            this.dist = dist;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.dist, other.dist);
        }
    }

    private HashTable<Integer> nodeId;
    private Edge[] edges;
    private int nodeCount;
    private int[][] distCache;

    public Graph() {
        this.nodeId = new HashTable<>(100003);
        this.edges = new Edge[1024];
        this.nodeCount = 0;
    }

    private int getAddNode(String name) {
        Integer id = nodeId.get(name);
        if (id != null) {
            return id;
        }
        int newId = nodeCount++;
        if (newId >= edges.length) {
            Edge[] newEdge = new Edge[edges.length * 2];
            for (int i = 0; i < edges.length; i++) {
                newEdge[i] = edges[i];
            }
            edges = newEdge;
        }
        nodeId.put(name, newId);
        return newId;
    }

    public void addEdge(String name1, String name2, int min) {
        int v = getAddNode(name1);
        int w = getAddNode(name2);
        edges[v] = new Edge(w, min, edges[v]);
        edges[w] = new Edge(v, min, edges[w]);
    }

    public int getDistance(String name1, String name2) {
        Integer uObj = nodeId.get(name1);
        Integer vObj = nodeId.get(name2);
        if (uObj == null || vObj == null) {
            return -1;
        }
        int u = uObj;
        int v = vObj;
        if (u == v) {
            return 0;
        }
        if (distCache == null) {
            distCache = new int[nodeCount][];
        }
        if (distCache[u] == null && distCache[v] != null) {
            int d = distCache[v][u];
            return d == Integer.MAX_VALUE ? -1 : d;
        }
        if (distCache[u] == null) {
            distCache[u] = runDijkstra(u);
        }
        int d = distCache[u][v];
        return d == Integer.MAX_VALUE ? -1 : d;
    }

    private int[] runDijkstra(int source) {
        int[] dist = new int[nodeCount];
        Node[] nodes = new Node[nodeCount];
        for (int i = 0; i < nodeCount; i++) {
            dist[i] = Integer.MAX_VALUE;
        }
        dist[source] = 0;

        Heap<Node> minHeap = new Heap<>(false);
        nodes[source] = new Node(source, 0);
        minHeap.add(nodes[source]);

        while (!minHeap.isEmpty()) {
            Node current = minHeap.poll();
            int u = current.id;
            int d = current.dist;

            for (Edge e = edges[u]; e != null; e = e.next) {
                int v = e.to;
                int newDist = d + e.weight;
                if (newDist < dist[v]) {
                    dist[v] = newDist;
                    if (nodes[v] == null) {
                        nodes[v] = new Node(v, newDist);
                        minHeap.add(nodes[v]);
                    } else if (nodes[v].heapIndex != -1) {
                        nodes[v].dist = newDist;
                        minHeap.percolateUp(nodes[v].heapIndex);
                    } else {
                        nodes[v].dist = newDist;
                        minHeap.add(nodes[v]);
                    }
                }
            }
        }
        return dist;
    }
}
