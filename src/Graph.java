public class Graph {
    private static class Vertex {
        int id;
        //minute between this and source neighbour
        int weight;
        //linked list
        Vertex next;

        Vertex(int id, int weight, Vertex next) {
            this.id = id;
            this.weight = weight;
            this.next = next;
        }
    }

    //A node is the object that holds the total dist from a source to the vrtx and id of the vrtx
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

    private HashTable<Integer> Id; //Building name-id dict
    private Vertex[] adj;
    private int nodeCount;
    //permanent dist adj list to prevent repeated dijkstra calls
    private int[][] distCache;

    public Graph() {
        this.Id = new HashTable<>(100003);
        this.adj = new Vertex[1024];
        this.nodeCount = 0;
    }

    private int getAddVertex(String name){
        //getting id of the building name
        Integer id= Id.get(name);
        if (id!=null) {
            return id;
        }
        //if name is not in hash table inserting it
        int newId=nodeCount++;
        //resizing if array is full
        if (newId>=adj.length) {
            Vertex[] newAdj=new Vertex[adj.length * 2];
            for (int i=0;i<adj.length;i++) {
                newAdj[i]=adj[i];
            }
            adj=newAdj;
        }
        Id.put(name,newId);
        return newId;
    }

    //apply edge to adjacency list
    public void addEdge(String name1, String name2, int min) {
        int v = getAddVertex(name1);
        int w = getAddVertex(name2);
        adj[v] = new Vertex(w, min, adj[v]);
        adj[w] = new Vertex(v, min, adj[w]);
    }

    //calculates all minimum route weights from source to all vertexes
    private int[] runDijkstra(int source) {
        //array of current min weights to all nodes
        int[] dist=new int[nodeCount];
        //helpful array for minheap operations
        Node[] nodes=new Node[nodeCount];
        //initially setting all dist from source to max
        for (int i=0;i<nodeCount;i++) {
            dist[i]=Integer.MAX_VALUE;
        }
        dist[source]=0;
        //heap of dists from source to vertexes
        Heap<Node> minHeap=new Heap<>(false);
        //init
        nodes[source]=new Node(source,0);
        minHeap.add(nodes[source]);

        while (!minHeap.isEmpty()) {
            //polling the node with min dist from src
            Node current=minHeap.poll();
            int u=current.id;
            int d=current.dist;
            //visiting neighbours
            for (Vertex e=adj[u];e!=null;e=e.next) {
                int v=e.id;
                int newDist=d+e.weight;//current dist+edge dist to that vertex
                //checking whether new dist is smaller than the current min dist from source to that vertex
                if (newDist<dist[v]) {
                    //updating array
                    dist[v]=newDist;
                    //first path from source to that vrtx
                    if (nodes[v]==null){
                        //create node and add to minheap
                        nodes[v]=new Node(v, newDist);
                        minHeap.add(nodes[v]);
                    }
                    //there exists a path from source to that vrtx
                    else {
                        //update node and update minheap
                        nodes[v].dist=newDist;
                        minHeap.percolateUp(nodes[v].heapIndex);
                    }
                }
            }
        }
        return dist;
    }

    public int getDistance(String name1, String name2) {
        Integer uObj= Id.get(name1);
        Integer vObj= Id.get(name2);
        //error case
        if (uObj==null||vObj==null) {
            return -1;
        }
        int u=uObj;
        int v=vObj;
        if (u==v) {
            return 0;
        }
        //init
        if (distCache==null) {
            distCache=new int[nodeCount][];
        }
        //if v is used dijkstra before
        if (distCache[u]==null&&distCache[v]!=null) {
            int d=distCache[v][u];
            //no path exists
            if (d ==Integer.MAX_VALUE){
                return -1;
            }
            else return d;
        }
        //running dijkstra if both vertex has never used dijkstra before
        if (distCache[u]==null) {
            distCache[u]=runDijkstra(u);
        }

        int d=distCache[u][v];
        // no path case
        if (d==Integer.MAX_VALUE){
            return -1;
        }
        else return d;
    }
}
