package ma.inpt.registry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Adresse d'un utilisateur, stockee dans les colonnes de la table users. */
@Embeddable
public class Location {

    @Column(length = 100)
    private String street;

    @Column(length = 30)
    private String city;

    @Column(length = 30)
    private String state;

    @Column(length = 30)
    private String country;

    @Column(length = 6)
    private String timezone;

    public Location() {
    }

    public Location(String street, String city, String state, String country, String timezone) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.country = country;
        this.timezone = timezone;
    }

    public boolean isEmpty() {
        return street == null && city == null && state == null && country == null && timezone == null;
    }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}
