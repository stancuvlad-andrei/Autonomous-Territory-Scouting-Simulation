import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import java.util.ArrayList;
import java.util.List;

public class CoordinatorAgent extends Agent {
    private List<String> pendingResources = new ArrayList<>();
    private List<AID> idleAssessors = new ArrayList<>();

    @Override
    protected void setup() {
        System.out.println("Coordinator " + getLocalName() + " standing by.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.INFORM) {
                        // Scout found a resource
                        if (!msg.getContent().startsWith("DONE")) {
                            pendingResources.add(msg.getContent());
                            System.out.println("[Coordinator] Added resource to queue: " + msg.getContent());
                        } else {
                            // Assessor finished a job
                            System.out.println("[Coordinator] Assessor finished evaluating.");
                        }
                        assignTasks();
                    }
                    else if (msg.getPerformative() == ACLMessage.REQUEST) {
                        // Assessor is reporting for duty
                        idleAssessors.add(msg.getSender());
                        assignTasks();
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void assignTasks() {
        while (!pendingResources.isEmpty() && !idleAssessors.isEmpty()) {
            String coords = pendingResources.remove(0);
            AID assessor = idleAssessors.remove(0);

            ACLMessage dispatch = new ACLMessage(ACLMessage.PROPOSE);
            dispatch.addReceiver(assessor);
            dispatch.setContent(coords);
            send(dispatch);

            System.out.println("[Coordinator] Dispatched " + assessor.getLocalName() + " to " + coords);
        }
    }
}