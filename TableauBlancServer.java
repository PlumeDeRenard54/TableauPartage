

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.RemoteServer;
import java.rmi.server.ServerNotActiveException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TableauBlancServer implements ServiceDistributeur,Serializable{

    List<Dessin> dessinsListe = new ArrayList<>();
    Map<String,ServiceTableauBlanc> interlocuteurs = new HashMap<>();

    @Override
    public void distribuerMessage(Dessin d) throws RemoteException {
        try {
            String foreignIp = RemoteServer.getClientHost();

            if (this.interlocuteurs.containsKey(foreignIp)){
                dessinsListe.add(d);
                for ( ServiceTableauBlanc tab : interlocuteurs.values()){
                        tab.afficherMessage(d);

                }
            }
        } catch (ServerNotActiveException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Override
    public void enregistrerClient(ServiceTableauBlanc t) throws RemoteException {
        try {
            String foreignIp = RemoteServer.getClientHost();

            if (!this.interlocuteurs.containsKey(foreignIp)){
                this.interlocuteurs.put(foreignIp, t);

                for (Dessin d : dessinsListe){
                    t.afficherMessage(d);
                }
            }

        } catch (ServerNotActiveException e) {
            e.printStackTrace();
        }
    }
    
    
}
