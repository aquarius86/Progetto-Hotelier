package Server;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.ArrayList;

public class HOTELIERServer implements Runnable {

    private Socket client;
    private ServerHotelier server;
    private ServerNotify notify;

    public HOTELIERServer(Socket client, ServerHotelier server, ServerNotify notify) {
        this.client = client;
        this.server = server;
        this.notify = notify;
    }

    public void run() {
        BufferedReader reader = null;
        BufferedWriter writer = null;
        String comando = "", password = "", username = "";
        int i;

        try {
            reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        boolean avvio = true;

        while (avvio) {

            try {
                comando = reader.readLine();
                i = controlloComando(comando);
                if (i == -1) {
                    System.out.println("Il comando inserito dell'utente è errato");
                    writer.write("Errore comando\n");
                    writer.flush();
                } else {
                    // effettua il login
                    if (i == 1) {
                        try {
                            boolean loopLogin = false;
                            System.out.println(" Login utente");

                            writer.write("->username: \n");
                            writer.flush();
                            username = reader.readLine().trim();

                            writer.write("->password: \n");
                            writer.flush();
                            password = reader.readLine();

                            // controllo se l'username o la password non sono vuoti
                            if (username.equals("")) {
                                System.out.println("Username vuoto");
                                writer.write("--Username vuoto\n");
                                writer.flush();
                            } else if (password.equals("")) {
                                System.out.println("Password vuota");
                                writer.write("--Password vuota\n");
                                writer.flush();
                            } else {
                                // controllo se l'utente esiste e se non è online
                                if (server.PresenzaUtente(username)) {
                                    if (server.ControlloPassword(username, password)) {
                                        if (server.ControlloLogin(username) == 0) {
                                            loopLogin = true;
                                            System.out.println("Login eseguito con successo");
                                            writer.write("successo\n");
                                            writer.flush();
                                        } else {
                                            System.out.println("Utente gia online");
                                            writer.write("--Utente gia online\n");
                                            writer.flush();
                                        }
                                    } else {
                                        System.out.println("Password errata");
                                        writer.write("--Password errata\n");
                                        writer.flush();
                                    }
                                } else {
                                    System.out.println("Utente inesistente");
                                    writer.write("--Utente inesistente\n");
                                    writer.flush();
                                }
                            }

                            ArrayList<String> city = new ArrayList<String>();
                            ArrayList<String> notifyHotel = new ArrayList<String>();

                            // Avvio un loop in cui l'utente è online
                            while (loopLogin) {
                                comando = reader.readLine();
                                i = controlloComando2(comando);
                                if (i == -1) {
                                    writer.write("Errore comando\n");
                                    writer.flush();
                                } else {
                                    // Effettua il logout
                                    if (i == 1) {
                                        writer.write("Esecuzione logout, inserire il tuo username: \n");
                                        writer.flush();
                                        String user = reader.readLine();
                                        if (user.equals(username)) {
                                            if (server.checkUserOnline(username)) {
                                                server.logout(username);
                                                System.out.println("Logout effettuato");
                                                loopLogin = false;
                                                writer.write("Logout effettuato\n");
                                                writer.flush();

                                            } else {
                                                System.out.println("Errore nel logout");
                                                writer.write("Errore nel logout\n");
                                                writer.flush();
                                            }
                                        } else {
                                            System.out.println("Username errato");
                                            writer.write("Username errato\n");
                                            writer.flush();
                                        }

                                    }
                                    // Cerca tutti gli hotel di una citta
                                    else if (i == 2) {
                                        System.out.println("Ricerca hotel");

                                        writer.write("Seleziona una scelta\n");
                                        writer.flush();
                                        comando = reader.readLine();
                                        // Cerca tutti gli hotel di una citta
                                        if (comando.equals("serchAllHotel")) {

                                            writer.write("Scrivi la citta in cui desideri cercare hotel: \n");
                                            writer.flush();

                                            String citta = reader.readLine();

                                            System.out.format("Cerca gli hotel della citta di '%s'\n", citta);

                                            if (server.serchAllHotels(citta)) {
                                                writer.write(citta + "\n");
                                                writer.flush();
                                            } else {
                                                writer.write("Nessuno\n");
                                                writer.flush();
                                            }

                                        }
                                        // Cerca un hotel di una citta
                                        else if (comando.equals("serchHotel")) {
                                            writer.write("Scrivi 'citta' dell'hotel che desideri cercare: \n");
                                            writer.flush();
                                            String citta = reader.readLine();

                                            writer.write("Scrivi 'nome hotel' dell'hotel che desideri cercare: \n");
                                            writer.flush();
                                            String nomeHotel = reader.readLine();

                                            System.out.format("Cerca l'hotel '%s' della citta di '%s'\n", nomeHotel,
                                                    citta);

                                            if (server.cercaCitta(citta)) {
                                                int p = server.serchHotel(citta, nomeHotel);
                                                if (p == -1) {
                                                    writer.write("Hotel non trovato\n");
                                                    writer.flush();
                                                } else {
                                                    writer.write(p + "\n");
                                                    writer.flush();
                                                }
                                            } else {
                                                writer.write("Citta non trovata\n");
                                                writer.flush();
                                            }

                                        }
                                        // in caso di comando sbagliato
                                        else {
                                            writer.write("Comando errato\n");
                                            writer.flush();
                                        }
                                    }
                                    // Esegue una recensione di un hotel
                                    else if (i == 3) {
                                        city = notify.getCityNotify(username);
                                        notifyHotel = server.getNotifyHotel(city);
                                        String citta, nomeHotel;
                                        float globalScore = 0;
                                        int[] singleScores = new int[4];

                                        writer.write("Scrivi 'nome hotel' dell'hotel che desideri recensire: \n");
                                        writer.flush();
                                        nomeHotel = reader.readLine();

                                        writer.write("Scrivi 'citta' dell'hotel che desideri recensire: \n");
                                        writer.flush();
                                        citta = reader.readLine();

                                        writer.write("Inserire una votazione da 0 a 5 sui vari servizi:\n");
                                        writer.flush();

                                        String ss = reader.readLine();
                                        String[] splits = ss.split(" ");

                                        singleScores[0] = Integer.parseInt(splits[0]);
                                        singleScores[1] = Integer.parseInt(splits[1]);
                                        singleScores[2] = Integer.parseInt(splits[2]);
                                        singleScores[3] = Integer.parseInt(splits[3]);

                                        boolean ok = true;
                                        for (int j = 0; j < 4; j++) {
                                            if (singleScores[j] < 0 & singleScores[j] > 5)
                                                ok = false;
                                        }

                                        if (ok) {
                                            int n = server.insertReview(citta, nomeHotel, globalScore, singleScores);
                                            if (n != -1) {
                                                server.addRatesUser(username);

                                                ArrayList<String> checkHotel = new ArrayList<String>();
                                                checkHotel = server.getNotifyHotel(city);
                                                boolean aggiornaHotel = false;
                                                for (int l = 0; l < checkHotel.size(); l++) {
                                                    if (!checkHotel.get(l).equals(notifyHotel.get(l)))
                                                        aggiornaHotel = true;
                                                }

                                                System.out.println("Recensione eseguita con successo");

                                                if (aggiornaHotel) {
                                                    writer.write("Aggiorna\n");
                                                    writer.flush();
                                                } else {
                                                    writer.write("Recensione\n");
                                                    writer.flush();
                                                }
                                            } else {
                                                System.out.println("Errore nella fase dei recensione");
                                                writer.write("Hotel o citta non trovata\n");
                                                writer.flush();
                                            }
                                        } else {
                                            System.out.println("Valori inseririti errati nella valutazione");
                                            writer.write("Hai inserito numeri errati per la valutazione,riprova\n");
                                            writer.flush();
                                        }
                                    }
                                    // Mostra la medaglia dell'utente
                                    else if (i == 4) {
                                        String medaglia = server.mostraMedaglia(username);
                                        System.out.println("Mostra medaglia");
                                        writer.write(medaglia + "\n");
                                        writer.flush();

                                    }
                                }

                            }

                        } catch (IOException e) {
                        }
                    } else if (i == 2) {
                        writer.write("Registrazione nuovo utente\n");
                        writer.flush();
                    }
                    // Cerca hotel
                    else if (i == 3) {
                        System.out.println("Ricerca hotel");

                        writer.write("Seleziona una scelta\n");
                        writer.flush();
                        comando = reader.readLine();
                        // Cerca tutti gli hotel di una citta
                        if (comando.equals("serchAllHotel")) {

                            writer.write("Scrivi la citta in cui desideri cercare hotel: \n");
                            writer.flush();

                            String citta = reader.readLine();

                            System.out.format("Cerca gli hotel della citta di '%s'\n", citta);

                            if (server.serchAllHotels(citta)) {
                                writer.write(citta + "\n");
                                writer.flush();
                            } else {
                                writer.write("Nessuno\n");
                                writer.flush();
                            }

                        }
                        // Cerca un hotel di una citta
                        else if (comando.equals("serchHotel")) {
                            writer.write("Scrivi 'citta' dell'hotel che desideri cercare: \n");
                            writer.flush();
                            String citta = reader.readLine();

                            writer.write("Scrivi 'nome hotel' dell'hotel che desideri cercare: \n");
                            writer.flush();
                            String nomeHotel = reader.readLine();

                            System.out.format("Cerca l'hotel '%s' della citta di '%s'\n", nomeHotel, citta);

                            if (server.cercaCitta(citta)) {
                                int p = server.serchHotel(citta, nomeHotel);
                                if (p == -1) {
                                    writer.write("Hotel non trovato\n");
                                    writer.flush();
                                } else {
                                    writer.write(p + "\n");
                                    writer.flush();
                                }
                            } else {
                                writer.write("Citta non trovata\n");
                                writer.flush();
                            }

                        }
                        // in caso di comando sbagliato
                        else {
                            writer.write("Comando errato\n");
                            writer.flush();
                        }
                    }

                    // Esce dal server
                    else if (i == 4) {
                        writer.write("Uscita dal server\n");
                        writer.flush();
                        System.out.println("uscita");
                        avvio = false;
                    }
                }
            } catch (IOException e) {

            }
        }

    }

    public int controlloComando(String comando) {
        int i;
        if (comando.equals("login"))
            i = 1;
        else if (comando.equals("registrazione"))
            i = 2;
        else if (comando.equals("cerca"))
            i = 3;
        else if (comando.equals("chiudi"))
            i = 4;
        else
            i = -1;
        return i;
    }

    public int controlloComando2(String comando) {
        int i;
        if (comando.equals("logout"))
            i = 1;
        else if (comando.equals("cerca"))
            i = 2;
        else if (comando.equals("recensione"))
            i = 3;
        else if (comando.equals("medaglia"))
            i = 4;
        else
            i = -1;
        return i;
    }

}
