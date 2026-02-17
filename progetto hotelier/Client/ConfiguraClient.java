package Client;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ConfiguraClient {
    File fileConfg = new File("./fileTesto/ConfgClient.json");
    private String indirizzoServer;
    private int tcpPort;
    private int multicatPort;
    private String multicastAddress;
    private int rmiPort;
    private String hostServer, hostNotify;

    public ConfiguraClient() {
        try {
            JsonParser parser = new JsonParser();
            JsonObject object = parser.parse(new FileReader(fileConfg)).getAsJsonObject();
            indirizzoServer = object.get("indirizzoServer").getAsString();
            multicatPort = object.get("multicatPort").getAsInt();
            multicastAddress = object.get("multicastAddress").getAsString();
            tcpPort = object.get("tcpPort").getAsInt();
            rmiPort = object.get("rmiPort").getAsInt();
            hostServer = object.get("hostServer").getAsString();
            hostNotify = object.get("hostNotify").getAsString();
        } catch (FileNotFoundException e) {

        }
    }

    public String getIndirizzoServer() {
        return indirizzoServer;
    }

    public int getTcpPort() {
        return tcpPort;
    }

    public int getMulticatPort() {
        return multicatPort;
    }

    public String getMulticastAddress() {
        return multicastAddress;
    }

    public int getRmiPort() {
        return rmiPort;
    }

    public String getHostServer() {
        return hostServer;
    }

    public String getHostNotify() {
        return hostNotify;
    }
}
