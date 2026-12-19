import java.util.Random;


public class TestAssignment3 {
  int testNo;
  int passed;
  int maxTests;

  TestAssignment3() {
    this.testNo = 0;
    this.passed = 0;
    this.maxTests = 100;
  }


  void testGraph(int[][] graph, int diameter) {
    this.testNo++;
    System.out.print("Test " + testNo + ": ");

    try {
      int out = Assignment3.approxDiameter(graph);
      if (out <= 2 * diameter && out >= diameter) {
        System.out.println("Passed!");
        System.out.println("Diameter = " + diameter + ", Got: " + out);
        passed++;
      } else {
        System.out.println("Failed!");
        System.out.println("Expected a value between " + diameter + " and " + (2 * diameter) + ", but got: " + out);
      }
    } catch (Exception e) {
      System.out.println("Failed with Exception:");
      System.out.println(e);
    }
  }

  void conclude() {
    System.out.println();
    System.out.println("Passed " + this.passed + "/" + this.testNo + " tests.");
    if (this.passed == this.testNo) {
      System.out.println("WELL DONE!");
      System.out.println("Note that your code will be tested on more cases. " +
              "You may want to add\nadditional test cases.");
    }
  }

  public static void main(String[] args) {
    TestAssignment3 t = new TestAssignment3();

    long startTime = System.nanoTime();

    int[][] exampleGraph = {
            {1, 2},
            {0, 2},
            {0, 1, 3},
            {2, 4},
            {3}};
    t.testGraph(exampleGraph, 3);

    int[][] testGraph1 = {
            {1, 2},
            {0, 2},
            {0, 1, 3},
            {2, 4},
            {3}};
    t.testGraph(testGraph1, 4);

    int[][] lineGraph = {
            {1},
            {0, 2},
            {1, 3},
            {2, 4},
            {3}
    };
    t.testGraph(lineGraph, 4);

    int[][] starGraph = {
            {1, 2, 3, 4, 5},
            {0},
            {0},
            {0},
            {0},
            {0}
    };
    t.testGraph(starGraph, 2);

    int[][] completeGraph = {
            {1, 2, 3},
            {0, 2, 3},
            {0, 1, 3},
            {0, 1, 2}
    };
    t.testGraph(completeGraph, 1);

    int[][] cycleGraph = {
            {1, 4},
            {0, 2},
            {1, 3},
            {2, 4},
            {3, 0}
    };// 6
    t.testGraph(cycleGraph, 2);

    int[][] gridGraph = {
            {1, 2},
            {0, 3},
            {0, 3},
            {1, 2}
    };
    t.testGraph(gridGraph, 2);

    int[][] bridgeGraph = {
            {1, 2},
            {0, 2},
            {0, 1, 3},
            {2, 4, 5},
            {3, 5},
            {3, 4}
    };
    t.testGraph(bridgeGraph, 3);

    int[][] broomGraph = {
            {1},
            {0, 2},
            {1, 3},
            {2, 4, 5, 6, 7},
            {3},
            {3},
            {3},
            {3}
    };
    t.testGraph(broomGraph, 4);

    int[][] cycle6 = {
            {1, 5},
            {0, 2},
            {1, 3},
            {2, 4},
            {3, 5},
            {4, 0}
    };
    t.testGraph(cycle6, 3);

    int[][] complete6 = {
            {1, 2, 3, 4, 5},
            {0, 2, 3, 4, 5},
            {0, 1, 3, 4, 5},
            {0, 1, 2, 4, 5},
            {0, 1, 2, 3, 5},
            {0, 1, 2, 3, 4}
    };
    t.testGraph(complete6, 1);

    int[][] singleEdge = {
            {1},
            {0}
    };
    t.testGraph(singleEdge, 1);

    int[][] isolatedNode = {
            {}
    };
    t.testGraph(isolatedNode, 0);

    int[][] emptyGraph = {};
    t.testGraph(emptyGraph, 0);

    int[][] test1 = {{1}, {0, 2, 4, 5}, {1, 3}, {2, 4}, {1, 3, 6}, {1, 6}, {4, 5}};
    t.testGraph(test1, 3);

    // Test 15
    int n = 1000;

    int[][] LongAFlineGraph = new int[n][];

    for (int i = 0; i < n; i++) {
      if (i == 0) {
        LongAFlineGraph[i] = new int[]{1};
      } else if (i == n - 1) {
        LongAFlineGraph[i] = new int[]{n - 2};
      } else {
        LongAFlineGraph[i] = new int[]{i - 1, i + 1};
      }
    }
    t.testGraph(LongAFlineGraph, n - 1);

    // Test 16
    int[][] fullyConnectedGraph = new int[n][];
    for (int i = 0; i < n; i++) {
      fullyConnectedGraph[i] = new int[n - 1];
      int index = 0;

      for (int j = 0; j < n; j++) {
        if (j != i) {
          fullyConnectedGraph[i][index++] = j;
        }
      }
    }
    t.testGraph(fullyConnectedGraph, 1);

    // Test 17
    int[][] LongAFCircleGraph = new int[n][2];
    for (int i = 0; i < n; i++) {
      if (i == 0) {
        LongAFCircleGraph[i] = new int[]{1, n - 1};
      } else if (i == n - 1) {
        LongAFCircleGraph[i] = new int[]{0, n - 2};
      } else {
        LongAFCircleGraph[i] = new int[]{i - 1, i + 1};
      }
    }
    t.testGraph(LongAFCircleGraph, (n) / 2);

    // Test 18
    int[][] longAFStarGraph = new int[n][1];
    int[] origin = new int[n - 1];
    for (int i = 1; i < n; i++) {
      origin[i - 1] = i;
      longAFStarGraph[i][0] = 0;
    }
    longAFStarGraph[0] = origin;
    t.testGraph(longAFStarGraph, 2);

    // Help
    int[][] aaaahhhhh = {{1}, {0,2,3,6,8}, {1,3}, {1,2,4,7}, {3,5,7}, {4,8}, {1,7}, {3,4,6,8}, {1,5,7,9}, {8}};
    t.testGraph(aaaahhhhh, 3);

    int[][] yes = {{1,2,3} , {0,3}, {0}, {0,1,4}, {3,6}, {3,7}, {4}, {5}};
    t.testGraph(yes, 4);

    int[][] adjMatrix = {{1,5,6}, {0,2}, {1,3}, {2,4}, {3,6}, {0}, {0,4,9,10,13}, {9,11}, {11,12}, {6,7},
                          {6,16}, {7,8}, {8,15}, {6,14}, {13,15}, {12,14}, {10,17}, {16,18,21,23}, {17,24}, {20,24},
                          {19,26}, {17,22}, {21,27,28}, {17,30}, {18,19}, {26,30}, {20,25}, {22,32}, {22,29}, {28,33},
                          {23,25}, {35,36}, {27,37}, {29,34}, {33,35,38}, {31,34,36,39,40}, {31}, {32,38}, {34,37}, {35}, {35,41}, {40}};
    t.testGraph(adjMatrix, 16);


/*
// Randomised Graphs
    Random r = new Random();
    while (t.testNo < t.maxTests) {
      int nodes = (r.nextInt() & Integer.MAX_VALUE) % 1000 + 10;
      int edges = nodes * 5;
      int[][] graph = new int[nodes][0];
      for (int i = 0; i < nodes; i++) {
        if (i == 0) {
          graph[i] = new int[]{1};
        } else if (i + 1 == nodes) {
          graph[i] = new int[]{nodes - 2};
        } else {
          graph[i] = new int[]{i - 1, i + 1};
        }
      }
      while (edges > 0) {
        int n1 = r.nextInt(nodes);
        int n2 = r.nextInt(nodes);
        while (n1 == n2) {
          n1 = r.nextInt(nodes);
          n2 = r.nextInt(nodes);
        }
        int[] connections = graph[n1];
        int[] newConnections = new int[connections.length + 1];
        System.arraycopy(connections, 0, newConnections, 0, connections.length);
        newConnections[connections.length] = n2;
        connections = graph[n2];
        newConnections = new int[connections.length + 1];
        System.arraycopy(connections, 0, newConnections, 0, connections.length);
        newConnections[connections.length] = n1;
        edges--;
      }
      t.testGraph(graph, Att1.first(graph));
    }
     */

      t.conclude();
      long endTime = System.nanoTime();

      long executionTime
              = (endTime - startTime) / 1000000;

      System.out.println(executionTime + "ms");
  }
}
