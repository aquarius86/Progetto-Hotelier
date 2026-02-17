package Server;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.rmi.AlreadyBoundException;
import java.rmi.NoSuchObjectException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import Server.interfaceRMI.InterfaceServerNotity;
import Server.interfaceRMI.RegisterInferfaceRMI;

public class ServerMain {

    public static void main(String[] args) throws SocketException {

        ConfiguraServer cs = new ConfiguraServer();

        ThreadPoolExecutor executor = null;
        ServerHotelier serverHotelier = null;
        ServerNotify serverNotify = null;

        try {
            serverHotelier = new ServerHotelier();

            File listaUtenti = new File("./fileTesto/Login.json");
            File listaHotel = new File("./fileTesto/Hotel.json");

            // Carico file hotel
            try {
                ObjectMapper objH = new ObjectMapper();
                FileInputStream fisH = new FileInputStream(listaHotel);
                FileChannel fileH = fisH.getChannel();
                ByteBuffer bufferH = ByteBuffer.allocate((int) fileH.size());
                fileH.read(bufferH);

                ConcurrentHashMap<Integer, Hotel> hotel = objH.readValue(bufferH.array(),
                        new TypeReference<ConcurrentHashMap<Integer, Hotel>>() {
                        });
                serverHotelier.setHotel(hotel);
                fisH.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Carico file Utenti
            try {
                ObjectMapper objU = new ObjectMapper();
                FileInputStream fisU = new FileInputStream(listaUtenti);
                FileChannel fileU = fisU.getChannel();
                ByteBuffer bufferU = ByteBuffer.allocate((int) fileU.size());
                fileU.read(bufferU);

                ConcurrentHashMap<String, Utenti> utenti = objU.readValue(bufferU.array(),
                        new TypeReference<ConcurrentHashMap<String, Utenti>>() {
                        });
                serverHotelier.setUtenti(utenti);
                fisU.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

            serverNotify = new ServerNotify();
        } catch (RemoteException e) {
            System.err.println("Errore creazione oggetto ServerHotelier");
            e.printStackTrace();
        }

        rmi(serverHotelier, serverNotify, cs);

        Thread thread = null;
        try {
            ServerSocket server = new ServerSocket();
            server.bind(new InetSocketAddress(InetAddress.getByName(cs.getIndirizzoServer()), cs.getTcpPort()));
            executor = (ThreadPoolExecutor) Executors.newCachedThreadPool();
            System.out.println("Server connesso alla porta " + cs.getTcpPort());
            // Con GestoreThreadPool controllo periodicamente se operano dei thread, in caso
            // termina il sistema
            GestoreThreadPool pool = new GestoreThreadPool(server, executor, cs.periodo());
            thread = new Thread(pool);
            thread.setName("GestoreThreadPool");
            thread.start();

            while (true) {

                Socket client = server.accept();
                HOTELIERServer hotelierServer = new HOTELIERServer(client, serverHotelier, serverNotify);
                executor.execute(hotelierServer);
            }

        } catch (IOException e) {
            try {
                serverHotelier.setUtentiOffline();
                thread.join();
                System.out.println("Chiusura GestoreThreadPool");
                while (!executor.isTerminated())
                    ;
                System.out.println("Il server è stato chiuso con successo.");
            } catch (InterruptedException | NullPointerException e1) {
                e1.printStackTrace();
            } finally {
                try {
                    UnicastRemoteObject.unexportObject(serverHotelier, false);
                    UnicastRemoteObject.unexportObject(serverNotify, false);
                } catch (NoSuchObjectException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public static void rmi(ServerHotelier serverHotelier, ServerNotify serverNotify, ConfiguraServer cs) {

        try {
            RegisterInferfaceRMI stub = (RegisterInferfaceRMI) UnicastRemoteObject.exportObject(serverHotelier, 0);
            InterfaceServerNotity notifyStub = (InterfaceServerNotity) UnicastRemoteObject.exportObject(serverNotify,
                    0);

            LocateRegistry.createRegistry(cs.getRmiPort());
            Registry registry = LocateRegistry.getRegistry(cs.getRmiPort());

            registry.bind(cs.getHostServer(), stub);
            registry.bind(cs.getHostNotify(), notifyStub);

        } catch (RemoteException e) {
            System.err.println("Porta gia in uso");
        } catch (NullPointerException e) {
            System.out.println("serverHotelier o serverNotify null");
        } catch (AlreadyBoundException e) {
            System.out.println("Nome gia associato nel registro");
        }
    }
}
