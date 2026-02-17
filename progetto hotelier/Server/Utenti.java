package Server;

import java.io.Serializable;

public class Utenti implements Serializable {
    private String username, password;
    private int rates;
    private boolean online;

    public Utenti(String username, String password, int rates, boolean online) {
        this.username = username;
        this.password = password;
        this.rates = rates;
        this.online = online;
    }

    public Utenti(String username, String password) {
        this.username = username;
        this.password = password;
        this.rates = 0;
        this.online = false;
    }

    public Utenti() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getRates() {
        return rates;
    }

    public void setRates(int rates) {
        this.rates = rates;
    }

    public void addRates() {
        this.rates++;
    }

    public boolean getOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

}
