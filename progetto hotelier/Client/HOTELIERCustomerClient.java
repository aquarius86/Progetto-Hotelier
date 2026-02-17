package Client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import Server.ServiceNotify;
import Server.interfaceRMI.InterfaceServerNotity;
import Server.interfaceRMI.InterfaceServiceNotify;
import Server.interfaceRMI.RegisterInferfaceRMI;

public class HOTELIERCustomerClient {

    @SuppressWarnings("resource")
    public static void main(String[] args) {

        InterfaceServerNotity notify = null;
        InterfaceServiceNotify stubNotify = null;
        InterfaceServiceNotify callback = null;
        RegisterInferfaceRMI server = null;
        Remote remoteObj;
        Socket socket = null;
        Registry registry = null;
        Scanner in = new Scanner(System.in);
        BufferedReader reader = null;
        BufferedWriter writer = null;
        ConfiguraClient cc = new ConfiguraClient();
        String comando = "", risposta = "", username = "", password = "";

        // Avvio il collegamento tcp con il server
        try {
            registry = LocateRegistry.getRegistry(cc.getRmiPort());

            remoteObj = registry.lookup(cc.getHostServer());

            server = (RegisterInferfaceRMI) remoteObj;

            socket = new Socket();
            try {
                socket.connect(new InetSocketAddress(InetAddress.getByName(cc.getIndirizzoServer()), cc.getTcpPort()));
            } catch (Exception e) {
                System.out.println("Indirizzo ip all' interno del file di configurazione client non corretto");
                try {
                    System.out.println("Inserire in 'Indirizzo del client', il seguente : "
                            + InetAddress.getLocalHost().getHostAddress());
                } catch (UnknownHostException e1) {
                    e1.printStackTrace();
                } 
                System.exit(0);
            }

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            boolean avvio = true;
            System.out.println("BENVENUTO SU HOTELIER");

            // Metto i comandi per far si che l'utente effettui le operazioni desiderate
            while (avvio) {
                System.out.println("\nScrivi uno dei seguenti comandi per usare i seguenti servizi:");
                System.out.println("-Login...................per accedere al tuo account");
                System.out.println("-Registrazione................per registarti sul nostro sito");
                System.out.println("-Cerca...................per cercare uno o più hotel");
                System.out.println("-Chiudi..................per uscire");
                System.out.println("Se vuoi fare una recensione di un hotel devi prima accedere al tuo account");
                System.out.println(
                        "Eseguendo il login puoi inserire alcune città e ti verrà notificato l'hotel con piu recensioni delle citta scelte");

                // Scrivo il comando da inviare al server e lo setto tutto a minuscolo per non
                // avere problemi di caratteri
                System.out.print("\n-->Inserire il comando: ");
                comando = in.nextLine().trim();
                comando = comando.toLowerCase();
                writer.write(comando + "\n");
                writer.flush();
                risposta = reader.readLine();
                System.out.print("\n");
                // Mando il comando al server che controlla il comando e se non è corretto manda
                // un errore altrimenti prosegue con l'operazione
                if (risposta.equals("Errore comando"))
                    System.out.println("Comando inserito non valido, riprova");
                else {
                    // Esegue il login
                    if (comando.equals("login")) {
                        System.out.println("Inserire username e password");
                        System.out.print(risposta);
                        username = in.nextLine().trim();
                        writer.write(username + "\n");
                        writer.flush();

                        risposta = reader.readLine();
                        System.out.print(risposta);
                        password = in.nextLine().trim();
                        writer.write(password + "\n");
                        writer.flush();

                        boolean loopLogin = false;
                        risposta = reader.readLine();

                        if (risposta.equals("successo")) {
                            loopLogin = true;
                            System.out.println(" -Accesso eseguito con successo\n");
                        } else
                            System.out.println(risposta);

                        ArrayList<String> hotel = new ArrayList<String>();
                        ArrayList<String> city = new ArrayList<String>();
                        // Registrazione alle notifiche
                        if (loopLogin) {
                            // faccio inserire al client le citta alle quali vuole riceve una notifica degli
                            // hotel
                            System.out.println(
                                    "Inserisci una o piu citta della quale vuoi riceve le notifiche sugli hotel");
                            System.out.println("Lista città:");
                            System.out.println("Aosta     Torino    Genova             Milano       Trento");
                            System.out.println("Venezia   Udine     Reggio-Emilia      Firenze      Perugia");
                            System.out.println("Ancona    Roma      L'Aquila           Campobasso   Napoli");
                            System.out.println("Bari      Potenza   Reggio-Calabria    Palermo      Cagliari\n");
                            System.out.print("-->");
                            String citys = in.nextLine().trim();
                            
                            while(citys.equals("")) {
                            	System.out.println("Non hai inserito nessuna città,inserire almeno una città della lista per il servizio notifiche");
                            	citys = in.nextLine().trim();
                            }
                            
                            citys = citys + " ";
                            String[] s = citys.split(" ");
                            for (String ss : s) {
                                ss = ss.trim();
                                if (!ss.equals(""))
                                    city.add(ss);
                            }

                            callback = new ServiceNotify(city);
                            hotel = callback.getNotifyHotel();
                            System.out.println("Ecco gli hotel con piu recensioni delle città che hai selezionato:");
                            for (int i = 0; i < hotel.size(); i++) {
                                System.out.println(city.get(i) + "-->" + hotel.get(i));
                            }

                            //REGISTRO IL CLIENT AL SERVIZIO NOTIFICA MEDAINTE RMI CALLBACK
                            notify = (InterfaceServerNotity) registry.lookup(cc.getHostNotify());
                            //mi restituisce il riferimento dello stub del client, quindi del servizio notifica del client
                            stubNotify = (InterfaceServiceNotify) UnicastRemoteObject.exportObject(callback, 0);
                            //chiamo il metodo remoto messo a disposizione del server per effettuare la registrazione al servizio notifica, 
                            //passandogli come parametri lo stub e il nome utente
                            notify.RegisterForCallback(stubNotify, username);
                        }

                        // Avvio del loop del login esce con il logout
                        while (loopLogin) {
                            System.out.println("\nScrivi uno dei comandi per usare i seguenti servizi:");
                            System.out.println("-Logout...................per uscire dal tuo account");
                            System.out.println("-Cerca....................per cercare uno o più hotel");
                            System.out.println("-Recensione...............per fare una recensione");
                            System.out.println("-Medaglia.................per mostrare la tua medaglia");
                            System.out.print("\n-->Inserire il comando: ");
                            comando = in.nextLine().trim();
                            comando = comando.toLowerCase();
                            writer.write(comando + "\n");
                            writer.flush();
                            risposta = reader.readLine();
                            System.out.print("\n");
                            if (risposta.equals("Errore comando"))
                                System.out.println("Comando inserito non valido, riprova");
                            else {
                                // esegue il logout, ed esce dal looplogin
                                if (comando.equals("logout")) {

                                    System.out.print(risposta);
                                    writer.write(in.nextLine().trim() + "\n");
                                    writer.flush();
                                    risposta = reader.readLine();
                                    if (risposta.equals("Logout effettuato")) {
                                        System.out.println(risposta);
                                        loopLogin = false;
                                        UnicastRemoteObject.unexportObject(callback, false);
                                        notify.UnregisterForCallaback(stubNotify, username);
                                    } else
                                        System.out.println(risposta);

                                }
                                // ricerca un hotel o tutti gli hotel di una citta
                                if (comando.equals("cerca")) {
                                    System.out.println(risposta);
                                    System.out.println("-->'1' se desideri cercare tutti gli hotel di una citta");
                                    System.out.println("-->'2' se desideri cercare un hotel di una città");
                                    System.out.print("-->Inserire la tua scelta: ");
                                    comando = in.nextLine().trim();
                                    System.out.print("\n");
                                    if (comando.equals("1")) {
                                        writer.write("serchAllHotel\n");
                                        writer.flush();

                                        System.out.print(reader.readLine());
                                        writer.write(in.nextLine().trim() + "\n");
                                        writer.flush();
                                        risposta = reader.readLine();
                                        if (risposta.equals("Nessuno"))
                                            System.out.println("Non è stato trovato nessun hotel in quella citta");
                                        else{
                                        	ConcurrentHashMap<Integer, Server.Hotel> hotels = new ConcurrentHashMap<Integer, Server.Hotel>();
                                            hotels=server.getHotel();
                                        	stampaAllHotel(risposta,hotels);
                                        	}
                                    } else if (comando.equals("2")) {
                                        writer.write("serchHotel\n");
                                        writer.flush();

                                        System.out.print(reader.readLine());
                                        writer.write(in.nextLine().trim() + "\n");
                                        writer.flush();

                                        System.out.print(reader.readLine());
                                        writer.write(in.nextLine().trim() + "\n");
                                        writer.flush();

                                        risposta = reader.readLine();
                                        if (risposta.equals("Hotel non trovato"))
                                            System.out.println(risposta);
                                        else if (risposta.equals("Citta non trovata"))
                                            System.out.println("Citta non trovata");
                                        else {
                                            int i = Integer.parseInt(risposta);
                                            ConcurrentHashMap<Integer, Server.Hotel> hotels = new ConcurrentHashMap<Integer, Server.Hotel>();
                                            hotels=server.getHotel();
                                            stampaHotel(i,hotels);
                                        }
                                    } else
                                        System.out.println("Comando errato");
                                }
                                // permette all'utente di fare una recensione di un hotel
                                if (comando.equals("recensione")) {

                                    System.out.println(risposta);
                                    writer.write(in.nextLine().trim() + "\n");
                                    writer.flush();

                                    System.out.println(reader.readLine());
                                    writer.write(in.nextLine().trim() + "\n");
                                    writer.flush();

                                    System.out.println(reader.readLine());

                                    int pulizia, posizione, servizi, qualita;
                                    
                                        System.out.print("->Pulizia: ");
                                        while (!in.hasNextInt()) {
                                            System.out.println("Valore non valido,riprova inserire un numero");
                                            System.out.print("->Pulizia: ");
                                            in.nextLine();
                                        }
                                        pulizia = in.nextInt();

                                        System.out.print("->Posizione: ");
                                        while (!in.hasNextInt()) {
                                            System.out.println("Valore non valido,riprova inserire un numero");
                                            System.out.print("->Posizione: ");
                                            in.nextLine();
                                        }
                                        posizione = in.nextInt();

                                        System.out.print("->Servizi: ");
                                        while (!in.hasNextInt()) {
                                            System.out.println("Valore non valido,riprova inserire un numero");
                                            System.out.print("->Servizi: ");
                                            in.nextLine();
                                        }
                                        servizi = in.nextInt();

                                        System.out.print("->Qualità: ");
                                        while (!in.hasNextInt()) {

                                            System.out.println("Valore non valido,riprova inserire un numero");
                                            System.out.print("->Qualità: ");
                                            in.nextLine();

                                        }
                                        qualita = in.nextInt();

                                    writer.write(pulizia + " " + posizione + " " + servizi + " " + qualita + "\n");
                                    writer.flush();

                                    risposta = reader.readLine();

                                    if (risposta.equals("Aggiorna")) {
                                        System.out.println("Recensione eseguita con successo");
                                        System.out.println("Aggiornamento hotel delle citta scelte:");
                                        hotel = callback.getNotifyHotel();
                                        for (int i = 0; i < hotel.size(); i++) {
                                            System.out.println(city.get(i) + "-->" + hotel.get(i));
                                        }
                                    } else if (risposta.equals("Recensione"))
                                        System.out.println("Recensione eseguita con successo");
                                    else
                                        System.out.println(risposta);
                                }
                                // mostra la medaglia dell'utente, assegnata in base al numero di recensioni
                                if (comando.equals("medaglia") || comando.equals("Medaglia")) {
                                    System.out.println(risposta);
                                }
                            }
                        }
                    }
                    // esegue la registrazione di un nuovo utente
                    if (comando.equals("registrazione")) {
                        System.out.println(risposta);

                        System.out.print("Inserire l'username: ");
                        username = in.nextLine().trim();
                        System.out.print("Inserire la password, almeno 5 caratteri: ");
                        password = in.nextLine().trim();

                        risposta = server.register(username, password);

                        System.out.println(risposta);
                    }
                    // ricerca un hotel o tutti gli hotel di una citta
                    if (comando.equals("cerca")) {
                        System.out.println(risposta);
                        System.out.println("-->'1' se desideri cercare tutti gli hotel di una citta");
                        System.out.println("-->'2' se desideri cercare un hotel di una città");
                        System.out.print("-->Inserire la tua scelta: ");
                        comando = in.nextLine().trim();
                        System.out.print("\n");
                        if (comando.equals("1")) {
                            writer.write("serchAllHotel\n");
                            writer.flush();

                            System.out.print(reader.readLine());
                            writer.write(in.nextLine().trim() + "\n");
                            writer.flush();
                            risposta = reader.readLine().trim();
                            if (risposta.equals("Nessuno"))
                                System.out.println("Non è stato trovato nessun hotel in quella citta");
                            else {
                            	ConcurrentHashMap<Integer, Server.Hotel> hotel = new ConcurrentHashMap<Integer, Server.Hotel>();
                                hotel=server.getHotel();
                            	stampaAllHotel(risposta,hotel);
                            	}
                        } else if (comando.equals("2")) {
                            writer.write("serchHotel\n");
                            writer.flush();

                            System.out.print(reader.readLine());
                            writer.write(in.nextLine().trim() + "\n");
                            writer.flush();

                            System.out.print(reader.readLine());
                            writer.write(in.nextLine().trim() + "\n");
                            writer.flush();

                            risposta = reader.readLine();
                            if (risposta.equals("Hotel non trovato"))
                                System.out.println(risposta);
                            else if (risposta.equals("Citta non trovata"))
                                System.out.println("Citta non trovata");
                            else {
                                int i = Integer.parseInt(risposta);
                                ConcurrentHashMap<Integer, Server.Hotel> hotel = new ConcurrentHashMap<Integer, Server.Hotel>();
                                hotel=server.getHotel();
                                stampaHotel(i,hotel);
                            }
                        } else
                            System.out.println("Comando errato");
                    }
                    // Chiudo il client
                    if (comando.equals("chiudi")) {

                        System.out.println(risposta);
                        avvio = false;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Errore nella comunicazione con il server");
            if (!username.equals("")) {
                try {
                    server.logout(username);
                } catch (RemoteException e1) {
                    e1.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            try {
                reader.close();
                writer.close();
                socket.close();

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

        }

    }

    // Stampa tutti gli hotel della citta
    private static void stampaAllHotel(String citta,ConcurrentHashMap<Integer, Server.Hotel> hotel) {
        int i = 0, j = 0;
        int len = (int) hotel.mappingCount();
        System.out.println("Sono stati trovato i segurenti hotel nella città di " + citta);
        while (i < len) {
            if (hotel.get(i).getCity().equals(citta)) {
                j++;
                System.out.format(" ->N.%d\n", j);
                System.out.println("  Nome: " + hotel.get(i).getName());
                System.out.println("  Descrizione: " + hotel.get(i).getDescription());
                System.out.println("  Telefono: " + hotel.get(i).getPhone());
                System.out.println("  Servizi: " + hotel.get(i).getServices());
                System.out.println("  Valutazioni: " + hotel.get(i).getRate());
                System.out.println("  " + hotel.get(i).getRating() + "\n");
                System.out.println("  " + hotel.get(i).getRatingsN() + "\n");
            }
            i++;
        }
    }

    // Stampa l'hotel con indice i
    private static void stampaHotel(int i,ConcurrentHashMap<Integer, Server.Hotel> hotel) {
        System.out.format("Ecco le informazione dell' hotel %s\n", hotel.get(i).getName());
        System.out.println("  Descrizione: " + hotel.get(i).getDescription());
        System.out.println("  Telefono: " + hotel.get(i).getPhone());
        System.out.println("  Servizi: " + hotel.get(i).getServices());
        System.out.println("  Valutazioni: " + hotel.get(i).getRate());
        System.out.println("  " + hotel.get(i).getRating() + "\n");
    }
}
