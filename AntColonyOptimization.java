import java.util.Random;

public class AntColonyOptimization {
   private static float[][] pheromoneGraph; //Directional trails inxexed as [from][to]
   private static float[][] pointGraph;

   private static final double initialPheromone = 1.0; //Initial pheromone value 
   private static final double Q = 100.0; //Constant for pheromone deposit
   private static final double Evaporation = 0.5; //rho
   private static final double ALPHA = 1.0; //the importance of pheromone
   private static final double BETA = 2.0; //the importance of distance

   public static void runACO(float[][] graph, int numAnts){
      int numNodes = graph.length;
      pointGraph = graph; 
      pheromoneGraph = new float[numNodes][numNodes];

      Ant[] ants = new Ant[numAnts];
      for(Ant ant: ants){
         int startNode = (int)(Math.random() * numNodes);
         ant = new Ant(startNode, numNodes);
      }
   }


   public static void runACO(float[][] graph, int numAnts, int iterations){//parameterized contructor
      int numNodes = graph.length;
      pointGraph = graph; 

      float[][] distances = buildDistanceMatrix(graph);//gets the matrix for the graph of the distances

      pheromoneGraph = new float[numNodes][numNodes];//inialize the graph
      for(int i = 0; i < numNodes; i++){
         for(int j = 0; j < numNodes; j++){
            pheromoneGraph[i][j] = (float) initialPheromone; 
         }
      }

      Random random = new Random();
      Ant[] ants = new Ant[numAnts];

      int[] bestPath = null;
      double bestLength = Double.POSITIVE_INFINITY;

      for(int iter = 0; iter < iterations; iter++){//indexed loop so ants are stored in the array
         for(int i = 0; i < numAnts; i++){
            int startNode = random.nextInt(numNodes);
            ants[i] = new Ant(startNode, numNodes);
         }
      }

      for(Ant ant: ants){//ants travel to help get each path 
         while(ant.makeMove(distances, pheromoneGraph, ALPHA, BETA, random)){
            //iterates through each tour till finished
         }
      }
      for(int i = 0; i < numNodes; i++){//evaporate pheremones
         for(int j = 0; j < numNodes; j++){
            pheromoneGraph[i][j] *= (float)(1.0 - Evaporation);
         }
      }

      
      for(Ant ant: ants){//deposit pheremones on tour
         int[] path = ant.getPath();
         double tourLength = ant.getTourLength(distances);
         double deposit = Q/tourLength;

         for(int k = 0; k <   path.length -1; k++){
            pheromoneGraph[path[k]][path[k+1]] += (float) deposit;
         }

         pheromoneGraph[path[path.length - 1]][path[0]] += (float) deposit;
         
         if(tourLength < bestLength){
            bestLength = tourLength;
            bestPath = path.clone();
         }
      }
   }



   private static float[][] buildDistanceMatrix(float[][] graph) {
      // TODO Auto-generated method stub
      throw new UnsupportedOperationException("Unimplemented method 'buildDistanceMatrix'");
   }

   public static float[][] getGraph(){
      return pointGraph;
   }  
}
