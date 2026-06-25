package BUEService;

import java.rmi.registry.LocateRegistry;
import java.rmi.Naming;
import javax.swing.SwingUtilities;

public class BUEServiceMain {
    public static void main(String[] args) {
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");

        SwingUtilities.invokeLater(() -> {
            ServiceLogger logger = null;
            try {
                BUEServiceGUI serviceGUI = new BUEServiceGUI();
                logger = serviceGUI;

                // Start RMI registry
                try {
                    LocateRegistry.createRegistry(600);
                    logger.log("RMI Registry started on port 600.");
                } catch (Exception e) {
                    logger.log("RMI Registry already running on port 600.");
                }

                // Create and Connect the service implementation
                BUEServiceImpl service = new BUEServiceImpl(logger);
                String serviceURL = "rmi://127.0.0.1:600/BUEService";
                Naming.rebind(serviceURL, service);

            } catch (Exception e) {
                String errorMessage = "Failed to start BUEService: " + e.getMessage();
                if (logger != null) {
                    logger.log(errorMessage);
                }
                e.printStackTrace();
            }
        });
    }
}