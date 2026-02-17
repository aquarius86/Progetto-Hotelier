package Server.interfaceRMI;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.concurrent.ConcurrentHashMap;

import Server.Hotel;

public interface RegisterInferfaceRMI extends Remote {

    public String register(String username, String password) throws RemoteException;

    public void logout(String Username) throws RemoteException;

    public ConcurrentHashMap<Integer, Hotel> getHotel()throws RemoteException;
}
