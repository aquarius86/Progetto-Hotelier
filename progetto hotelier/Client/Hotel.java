package Client;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class Hotel implements Serializable {
    private String name;
    private String description;
    private String city;
    private String phone;
    private ArrayList<String> services;
    private float rate;
    private ConcurrentHashMap<String, Float> ratings;
    private ConcurrentHashMap<String, ArrayList<Integer>> ratingsN;

    public Hotel() {
    }

    public Hotel(String name, String description, String city, String phone, float rate) {
        this.name = name;
        this.description = description;
        this.city = city;
        this.phone = phone;
        this.rate = rate;
        this.services = new ArrayList<String>();
        this.ratings = new ConcurrentHashMap<String, Float>();
        this.ratingsN = new ConcurrentHashMap<String, ArrayList<Integer>>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public ArrayList<String> getServices() {
        return services;
    }

    public void setServices(ArrayList<String> services) {
        this.services = services;
    }

    public float getRate() {
        return rate;
    }

    public void setRate(float rate) {
        this.rate = rate;

    }

    public ConcurrentHashMap<String, Float> getRating() {
        return ratings;
    }

    public int getRating(String s) {
        int x = ratings.get(s).intValue();
        return x;
    }

    public void setRating(ConcurrentHashMap<String, Float> ratings) {
        this.ratings = ratings;
    }

    public ConcurrentHashMap<String, ArrayList<Integer>> getRatingsN() {
        return this.ratingsN;
    }

    public void setRatingsN(ConcurrentHashMap<String, ArrayList<Integer>> r) {
        this.ratingsN = r;
    }
}
