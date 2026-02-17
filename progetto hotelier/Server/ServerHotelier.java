package Server;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import Server.interfaceRMI.RegisterInferfaceRMI;

public class ServerHotelier extends RemoteException implements RegisterInferfaceRMI {

    ConcurrentHashMap<String, Utenti> utenti;
    ConcurrentHashMap<Integer, Hotel> hotel;

    public ServerHotelier() throws RemoteException {
        utenti = new ConcurrentHashMap<String, Utenti>();
        hotel = new ConcurrentHashMap<Integer, Hotel>();
    }

    // registrazione
    @Override
    public String register(String username, String password) throws RemoteException {
        if (password.length() < 5) {
            return (" -Password troppo corta, inserire almeno 5 caratteri");
        } else {
            if (!username.equals("") && !password.equals("")) {
                if (utenti.putIfAbsent(username, new Utenti(username, password)) == null) {
                    aggiornaUtenti();
                    return (" -Registrazione eseguita con successo");
                }
                return (" -Utente già esistente, prova un altro username");
            } else
                return (" -Il campo dell'username o password erano vuoti");
        }

    }

    // Controllo se un utente è online
    public boolean checkUserOnline(String username) {
        return utenti.get(username).getOnline();
    }

    // Controllo se l'utente è presente prima di fare il login
    public boolean PresenzaUtente(String username) {
        return utenti.containsKey(username);
    }

    // Controllo della password dell'utente che effettua il login
    public boolean ControlloPassword(String username, String password) {
        String pass = utenti.get(username).getPassword();
        if (pass.equals(password))
            return true;
        else
            return false;
    }

    // Controllo se l'utente è online, se non lo è lo mette online
    public int ControlloLogin(String username) {
        if (!utenti.get(username).getOnline()) {
            synchronized (utenti) {
                utenti.get(username).setOnline(true);
                aggiornaUtenti();
            }
            // ora è online
            return 0;
        } else
            // era gia online
            return 1;
    }

    // Effettuta il logout dell'utente
    public void logout(String username) {
        synchronized (utenti) {
            try {
                utenti.get(username).setOnline(false);
                aggiornaUtenti();
            } catch (Exception e) {
                System.out.println("Non si può effettuare il logout");
            }
        }
    }

    // In caso il server si spenga per un problema mette tutti gli utenti offline
    public void setUtentiOffline() {
        String username;
        synchronized (utenti) {
            Iterator<Map.Entry<String, Utenti>> iter = utenti.entrySet().iterator();
            while (iter.hasNext()) {
                username = iter.next().getKey();
                utenti.get(username).setOnline(false);
            }
        }
        aggiornaUtenti();
    }

    // Controllo se la citta in cui devo cercare un hotel esiste
    public boolean cercaCitta(String citta) {
        int i = 0, len = (int) hotel.mappingCount();
        while (i < len) {
            if (hotel.get(i).getCity().equals(citta))
                return true;
            i++;
        }
        return false;
    }

    // Cerco un hotel di una citta, se lo trovo ritorno la sua posizione del map
    public int serchHotel(String citta, String nomeHotel) {
        int i = 0, len = (int) hotel.mappingCount();
        while (i < len) {
            if (hotel.get(i).getCity().equals(citta)) {
                if (hotel.get(i).getName().equals(nomeHotel))
                    return i;
            }
            i++;
        }
        return -1;
    }

    // Cerco tutti gli hotel di una citta e li riordina in base al loro ranking
    public boolean serchAllHotels(String citta) {
        CityHotel cityHotel = new CityHotel();
        int i = 0, j = 0, n = 0;
        int conta = 0;
        float max = 0;
        int len = (int) hotel.mappingCount();
        while (i < len) {
            if (hotel.get(i).getCity().equals(citta)) {
                if (conta == 0)
                    j = i;
                conta++;

                if (hotel.get(i).getRate() > max) {
                    max = hotel.get(i).getRate();
                    n = i;
                }
            }
            i++;
        }

        if (conta == 0)
            return false;

        cityHotel = new CityHotel(hotel.get(n).getName(), hotel.get(n).getDescription(),
                hotel.get(n).getCity(), hotel.get(n).getPhone(), hotel.get(n).getRate(), hotel.get(n).getServices(),
                hotel.get(n).getRating(), hotel.get(n).getRatingsN());

        conta = conta + j;
        while (j < conta) {
            if (hotel.get(j).getRate() < max) {
                String name = hotel.get(j).getName();
                String description = hotel.get(j).getDescription();
                String city = hotel.get(j).getCity();
                String phone = hotel.get(j).getPhone();
                ArrayList<String> services = hotel.get(j).getServices();
                float rate = hotel.get(j).getRate();
                ConcurrentHashMap<String, Float> ratings = hotel.get(j).getRating();
                ConcurrentHashMap<String, ArrayList<Integer>> ratingsN = hotel.get(j).getRatingsN();
                hotel.get(j).setName(cityHotel.getName());
                hotel.get(j).setDescription(cityHotel.getDescription());
                hotel.get(j).setCity(cityHotel.getCity());
                hotel.get(j).setPhone(cityHotel.getPhone());
                hotel.get(j).setServices(cityHotel.getServices());
                hotel.get(j).setRate(cityHotel.getRate());
                hotel.get(j).setRating(cityHotel.getRating());
                hotel.get(j).setRatingsN(cityHotel.getRatingsN());
                hotel.get(n).setName(name);
                hotel.get(n).setDescription(description);
                hotel.get(n).setCity(city);
                hotel.get(n).setPhone(phone);
                hotel.get(n).setServices(services);
                hotel.get(n).setRate(rate);
                hotel.get(n).setRating(ratings);
                hotel.get(n).setRatingsN(ratingsN);
            }
            j++;
            i = j;

            max = 0;
            while (i < conta) {
                if (hotel.get(i).getRate() > max) {
                    max = hotel.get(i).getRate();
                    n = i;
                }
                i++;
            }
            cityHotel.setName(hotel.get(n).getName());
            cityHotel.setDescription(hotel.get(n).getDescription());
            cityHotel.setsetCity(hotel.get(n).getCity());
            cityHotel.setPhone(hotel.get(n).getPhone());
            cityHotel.setServices(hotel.get(n).getServices());
            cityHotel.setRate(hotel.get(n).getRate());
            cityHotel.setRating(hotel.get(n).getRating());
            cityHotel.setRatingsN(hotel.get(n).getRatingsN());
        }

        aggiornaHotel();

        return true;
    }

