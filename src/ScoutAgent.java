import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import java.awt.Color;

public class ScoutAgent extends Agent {
    private MapGrid grid;
    private int x = 0, y = 0;
    private int targetX = -1, targetY = -1;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) grid = (MapGrid) args[0];

        x = grid.getGridSize() / 2; y = grid.getGridSize() / 2;

        addBehaviour(new TickerBehaviour(this, 150) {
            @Override
            protected void onTick() {
                if (targetX == -1 || grid.getVisibleState(targetX, targetY) != MapGrid.UNKNOWN) {
                    findNearestUnknown();
                }

                if (targetX == -1) {
                    System.out.println(getLocalName() + ": Map fully explored. Shutting down.");
                    grid.updateAgent(getLocalName(), -100, -100, Color.BLACK);
                    doDelete();
                    return;
                }

                if (x < targetX) x++; else if (x > targetX) x--;
                else if (y < targetY) y++; else if (y > targetY) y--;

                grid.updateAgent(getLocalName(), x, y, Color.MAGENTA);

                if (x == targetX && y == targetY) {
                    int state = grid.revealCell(x, y);
                    if (state == MapGrid.RESOURCE) {
                        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                        msg.addReceiver(new AID("Coordinator", AID.ISLOCALNAME));
                        msg.setContent(x + "," + y);
                        send(msg);
                    }
                    targetX = -1;
                }
            }
        });
    }

    private void findNearestUnknown() {
        int minDist = Integer.MAX_VALUE;
        targetX = -1; targetY = -1;
        for (int i = 0; i < grid.getGridSize(); i++) {
            for (int j = 0; j < grid.getGridSize(); j++) {
                if (grid.getVisibleState(i, j) == MapGrid.UNKNOWN) {
                    int dist = Math.abs(x - i) + Math.abs(y - j);
                    if (dist < minDist) {
                        minDist = dist;
                        targetX = i;
                        targetY = j;
                    }
                }
            }
        }
    }
}