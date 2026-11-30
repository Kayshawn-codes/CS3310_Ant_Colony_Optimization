import java.util.Random;

/*Ant that constructs a tour through the graph */
public class Ant {
   private int numVisited; //visited nodes for the ant
   private final boolean[] visited; //list of nodes visited by the ant
   private int[] path; //The path for this ants current iteration
   private int currentNode; //The node currently occupied by the ant

   public Ant(int startNode, int numNodes){
      visited = new boolean[numNodes];
      path = new int[numNodes];
      path[0] = startNode;
      currentNode = startNode;
      visited[startNode] = true;
      numVisited = 1;
      currentNode = startNode;//added intialize currentNode
   }

   /*Calculate one unvisited node using pheromone and distance information.*/
   public boolean makeMove(float[][] distances, float[][] pheromones, double alpha,
                        double beta, Random random){
      if(numVisited == path.length) return false;

      double[] weights = new double[path.length];
      double totalWeight = 0.0;
      /*Calculate a weight for each unvisited node in the working graph
      Store each node's weight as well as the total callculated weight*/
      for(int candidate = 0; candidate < path.length; candidate++){
         if(visited[candidate] || candidate == currentNode) continue;
         double distance = distances[currentNode][candidate];
         if(distance <= 0.0) {
            throw new IllegalArgumentException("Distances between different nodes must be positive");
         }
         double desirability = 1.0 / distance; //inverse of distance means lower distances are more desireable
         weights[candidate] = Math.pow(pheromones[currentNode][candidate], alpha) * Math.pow(desirability, beta);
         totalWeight += weights[candidate];
      }

      /*Decide which node will be next by lowering total weight threshold until overcome by an untraveled node.
      Unclude a random modifier to increase the possibility of lower weighted nodes to be taken on this iteration*/
      int nextNode = firstUnvisitedNode();
      if (totalWeight > 0.0 && !Double.isNaN(nextNode)){
         double target = random.nextDouble() *totalWeight; //Application of random modifier
         for (int candidate = 0; candidate < path.length; candidate++){
            if(!visited[candidate]){
               target -= weights[candidate]; 
               if(target<= 0.0){
                  nextNode = candidate; //Next node is selected when target is 
                  break;
               }
            }
         }
      }

      if(nextNode == -1) 
         return false;//gurads against a -1 no ealry return

      //Updates based on the selected new node
      currentNode = nextNode;
      visited[nextNode] = true;
      path[numVisited++]= nextNode;
      return true;

   }

   private int firstUnvisitedNode(){
      for(int node = 0; node < visited.length; node++) {
         if (!visited[node]) return node;
      }
      return -1;
   }

   //Get methods for ant path and start position
   public int[] getPath(){return path.clone(); }
   public int getStartNode() { return path[0]; }

   //Traverse the entire saved path and calculate total distance.
   public double getTourLength(float[][] distances){
      double length = 0.0;
      for(int i = 0; i < path.length-1; i++){
         length += (distances[path[i]][path[i+1]]);
      }
      return length + distances[path[path.length-1]][path[0]];
   }   



   
}
