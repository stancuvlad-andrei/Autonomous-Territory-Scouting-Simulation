import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class MapGrid extends JFrame {
    public static final int UNKNOWN = 0, EMPTY = 1, RESOURCE = 2, HAZARD = 3, ASSESSED = 4;
    private EnvironmentPanel envPanel;
    private boolean isRunning = false;

    public MapGrid() {
        setTitle("Autonomous Territory Scouting Simulation");
        setSize(700, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Control Panel ---
        JPanel controlPanel = new JPanel();
        JComboBox<Integer> sizeCombo = new JComboBox<>(new Integer[]{10, 15, 20});
        JComboBox<Integer> scoutCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        JComboBox<Integer> assessorCombo = new JComboBox<>(new Integer[]{1, 2, 3});
        JComboBox<String> densityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        JButton startBtn = new JButton("Start Mission");

        controlPanel.add(new JLabel("Grid Size:")); controlPanel.add(sizeCombo);
        controlPanel.add(new JLabel("Scouts:")); controlPanel.add(scoutCombo);
        controlPanel.add(new JLabel("Assessors:")); controlPanel.add(assessorCombo);
        controlPanel.add(new JLabel("Density:")); controlPanel.add(densityCombo);
        controlPanel.add(startBtn);
        add(controlPanel, BorderLayout.NORTH);

        envPanel = new EnvironmentPanel();
        add(envPanel, BorderLayout.CENTER);

        startBtn.addActionListener(e -> {
            if (isRunning) return;
            isRunning = true;
            startBtn.setEnabled(false);
            sizeCombo.setEnabled(false);

            int size = (int) sizeCombo.getSelectedItem();
            envPanel.generateTrueGrid(size, (String) densityCombo.getSelectedItem());

            // Thread for JADE
            new Thread(() -> {
                Main.bootJADE(this, (int)scoutCombo.getSelectedItem(), (int)assessorCombo.getSelectedItem());
            }).start();
        });
    }

    public int getGridSize() { return envPanel.gridSize; }
    public int getVisibleState(int x, int y) { return envPanel.visibleGrid[x][y]; }
    public synchronized int revealCell(int x, int y) { return envPanel.revealCell(x, y); }
    public synchronized void updateCell(int x, int y, int type) { envPanel.updateCell(x, y, type); }
    public synchronized void updateAgent(String id, int x, int y, Color c) { envPanel.updateAgent(id, x, y, c); }
}

class EnvironmentPanel extends JPanel {
    int gridSize = 15;
    int[][] visibleGrid;
    int[][] trueGrid;
    private Map<String, AgentData> agents = new ConcurrentHashMap<>();

    class AgentData { int x, y; Color color; AgentData(int x, int y, Color c) { this.x = x; this.y = y; this.color = c; } }

    public void generateTrueGrid(int size, String densityStr) {
        this.gridSize = size;
        this.visibleGrid = new int[size][size]; // Defaults to 0 (UNKNOWN)
        this.trueGrid = new int[size][size];

        double density = densityStr.equals("High") ? 0.25 : (densityStr.equals("Medium") ? 0.15 : 0.05);
        Random r = new Random();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                trueGrid[i][j] = (r.nextDouble() < density) ? MapGrid.RESOURCE : MapGrid.EMPTY;
            }
        }
        agents.clear();
        repaint();
    }

    public int revealCell(int x, int y) {
        if (visibleGrid[x][y] == MapGrid.UNKNOWN) {
            visibleGrid[x][y] = trueGrid[x][y];
            repaint();
        }
        return visibleGrid[x][y];
    }

    public void updateCell(int x, int y, int type) { visibleGrid[x][y] = type; repaint(); }
    public void updateAgent(String id, int x, int y, Color c) { agents.put(id, new AgentData(x, y, c)); repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (visibleGrid == null) return;

        int cellSize = Math.min(getWidth(), getHeight()) / gridSize;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                switch(visibleGrid[i][j]) {
                    case MapGrid.UNKNOWN: g.setColor(new Color(245, 245, 245)); break;
                    case MapGrid.EMPTY: g.setColor(new Color(220, 220, 220)); break;
                    case MapGrid.RESOURCE: g.setColor(new Color(173, 216, 230)); break;
                    case MapGrid.ASSESSED: g.setColor(new Color(144, 238, 144)); break;
                }
                g.fillRect(i * cellSize, j * cellSize, cellSize, cellSize);
                g.setColor(Color.WHITE); g.drawRect(i * cellSize, j * cellSize, cellSize, cellSize);
            }
        }
        for (AgentData a : agents.values()) {
            g.setColor(a.color);
            g.fillOval(a.x * cellSize + 4, a.y * cellSize + 4, cellSize - 8, cellSize - 8);
            g.setColor(Color.BLACK);
            g.drawOval(a.x * cellSize + 4, a.y * cellSize + 4, cellSize - 8, cellSize - 8);
        }
    }
}