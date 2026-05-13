

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    
    public static void main(String[] args) throws Exception{
        TableauBlanc tableauBlanc = new TableauBlanc();
        ServiceTableauBlanc tableau = (ServiceTableauBlanc) UnicastRemoteObject.exportObject( tableauBlanc,0);

        Registry registry = LocateRegistry.getRegistry(args[0], 1099);
        System.out.println(Arrays.toString(registry.list()));
        ServiceDistributeur server = (ServiceDistributeur) registry.lookup("distributeur") ;
        tableauBlanc.setServer(server);
        server.enregistrerClient(tableau);

        String s;
        Scanner sc = new Scanner(System.in);

        while(!(s = sc.nextLine()).equals("q")) {
            String[] split = s.split(" ");
            if (split[0].equals("dessiner")) tableauBlanc.dessiner(split[1]);
            else System.out.println("Merci de donner un dessin à dessiner");
        }

    }

}
