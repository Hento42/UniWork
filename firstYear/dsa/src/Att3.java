public class Att3 {



    public static int approxDiameter(int[][] graph) {
        if (graph.length > 0 && graph[0].length > 0) {
            boolean[] visited = new boolean[graph.length];
            int[] queue = new int[graph.length];
            int currentNode;
            int front = 0;
            int rear = 0;
            int start = 0;
            int[] depths = new int[graph.length];
            int max = 0;
            depths[start] = 0;
            visited[start] = true;
            queue[rear] = start;
            rear++;

            while (front < rear) {
                currentNode = queue[front];
                for (int i = 0; i < graph[currentNode].length; i++) {
                    if (!visited[graph[currentNode][i]]) {
                        queue[rear] = graph[currentNode][i];
                        depths[graph[currentNode][i]] = depths[currentNode] + 1;
                        if (depths[currentNode] + 1 > max) {
                            max = depths[currentNode] + 1;
                        }
                        visited[graph[currentNode][i]] = true;
                        rear++;
                    }
                }
                front++;

            }
            return max * 2;
        }
        else {
            return 0;
        }
    }
}
