package Server;

public class Medaglia {
    private String medaglia;

    public Medaglia(int n) {
        this.medaglia = myBadges(n);
    }

    public String myBadges(int n) {
        if (n <= 0)
            return ("Non hai mai fatto una recensione");
        else if (n < 10)
            return ("Sei un 'Recensore'");
        else if (n < 25)
            return ("Sei un 'Recensore Esperto'");
        else if (n < 40)
            return ("Sei un 'Contributore'");
        else if (n < 60)
            return ("Sei un 'Contributore Esperto'");
        else
            return ("Sei un 'Contributore Super'");
    }

    public String getMedaglia() {
        return medaglia;
    }
}
