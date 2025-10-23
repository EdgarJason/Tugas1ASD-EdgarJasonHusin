/*
 * 245150201111047 Edgar Jason Husin
 * 245150201111049 Muhammad Fakhri Aldiansyah
 * 245150219111001 Taqiyuddin Umar
 * 245150207111100 Muhammad Alif Hisyam
 */

import java.util.Scanner;

class Node {
    Result data;
    Node next;
    Node(Result data) { this.data = data; this.next = null; }
}

class PriorityQueue {
    private Node head;
    public PriorityQueue() { this.head = null; }

    public void enqueue(Result result) {
        Node newNode = new Node(result);
        if (head == null || compareResults(result, head.data) < 0) {
            newNode.next = head;
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null && compareResults(result, current.next.data) >= 0) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
    }

    public Result dequeue() {
        if (isEmpty()) return null;
        Node temp = head;
        head = head.next;
        return temp.data;
    }

    public boolean isEmpty() { return head == null; }

    private int compareResults(Result r1, Result r2) {
        if (r1.steps < r2.steps) return -1;
        if (r1.steps > r2.steps) return 1;
        return r1.participant.name.compareTo(r2.participant.name);
    }
}

class Stack {
    private Coordinate[] arr;
    private int top;
    private int capacity;

    public Stack(int size) {
        arr = new Coordinate[size];
        capacity = size;
        top = -1;
    }

    public void push(Coordinate coord) { if (!isFull()) arr[++top] = coord; }
    public Coordinate pop() { if (isEmpty()) return null; return arr[top--]; }
    public Coordinate peek() { if (isEmpty()) return null; return arr[top]; }
    public boolean isEmpty() { return top == -1; }
    public boolean isFull() { return top == capacity - 1; }

    public Coordinate[] getPath() {
        Coordinate[] path = new Coordinate[top + 1];
        System.arraycopy(arr, 0, path, 0, top + 1);
        return path;
    }
}

class Coordinate {
    int x, y;
    public Coordinate(int x, int y) { this.x = x; this.y = y; }
}

class Participant {
    String name;
    String[] moveStrategy;
    public Participant(String name, String[] moveStrategy) { this.name = name; this.moveStrategy = moveStrategy; }
}

class Result {
    Participant participant;
    int steps;
    String[][] map;
    public Result(Participant participant, int steps, String[][] map) { this.participant = participant; this.steps = steps; this.map = map; }
}

public class TowerDefense {

    private static final int UNWALKABLE = -1;
    private static final int WALKABLE = 0;

    private static class SimOutput {
        int minSteps;
        String text;
        SimOutput(int minSteps, String text) { this.minSteps = minSteps; this.text = text; }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SimOutput blue = runSimulation(scanner, "BLUE TEAM ENTERED RED TOWER");
        SimOutput red = runSimulation(scanner, "RED TEAM ENTERED BLUE TOWER");

        if (blue == null || red == null || blue.minSteps == -1 || red.minSteps == -1) {
            scanner.close();
            return;
        }

        System.out.print(blue.text);
        System.out.println();
        System.out.print(red.text);
        System.out.println();

        if (blue.minSteps < red.minSteps) {
            System.out.println("BLUE TOWER TEAM IS WINNER");
            System.out.println(blue.minSteps + " steps vs " + red.minSteps + " steps");
        } else if (red.minSteps < blue.minSteps) {
            System.out.println("RED TOWER TEAM IS WINNER");
            System.out.println(red.minSteps + " steps vs " + blue.minSteps + " steps");
        } else {
            System.out.println("BOTH TEAMS ARE TIED, NO WINNER");
        }
        scanner.close();
    }

