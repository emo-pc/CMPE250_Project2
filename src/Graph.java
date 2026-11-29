public class Graph {
    private static class Edge{
        int to;
        int weight;
        Edge next;

        Edge(int to, int weight, Edge next){
            this.to = to;
            this.weight = weight;
            this.next = next;
        }
    }
    private HashTable<Integer> nodeId;
    private Edge[] adj;
    private int nodeCount;

    public Graph(){
        this.nodeId=new HashTable<>(100003);
        this.adj =new Edge[1024];
        this.nodeCount=0;
    }

    private int getAddNode(String name){
        Integer id=nodeId.get(name);
        if (id!=null){
            return id;
        }
        int newId=nodeCount++;
        if (newId>= adj.length){
            Edge[] newEdge=new Edge[adj.length*2];
            for (int i = 0; i< adj.length; i++){
                newEdge[i]= adj[i];
            }
            adj =newEdge;
        }
        nodeId.put(name,newId);
        return newId;
    }

    public void addEdge(String name1,String name2,int min){
        int v=getAddNode(name1);
        int w=getAddNode(name2);
        adj[v]=new Edge(w,min, adj[v]);
        adj[w]=new Edge(v,min, adj[v]);
    }
}
