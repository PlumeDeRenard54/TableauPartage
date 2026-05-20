// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServiceTableauBlanc extends Remote {
   void afficherMessage(Dessin var1) throws RemoteException;

   void enregisterClient(ServiceTableauBlanc s, String ip) throws RemoteException;
}