    private static SimOutput runSimulation(Scanner scanner, String header) {
        if (!scanner.hasNextLine()) return new SimOutput(-1, "");
        int size = Integer.parseInt(scanner.nextLine());
        int[][] labyrinth = new int[size][size];
        boolean[][] walkableFlags = new boolean[size][size];

        for (int i = 0; i < size; i++) for (int j = 0; j < size; j++) labyrinth[i][j] = UNWALKABLE;

        String[] walkableCoordsStr = scanner.nextLine().split(" ");
        for (String s : walkableCoordsStr) {
            String[] xy = s.split(",");
            int x = Integer.parseInt(xy[0]); int y = Integer.parseInt(xy[1]);
            labyrinth[y][x] = WALKABLE;
            walkableFlags[y][x] = true;
        }
        String[] firstCoord = walkableCoordsStr[0].split(",");
        String[] lastCoord = walkableCoordsStr[walkableCoordsStr.length - 1].split(",");
        Coordinate start = new Coordinate(Integer.parseInt(firstCoord[0]), Integer.parseInt(firstCoord[1]));
        Coordinate finish = new Coordinate(Integer.parseInt(lastCoord[0]), Integer.parseInt(lastCoord[1]));

        int numParticipants = Integer.parseInt(scanner.nextLine());
        Participant[] participants = new Participant[numParticipants];
        for (int i = 0; i < numParticipants; i++) {
            String[] line = scanner.nextLine().split(" ");
            String name = line[0];
            String[] strategy = new String[4];
            System.arraycopy(line, 1, strategy, 0, 4);
            participants[i] = new Participant(name, strategy);
        }

        PriorityQueue resultsQueue = new PriorityQueue();
        for (Participant p : participants) {
            boolean[][] visited = new boolean[size][size];
            Stack pathStack = new Stack(size * size);
            findPathRecursive(start, finish, p, labyrinth, visited, pathStack);
            Coordinate[] finalPath = pathStack.getPath();
            int steps = finalPath.length;
            String[][] resultMap = generateMap(size, walkableFlags, finalPath);
            resultsQueue.enqueue(new Result(p, steps, resultMap));
        }

        StringBuilder sb = new StringBuilder();
        sb.append(header).append('\n');

        PriorityQueue summaryQueue = new PriorityQueue();
        int minSteps = Integer.MAX_VALUE;

        while (!resultsQueue.isEmpty()) {
            Result res = resultsQueue.dequeue();
            if (res.steps < minSteps) minSteps = res.steps;
            summaryQueue.enqueue(res);
            sb.append(res.participant.name).append('\n');
            printMapTo(sb, res.map, size);
        }
        sb.append(" ").append('\n');

        boolean first = true;
        while (!summaryQueue.isEmpty()) {
            Result res = summaryQueue.dequeue();
            if (first) {
                sb.append("FASTEST ").append(res.participant.name).append(' ').append(res.steps).append(" steps").append('\n');
                first = false;
            } else {
                sb.append(res.participant.name).append(' ').append(res.steps).append(" steps").append('\n');
            }
        }
        if (minSteps == Integer.MAX_VALUE) minSteps = -1;
        return new SimOutput(minSteps, sb.toString());
    }

    private static void findPathRecursive(Coordinate current, Coordinate finish, Participant p, int[][] labyrinth, boolean[][] visited, Stack pathStack) {
        int x = current.x;
        int y = current.y;

        visited[y][x] = true;
        pathStack.push(current);

        if (x == finish.x && y == finish.y) {
            return;
        }

        for (String move : p.moveStrategy) {
            int nextX = x;
            int nextY = y;
            if (move.equals("UP")) nextY++;
            else if (move.equals("DOWN")) nextY--;
            else if (move.equals("RIGHT")) nextX++;
            else if (move.equals("LEFT")) nextX--;

            if (isValidMove(nextX, nextY, labyrinth, visited)) {
                findPathRecursive(new Coordinate(nextX, nextY), finish, p, labyrinth, visited, pathStack);

                Coordinate lastVisited = pathStack.peek();
                if (lastVisited != null && lastVisited.x == finish.x && lastVisited.y == finish.y) {
                    return;
                }
            }
        }
    }

    private static boolean isValidMove(int x, int y, int[][] labyrinth, boolean[][] visited) {
        int size = labyrinth.length;
        if (x < 0 || x >= size || y < 0 || y >= size) return false;
        return labyrinth[y][x] != UNWALKABLE && !visited[y][x];
    }

    private static String[][] generateMap(int size, boolean[][] walkableFlags, Coordinate[] path) {
        String[][] map = new String[size][size];
        int[][] pathOrder = new int[size][size];

        for (int i = 0; i < path.length; i++) {
            pathOrder[path[i].y][path[i].x] = i + 1;
        }

        for (int i = size - 1; i >= 0; i--) {
            for (int j = 0; j < size; j++) {
                if (pathOrder[i][j] > 0) {
                    map[i][j] = String.format("[%02d]", pathOrder[i][j]);
                } else if (walkableFlags[i][j]) {
                    map[i][j] = "[OO]";
                } else {
                    map[i][j] = "[XX]";
                }
            }
        }
        return map;
    }

    private static void printMapTo(StringBuilder sb, String[][] map, int size) {
        for (int i = size - 1; i >= 0; i--) {
            for (int j = 0; j < size; j++) {
                sb.append(map[i][j]);
            }
            sb.append('\n');
        }
    }

    private static void printMap(String[][] map, int size) {
        for (int i = size - 1; i >= 0; i--) {
            for (int j = 0; j < size; j++) {
                System.out.print(map[i][j]);
            }
            System.out.println();
        }
    }
}