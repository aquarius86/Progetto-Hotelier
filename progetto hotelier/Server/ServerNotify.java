package Server;


import java.rmi.RemoteException;
import java.rmi.server.RemoteServer;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import Server.interfaceRMI.InterfaceServerNotity;
import Server.interfaceRMI.InterfaceServiceNotify;

public class ServerNotify extends RemoteServer implements InterfaceServerNotity {

    // la lista dei clients registrati al servizio di notifica
    private ConcurrentHashMap<String, InterfaceServiceNotify> clients;

    // Costruttore
    public ServerNotify() throws RemoteException {
        super();
        clients = new ConcurrentHashMap<String, InterfaceServiceNotify>();
    }

    // registrazione al servizio da parte del client, è asincrono
    public void RegisterForCallback(InterfaceServiceNotify client, String username) throws RemoteException {
        clients.putIfAbsent(username, client); // aggiunge atomicamente se il valore non è presente
        System.out.println("Utente <" + username + "> aggiunto alla lista delle persone da notificare");
    }

    // devo eliminare la registrazione quando esco altrimenti se il client si
    // collega nuovamente, non trova lo stub corretto
    // perche non inserisco quello nuovo ma ho quello vecchio
    public void UnregisterForCallaback(InterfaceServiceNotify client, String username) throws RemoteException {
        if (clients.remove(username, client)) {
            System.out.println("<" + username + "> è stato rimosso correttamente dalla lista notifiche");
        } else {
            System.out.println("Non è stato possibile cancellare " + username);
        }
    }

    public ArrayList<String> getCityNotify(String username) {
        ArrayList<String> city = null;
        try {
            city = clients.get(username).getCity();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return city;
    }

}
