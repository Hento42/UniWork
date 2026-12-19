public class Att2 {

    public static int first(int[][] graph){
        if (graph.length <= 1){return 0;}
        int maxLen = 0;
        for (int start=0;start<graph.length; start++){
            int[] distance = new int[graph.length];
            distance[start] = -1;
            int[][] toVisit = new int[graph.length][graph.length + 2];
            toVisit[0][0] = 1;
            toVisit[0][1] = start;
            for (int depth = 0; depth < toVisit.length; depth++){
                for (int i=1;i<=toVisit[depth][0];i++){
                    int current = toVisit[depth][i];
                    for (int x=0;x<graph[current].length;x++){
                        if (distance[graph[current][x]] == 0){
                            toVisit[depth+1][toVisit[depth+1][0]+1] = graph[current][x];
                            toVisit[depth+1][0]++;
                            distance[graph[current][x]] = depth+1;
                        }
                    }
                }
            }
            for (int i=0;i<distance.length;i++){maxLen = Math.max(maxLen, distance[i]);}
        }
        return maxLen;
    }

    public static int approxDiameter(int[][] graph) {
        int nodes = graph.length;
        int total = 0;
        int avg;

        for (int i = 0; i < nodes; i++) {
            total += graph[i].length;
        }
        avg = total / nodes;

        return nodes / avg;


    }
}