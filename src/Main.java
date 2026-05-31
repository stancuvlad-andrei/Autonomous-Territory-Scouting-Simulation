import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {
    public static void main(String[] args) {
        // GUI
        MapGrid grid = new MapGrid();
        grid.setVisible(true);
    }

    public static void bootJADE(MapGrid grid, int numScouts, int numAssessors) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");
        p.setParameter(Profile.GUI, "false");
        AgentContainer mainContainer = rt.createMainContainer(p);

        try {
            // Deploy 1 Coordinator
            AgentController coord = mainContainer.createNewAgent("Coordinator",
                    CoordinatorAgent.class.getName(), new Object[]{grid});
            coord.start();

            // Deploy N Scouts
            for (int i = 1; i <= numScouts; i++) {
                mainContainer.createNewAgent("Scout_" + i,
                        ScoutAgent.class.getName(), new Object[]{grid}).start();
            }

            // Deploy N Assessors
            for (int i = 1; i <= numAssessors; i++) {
                mainContainer.createNewAgent("Assessor_" + i,
                        AssessorAgent.class.getName(), new Object[]{grid}).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}