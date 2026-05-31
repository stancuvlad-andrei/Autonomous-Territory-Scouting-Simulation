import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import java.awt.Color;

public class AssessorAgent extends Agent {
    private MapGrid grid;
    private int currentX = 0;
    private int currentY = 0;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) grid = (MapGrid) args[0];

        currentX = grid.getGridSize() / 2; currentY = grid.getGridSize() / 2;

        sendReadyMessage();

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null && msg.getPerformative() == ACLMessage.PROPOSE) {
                    String[] coords = msg.getContent().split(",");
                    int targetX = Integer.parseInt(coords[0]);
                    int targetY = Integer.parseInt(coords[1]);

                    // Travel Animation Loop
                    while (currentX != targetX || currentY != targetY) {
                        if (currentX < targetX) currentX++;
                        else if (currentX > targetX) currentX--;
                        if (currentY < targetY) currentY++;
                        else if (currentY > targetY) currentY--;

                        grid.updateAgent(getLocalName(), currentX, currentY, Color.ORANGE);
                        try { Thread.sleep(200); } catch (InterruptedException e) {}
                    }

                    grid.updateCell(targetX, targetY, MapGrid.ASSESSED);

                    ACLMessage doneMsg = new ACLMessage(ACLMessage.INFORM);
                    doneMsg.addReceiver(new AID("Coordinator", AID.ISLOCALNAME));
                    doneMsg.setContent("DONE");
                    send(doneMsg);

                    sendReadyMessage();
                } else {
                    block();
                }
            }
        });
    }

    private void sendReadyMessage() {
        ACLMessage req = new ACLMessage(ACLMessage.REQUEST);
        req.addReceiver(new AID("Coordinator", AID.ISLOCALNAME));
        req.setContent("READY");
        send(req);
    }
}