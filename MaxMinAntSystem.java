import java.util.Arrays;
import java.util.Random;;
public class MaxMinAntSystem {//Max min ant colony algorithmn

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
   private static final double DEFAULT_STAGNATION_LIMIT = 20;//makes sure the path does not take to long

   public static int[] runMMAS(float[][] points, int numAnts){//default parameters
        return runMMAS(points, numAnts, DEFAULT_ITERATIONS, DEFAULT_ALPHA,
                    DEFAULT_BETA, DEFAULT_EVAPORATION,
                    DEFAULT_STAGNATION_LIMIT, new Random());
   }

   public static int[] runMMAS(float[][] points, int numAnts, int iterations,
                                double alpha, double beta, double evaporation,
                                double stagnationLimit, Random random){
        validateArguments(points,numAnts,iterations,evaporation);
        if (stagnationLimit<=0) {
            throw new IllegalArgumentException("Stagnation limit must be positive");
        }

        int numNodes = points.length;
        pointGraph = points;
        distanceGraph = buildDistanceGraph(points);

        //calculate tourMax from tour
        double greedyLength = greedyTourLength(numNodes);
        double tourMax = 1.0 / (evaporation * greedyLength);
        double tourMin = tourMax / (2.0 * numNodes);

        pheromoneGraph = new float[numNodes][numNodes];
        fillPheromoneGraph((float) tourMax);

        bestPath = null;
        bestLength = Double.POSITIVE_INFINITY;
        int iterationsSinceImprovement = 0;

        for(int iteration = 0; iteration < iterations; iteration++){//starts tours
                Ant[] ants = new Ant[numAnts];
                int[] iterationBestPath = null;
                double iterationBestLength = Double.POSITIVE_INFINITY;
                double globalBestBefore = bestLength;

                //each ants takes a tour
                for (int antIndex = 0; antIndex < numAnts; antIndex++) {
                    ants[antIndex] = new Ant(random.nextInt(numNodes),numNodes);
                    while (ants[antIndex].makeMove(distanceGraph,pheromoneGraph,alpha,beta,random)) {//runs till tour is complete
                    }

                double tourLength = ants[antIndex].getTourLength(distanceGraph);

                if (tourLength < iterationBestLength) {
                    iterationBestLength = tourLength;
                    iterationBestPath = ants[antIndex].getPath();
                }

                if (tourLength < bestLength) {
                    bestLength = tourLength;
                    bestPath = ants[antIndex] .getPath();
                }
            }

            if (bestLength < globalBestBefore - 1e-9) {//stagnation tracker makes sure improvement occurs
                iterationsSinceImprovement = 0;
            }
            else{
                iterationsSinceImprovement++;
            }

            //evaporates all edges then only gets the best paths
            evaporateALL(evaporation);
            depositBest(iterationBestPath,iterationBestLength);

            //clamp on every edge
            clampPheromone((float) tourMin,(float) tourMax);

            if (iterationsSinceImprovement >= stagnationLimit) {//stagnation now the pheromone is the max
                fillPheromoneGraph((float) tourMax);
                iterationsSinceImprovement = 0;
            }
        }

        return  bestPath.clone();
    }

    private static void evaporateALL(double evaporation){//gets rid of all the old and bad paths
        float factor = (float)(1.0 - evaporation);
        for (int from = 0; from < pheromoneGraph.length; from++) {
            for (int to = from + 1; to < pheromoneGraph.length; to++){
                pheromoneGraph[from][to] *= factor;
                pheromoneGraph[to][from] *= factor;   
            }
        }
    }

    private static void depositBest(int[] bestTour, double bestTourLength){//only puts the best paths
        if (bestTour == null) {
            return;
        }
        float deposit = (float)(1.0/bestTourLength);
        for (int i = 0; i < bestTour.length - 1; i++) {
            int from = bestTour[i],to = bestTour[i+1];
            pheromoneGraph[from][to]  += deposit;
            pheromoneGraph[to][from] += deposit;
        }
        int from = bestTour[bestTour.length - 1], to = bestTour[0];
        pheromoneGraph[from][to] += deposit;
        pheromoneGraph[to][from] += deposit;
    }

    private static void clampPheromone(float tourMin,float tourMax){//clamp all off diagonal values to tourmin,tourmax
        for (int from = 0; from < pheromoneGraph.length; from++) {
            for (int to = 0; to < pheromoneGraph.length; to++) {
                if (from == to) {
                    continue;
                }
                //checks which one to add
                if (pheromoneGraph[from][to] < tourMin) {
                    pheromoneGraph[from][to] = tourMin;
                }
                else if (pheromoneGraph[from][to] > tourMax) {
                    pheromoneGraph[from][to] = tourMax;
                }
            }
        }
    }

    private static void fillPheromoneGraph(float value){//fill the pheromone matrix with values and then zero out the diagnol
        for (int i = 0; i < pheromoneGraph.length; i++) {
            Arrays.fill(pheromoneGraph[i],value);
            pheromoneGraph[i][i] = 0.0f;
        }
    }

    private static double greedyTourLength(int numNodes){
        boolean[] visited = new boolean[numNodes];
        int current = 0;
        visited[current] = true;
        double length = 0.0;
        for (int step = 1; step < numNodes; step++) {
            int next = -1;
            double bestDist = Double.POSITIVE_INFINITY;
            for (int candidate = 0; candidate < numNodes; candidate++) {
                if (visited[candidate]) {
                    continue;
                }
                if (distanceGraph[current][candidate] < bestDist) {
                    bestDist = distanceGraph[current][candidate];
                    next = candidate;
                }
            }

            visited[next] = true;
            length += bestDist;
            current = next;
        }

        length += distanceGraph[current][0];
        return length;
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
                      int iterations, double evaportaion){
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
      if(evaportaion < 0.0 || evaportaion > 1.0){
         throw new IllegalArgumentException("Evaporation must be 0..1");
      }
   }

   public static float[][] getGraph() { return pointGraph; }
   public static float[][] getPheromoneGraph() { return pheromoneGraph; }
   public static int[] getBestPath() {return bestPath == null ? null : bestPath.clone();}
   public static double getBestLength() {return bestLength;}
}
