package Server.interfaceRMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceServerNotity extends Remote {

    // registrazione per la callback
    public void RegisterForCallback(InterfaceServiceNotify client, String nome) throws RemoteException;

    // tolgo la registrazione
    public void UnregisterForCallaback(InterfaceServiceNotify client, String nome) throws RemoteException;

}
