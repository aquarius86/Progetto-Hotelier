package Server;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.rmi.RemoteException;
import java.rmi.server.RemoteObject;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import Server.interfaceRMI.InterfaceServiceNotify;

public class ServiceNotify extends RemoteObject implements InterfaceServiceNotify {

    private ArrayList<String> cityHotels = new ArrayList<String>();
    private ArrayList<String> city;
    ConcurrentHashMap<Integer, Hotel> hotel;

    public ServiceNotify(ArrayList<String> city) {
        super();
        this.city = city;
    }

    @Override
    public ArrayList<String> getNotifyHotel() throws RemoteException {
        cityHotels = new ArrayList<String>();
        cercaHotel(city);
        synchronized (cityHotels) {
            return this.cityHotels;
        }
    }

    public ArrayList<String> getCity() {
        return this.city;
    }

    public void cercaHotel(ArrayList<String> city) {
        hotel = new ConcurrentHashMap<Integer, Hotel>();
        caricaHotel();
        int i, j, len = (int) hotel.mappingCount();

        for (j = 0; j < city.size(); j++) {
            boolean trovato = false;
            i = 0;
            while (i < len && !trovato) {
                if (hotel.get(i).getCity().equals(city.get(j))) {
                    trovato = true;
                    if (hotel.get(i).getRate() > 0)
                        cityHotels.add(hotel.get(i).getName());
                    else
                        cityHotels.add("Zero Recensioni");
                } else
                    i++;
            }
            if (!trovato)
                cityHotels.add("Citta Non Trovata");
        }
    }

    public void caricaHotel() {
        File listaHotel = new File("./fileTesto/Hotel.json");
        try {
            ObjectMapper objH = new ObjectMapper();
            FileInputStream fisH = new FileInputStream(listaHotel);
            FileChannel fileH = fisH.getChannel();
            ByteBuffer bufferH = ByteBuffer.allocate((int) fileH.size());
            fileH.read(bufferH);

            hotel = objH.readValue(bufferH.array(),
                    new TypeReference<ConcurrentHashMap<Integer, Hotel>>() {
                    });
            fisH.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
