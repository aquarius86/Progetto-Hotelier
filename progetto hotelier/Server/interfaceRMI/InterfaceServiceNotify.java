package Server.interfaceRMI;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

public interface InterfaceServiceNotify extends Remote {

    public ArrayList<String> getNotifyHotel() throws RemoteException;

    public ArrayList<String> getCity() throws RemoteException;
}
