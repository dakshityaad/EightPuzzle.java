import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

class PuzzleNode {
    int[][] state;
    int g, h;
    PuzzleNode parent;

    PuzzleNode(int[][] s, int g, int h, PuzzleNode p) {
        this.state = s;
        this.g = g;
        this.h = h;
        this.parent = p;
    }

    int f() {
        return g + h;
    }
}

public class EightPuzzle extends JFrame {

    JButton[][] buttons = new JButton[3][3];
    List<int[][]> solutionPath = new ArrayList<>();
    int step = 0;

    static int[][] goal = {
            {1,2,3},
            {4,5,6},
            {7,8,0}
    };

    public EightPuzzle() {
        setTitle("8 Puzzle A* Animated Simulation");
        setSize(400,400);
        setLayout(new GridLayout(3,3));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        for(int i=0;i<3;i++) {
            for(int j=0;j<3;j++) {
                buttons[i][j] = new JButton("");
                buttons[i][j].setFont(new Font("Arial", Font.BOLD, 30));
                add(buttons[i][j]);
            }
        }

        int[][] start = {
                {1,2,3},
                {4,0,6},
                {7,5,8}
        };

        solveAStar(start);
        animate();
        setVisible(true);
    }

    /* ---------- A* ALGORITHM ---------- */

    void solveAStar(int[][] start) {
        PriorityQueue<PuzzleNode> open = new PriorityQueue<>(Comparator.comparingInt(PuzzleNode::f));
        Set<String> closed = new HashSet<>();

        PuzzleNode startNode = new PuzzleNode(start, 0, manhattan(start), null);
        open.add(startNode);

        while(!open.isEmpty()) {
            PuzzleNode current = open.poll();

            if(Arrays.deepEquals(current.state, goal)) {
                buildPath(current);
                return;
            }

            closed.add(serialize(current.state));

            for(PuzzleNode child : generateChildren(current)) {
                if(!closed.contains(serialize(child.state))) {
                    open.add(child);
                }
            }
        }
    }

    /* ---------- ANIMATION ---------- */

    void animate() {
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {

            if(step < solutionPath.size()) {
                updateBoard(solutionPath.get(step));
                step++;
            }
        });
        timer.start();
    }

    void updateBoard(int[][] state) {
        for(int i=0;i<3;i++) {
            for(int j=0;j<3;j++) {
                if(state[i][j] == 0)
                    buttons[i][j].setText("");
                else
                    buttons[i][j].setText(String.valueOf(state[i][j]));
            }
        }
    }

    /* ---------- HELPERS ---------- */

    void buildPath(PuzzleNode node) {
        Stack<int[][]> stack = new Stack<>();
        while(node != null) {
            stack.push(node.state);
            node = node.parent;
        }
        while(!stack.isEmpty())
            solutionPath.add(stack.pop());
    }

    List<PuzzleNode> generateChildren(PuzzleNode node) {
        List<PuzzleNode> children = new ArrayList<>();
        int[] blank = findBlank(node.state);
        int x = blank[0], y = blank[1];

        int[][] moves = {{-1,0},{1,0},{0,-1},{0,1}};

        for(int[] m : moves) {
            int nx = x + m[0], ny = y + m[1];
            if(nx>=0 && ny>=0 && nx<3 && ny<3) {
                int[][] newState = copy(node.state);
                newState[x][y] = newState[nx][ny];
                newState[nx][ny] = 0;
                children.add(new PuzzleNode(newState, node.g+1, manhattan(newState), node));
            }
        }
        return children;
    }

    int manhattan(int[][] state) {
        int d = 0;
        for(int i=0;i<3;i++)
            for(int j=0;j<3;j++) {
                int v = state[i][j];
                if(v != 0) {
                    int gx = (v-1)/3;
                    int gy = (v-1)%3;
                    d += Math.abs(i-gx) + Math.abs(j-gy);
                }
            }
        return d;
    }

    int[] findBlank(int[][] s) {
        for(int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                if(s[i][j]==0) return new int[]{i,j};
        return null;
    }

    int[][] copy(int[][] s) {
        int[][] n = new int[3][3];
        for(int i=0;i<3;i++) n[i] = s[i].clone();
        return n;
    }

    String serialize(int[][] s) {
        StringBuilder sb = new StringBuilder();
        for(int[] r : s)
            for(int v : r) sb.append(v);
        return sb.toString();
    }

    public static void main(String[] args) {
        new EightPuzzle();
    }
}
