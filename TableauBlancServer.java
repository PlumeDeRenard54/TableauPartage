

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.RemoteServer;
import java.rmi.server.ServerNotActiveException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TableauBlancServer implements ServiceDistributeur,Serializable{

    Map<String,ServiceTableauBlanc> interlocuteurs = new HashMap<>();

    @Override
    public void enregistrerClient(ServiceTableauBlanc t) throws RemoteException {
        try {
            String foreignIp = RemoteServer.getClientHost();
            this.interlocuteurs.put(foreignIp, t);

            for (String interlocuteur : interlocuteurs.keySet()) {
                t.enregisterClient(interlocuteurs.get(interlocuteur), interlocuteur);
                interlocuteurs.get(interlocuteur).enregisterClient(t, foreignIp);
            }
        } catch (ServerNotActiveException e) {
            e.printStackTrace();
        }
    }
    
    
}
