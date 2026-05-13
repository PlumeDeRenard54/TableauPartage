
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class MainServer {
    

    Registry registry;

    MainServer() throws RemoteException{

        registry = LocateRegistry.createRegistry(1099);

        ServiceDistributeur tab  = (ServiceDistributeur) UnicastRemoteObject.exportObject(new TableauBlancServer(),0);

        registry.rebind("distributeur", tab);

        System.out.println("Running on 1099");
    }

    public static void main(String[] args) throws RemoteException{
        new MainServer();
    }
}
