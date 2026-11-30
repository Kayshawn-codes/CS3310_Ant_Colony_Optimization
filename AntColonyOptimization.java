import java.util.Arrays;
import java.util.Random;

/*M */
public class AntColonyOptimization {
   private static float[][] pheromoneGraph; //Directional trails inxexed as [from][to]
   private static float[][] pointGraph; //The graph making up the traversal space, represented in x y coordinates
   private static float[][] distanceGraph; //Distances encoded as [from][to]
   private static int[] bestPath; 
   private static double bestLength = Double.POSITIVE_INFINITY;

   //List of default parameters for a non complete method call
   private static final int DEFAULT_ITERATIONS = 100; 
   private static final double DEFAULT_ALPHA = 1.0; //Emphasis to put on pheromones
   private static final double DEFAULT_BETA = 3.0; //Emphasis to put on distances
   private static final double DEFAULT_EVAPORATION = 0.5; //How fast laid pheromones evaporate (increse to decrease path varience)
   private static final double DEFAULT_PHEROMONE = 100.0;//The amount of pheromones to distribute on a trail
   private static final int DEFAULT_ELITIST_WEIGHT = 4;//e global bes reinforcement

   //Simple overload to run ant system with default values
   public static int[] runACO(float[][] points, int numAnts){
     return runACO(points, numAnts, DEFAULT_ITERATIONS, DEFAULT_ALPHA,
            DEFAULT_BETA, DEFAULT_EVAPORATION, DEFAULT_PHEROMONE, DEFAULT_ELITIST_WEIGHT, new Random());

   }
   
   public static int[] runACO(float[][] points, int numAnts, int iterations, //Without explicit elitist weight
                              double alpha, double beta, double evaporation, 
                              double pheromone, Random random){
      return runACO(points, numAnts, iterations, alpha, beta, evaporation, pheromone, DEFAULT_ELITIST_WEIGHT, random);
                              }

   
   //Runs the ant system with choosable parameters
   public static int[] runACO(float[][] points, int numAnts, int iterations, double alpha,
                              double beta, double evaporation, double pheromone, int elitistWeight, Random random){

      validateArguments(points, numAnts, iterations, evaporation, pheromone);
      if (elitistWeight < 0){
         throw new IllegalArgumentException("Elitist weight must be positive");
      }

      int numNodes = points.length;
      pointGraph = points; 
      distanceGraph = buildDistanceGraph(points);

      pheromoneGraph = new float[numNodes][numNodes];
      for(int from = 0; from < numNodes; from++){
         Arrays.fill(pheromoneGraph[from], 1.0f); //Start all nodes with 1 pheremone value
         pheromoneGraph[from][from] = 0.0f; //Self to self pheremones should be none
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

      bestPath = null;
      bestLength = Double.POSITIVE_INFINITY;
      //Loop to generate a best path using ant iterations
      for( int iteration = 0; iteration < iterations; iteration++){
         Ant[] ants = new Ant[numAnts];
         //Every ant tourst the graph and tests if it improved
         for(int antIndex = 0; antIndex < numAnts; antIndex++){
            ants[antIndex] = new Ant(random.nextInt(numNodes), numNodes);
            while (ants[antIndex].makeMove(distanceGraph, pheromoneGraph,
                  alpha, beta, random)){} //Run the ant through the graph until it has no more moves
               double tourLength = ants[antIndex].getTourLength(distanceGraph);
               if (tourLength < bestLength) {
                  bestLength = tourLength;
                  bestPath = ants[antIndex].getPath();
            }
         }
         evaporate(evaporation);
         depositPheromones(ants, pheromone);

         if(bestPath != null && elitistWeight > 0){
            depositElitistPheromones(bestPath,pheromone,elitistWeight);
         }
      }
      return bestPath.clone();
   }

   private static void depositElitistPheromones(int[] bestTour, double pheromone, int elitistWeight) {//adds to the node
      double bestTourLength = 0.0;
      for(int i = 0; i < bestTour.length - 1; i++){
         bestTourLength += distanceGraph[bestTour[i]][bestTour[i+1]];
      }
      bestTourLength += distanceGraph[bestTour[bestTour.length-1]][bestTour[0]];

      float deposit = (float)(elitistWeight * pheromone / bestTourLength);

      for(int i = 0; i < bestTour.length - 1; i++){
         addPheromones(bestTour[i], bestTour[i+1], deposit);
      }
      addPheromones(bestTour[bestTour.length-1], bestTour[0], deposit);
   }

   //Adjust old pheromone values
   private static void evaporate(double evaporation){
      for(int from = 0; from < pheromoneGraph.length; from++){
         for(int to = from+1; to < pheromoneGraph.length; to++){
            pheromoneGraph[from][to] *= (float)(1.0-evaporation);
            pheromoneGraph[to][from] *= (float)(1.0-evaporation);
         }
      }
   }

   //For each ant place a pheromone value on the pheromone graph along its path
   private static void depositPheromones(Ant[] ants, double pheromone){
      for(Ant ant : ants){
         int[] path = ant.getPath();
         float deposit = (float)(pheromone/ant.getTourLength(distanceGraph));
         for(int index = 0; index < path.length - 1; index++){
            addPheromones(path[index], path[index + 1], deposit);
         }
         addPheromones(path[path.length-1], path[0], deposit);
      }
   } 

   //Places pheremones on the path between two nodes
   private static void addPheromones(int from, int to, float amount){
      pheromoneGraph[from][to] += amount;
      pheromoneGraph[to][from] += amount;
   }
   //Uses distance formula to find the distance between each node
   //Formula = sqrt((x1-x2)^2 + (y1-y2)^2)
   private static float[][] buildDistanceGraph(float[][] points){
      float[][] distances = new float[points.length][points.length];
      for (int from = 0; from < points.length; from++){
         for(int to = from+1; to < points.length; to++){
            double dx = points[from][0] - points[to][0];
            double dy = points[from][1] - points[to][1];
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if ( distance == 0.0f){
               throw new IllegalArgumentException("Two nodes cannot share coordinates.");
            }
            distances[from][to] = distance;
            distances[to][from] = distance;
         }
      }
      return distances;
   }

   //looks over input parameters for runACO to ensure they all make sense
   public static void validateArguments(float[][] points, int numAnts,
                      int iterations, double evaportaion, double pheremones){
      if (points == null || points.length < 2){
         throw new IllegalArgumentException("At least two points are required");
      }
      for (int x = 0; x < points.length; x++){
         if(points[x] == null || points[x].length < 2) {
            throw new IllegalArgumentException("Every point needs x and y coordinates.");
         }
         if(points[x][0] < 0 || points[x][1] < 0){
            throw new IllegalArgumentException("All points must be positive coordinates");
         }
      }
      if (numAnts <= 0){
         throw new IllegalArgumentException("Ants must be positive");
      }
      if (iterations <= 0){
         throw new IllegalArgumentException("Iterations must be positive");
      }
      if (pheremones <= 0){
         throw new IllegalArgumentException("Pheremones must be positive");
      }
      if(evaportaion < 0.0 || evaportaion > 1.0){
         throw new IllegalArgumentException("Evaporation must be 0..1");
      }
   }
   
   public static float[][] getGraph() { return pointGraph; }
   public static float[][] getPheromoneGraph() { return pheromoneGraph; }
   public static int[] getBestPath() {return bestPath == null ? null : bestPath.clone();}
   public static double getBestLength() {return bestLength;}
}