    // Esegue una recensione
    public int insertReview(String citta, String nomeHotel, float globalScore, int[] Scores) {
        int n = serchHotel(citta, nomeHotel);
        int[] singleScores = Scores;
        if (n >= 0) {
            ConcurrentHashMap<String, ArrayList<Integer>> voteN = hotel.get(n).getRatingsN();
            voteN.get("cleaning").add(singleScores[0]);
            voteN.get("position").add(singleScores[1]);
            voteN.get("services").add(singleScores[2]);
            voteN.get("quality").add(singleScores[3]);

            hotel.get(n).setRatingsN(voteN);
            int div = voteN.get("cleaning").size();

            float c = 0, p = 0, s = 0, q = 0;
            for (int i = 0; i < div; i++) {
                c += voteN.get("cleaning").get(i);
                p += voteN.get("position").get(i);
                s += voteN.get("services").get(i);
                q += voteN.get("quality").get(i);
            }

            c = c / div;
            p = p / div;
            s = s / div;
            q = q / div;

            ConcurrentHashMap<String, Float> vote = new ConcurrentHashMap<String, Float>();
            vote.putIfAbsent("cleaning", c);
            vote.putIfAbsent("position", p);
            vote.putIfAbsent("services", s);
            vote.putIfAbsent("quality", q);

            hotel.get(n).setRating(vote);

            globalScore = (c + p + s + q) / 4;
            hotel.get(n).setRate(globalScore);

            serchAllHotels(citta);
        }

        return n;
    }

    // Aumenta le valutazioni di un utente
    public void addRatesUser(String username) {
        utenti.get(username).addRates();
        aggiornaUtenti();
    }

    // Ottiene una medaglia in base al numero di recensioni dell'utente
    public String mostraMedaglia(String username) {
        Medaglia medaglia = new Medaglia(utenti.get(username).getRates());
        return medaglia.getMedaglia();
    }

    // metto in una lista i primi hotel di ogni citta scelta dall'ultente, per la
    // notifica
    public ArrayList<String> getNotifyHotel(ArrayList<String> city) {
        ArrayList<String> hotels = new ArrayList<String>();
        int i, j, len = (int) hotel.mappingCount();

        for (j = 0; j < city.size(); j++) {
            boolean trovato = false;
            i = 0;
            while (i < len && !trovato) {
                if (hotel.get(i).getCity().equals(city.get(j))) {
                    trovato = true;
                    hotels.add(hotel.get(i).getName());
                }
                i++;
            }
            if (!trovato)
                hotels.add("Città Non Trovata");
        }
        return hotels;
    }

    // Aggiorna il file della lista utenti
    public void aggiornaUtenti() {
        File listaUtenti = new File("./fileTesto/Login.json");
        try {
            ObjectMapper obj = new ObjectMapper();
            FileOutputStream out = new FileOutputStream(listaUtenti);
            FileChannel fc = out.getChannel();
            ByteBuffer buffer = ByteBuffer.allocate((int) fc.size());

            obj.enable(SerializationFeature.INDENT_OUTPUT);
            byte[] bytes = obj.writeValueAsBytes(utenti);
            buffer = ByteBuffer.wrap(bytes);
            fc.write(buffer);
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Aggiorna il file della lista degli hotel
    public void aggiornaHotel() {
        File listaHotel = new File("./fileTesto/Hotel.json");
        try {
            ObjectMapper obj = new ObjectMapper();
            FileOutputStream out = new FileOutputStream(listaHotel);
            FileChannel fc = out.getChannel();
            ByteBuffer buffer = ByteBuffer.allocate((int) fc.size());

            obj.enable(SerializationFeature.INDENT_OUTPUT);
            byte[] bytes = obj.writeValueAsBytes(hotel);
            buffer = ByteBuffer.wrap(bytes);
            fc.write(buffer);
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public ConcurrentHashMap<Integer, Hotel> getHotel(){
    	return hotel;
    }

    public void setUtenti(ConcurrentHashMap<String, Utenti> utenti) {
        this.utenti = utenti;
    }

    public void setHotel(ConcurrentHashMap<Integer, Hotel> hotel) {
        this.hotel = hotel;
    }

}
