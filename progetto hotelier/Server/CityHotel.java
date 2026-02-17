package Server;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class CityHotel implements Serializable {
    private String name;
    private String description;
    private String city;
    private String phone;
    private ArrayList<String> services;
    private float rate;
    private ConcurrentHashMap<String, Float> ratings;
    private ConcurrentHashMap<String, ArrayList<Integer>> ratingsN;

    public CityHotel() {
    }

    public CityHotel(String name, String description, String city, String phone, float rate, ArrayList<String> services,
            ConcurrentHashMap<String, Float> ratings, ConcurrentHashMap<String, ArrayList<Integer>> ratingsN) {
        this.name = name;
        this.description = description;
        this.city = city;
        this.phone = phone;
        this.rate = rate;
        this.services = services;
        this.ratings = ratings;
        this.ratingsN = ratingsN;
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

    public void setsetCity(String city) {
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

    public void setRating(ConcurrentHashMap<String, Float> rating) {
        this.ratings = rating;
    }

    public ConcurrentHashMap<String, ArrayList<Integer>> getRatingsN() {
        return ratingsN;
    }

    public void setRatingsN(ConcurrentHashMap<String, ArrayList<Integer>> ratingsN) {
        this.ratingsN = ratingsN;
    }

}
