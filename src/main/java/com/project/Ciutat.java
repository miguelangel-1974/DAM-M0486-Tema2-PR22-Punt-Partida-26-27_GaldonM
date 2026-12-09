package com.project;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

// Entitat Ciutat: és el costat "One" de la relació 1:N (com Cart als exemples)
@Entity
@Table(name = "Ciutat")
public class Ciutat implements Serializable {

    // Clau primària autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ciutatId", unique = true, nullable = false)
    private long ciutatId;

    @Column(name = "nom")
    private String nom;

    @Column(name = "pais")
    private String pais;

    @Column(name = "poblacio")
    private int poblacio;

    // Costat invers de la relació: mappedBy indica que qui mana és el camp "ciutat" de Ciutada
    // cascade = ALL: el que es fa a la ciutat es propaga als seus ciutadans
    // orphanRemoval = true: si es treu un ciutadà de la col·lecció, s'esborra de la BD
    @OneToMany(mappedBy = "ciutat", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Ciutada> ciutadans = new HashSet<>();

    // Constructor buit obligatori per Hibernate (el fa servir amb reflexió)
    public Ciutat() {}

    public Ciutat(String nom, String pais, int poblacio) {
        this.nom = nom;
        this.pais = pais;
        this.poblacio = poblacio;
    }

    // Mètodes d'ajuda: actualitzen ELS DOS costats de la relació
    public void addCiutada(Ciutada ciutada) {
        this.ciutadans.add(ciutada);   // costat invers
        ciutada.setCiutat(this);       // costat propietari (la FK ciutatId)
    }

    public void removeCiutada(Ciutada ciutada) {
        this.ciutadans.remove(ciutada);
        ciutada.setCiutat(null);
    }

    // Getters i setters
    public long getCiutatId() {
        return ciutatId;
    }

    public void setCiutatId(long ciutatId) {
        this.ciutatId = ciutatId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public int getPoblacio() {
        return poblacio;
    }

    public void setPoblacio(int poblacio) {
        this.poblacio = poblacio;
    }

    public Set<Ciutada> getCiutadans() {
        return ciutadans;
    }

    public void setCiutadans(Set<Ciutada> ciutadans) {
        this.ciutadans = ciutadans;
    }

    // Exemple: 1: Vancouver (Canada), Població: 98661, Ciutadans: [Tony Happy | Monica Mouse]
    @Override
    public String toString() {
        String llista = "";
        for (Ciutada c : ciutadans) {
            if (!llista.isEmpty()) {
                llista += " | ";
            }
            llista += c.getNom() + " " + c.getCognom();
        }
        return ciutatId + ": " + nom + " (" + pais + "), Població: " + poblacio + ", Ciutadans: [" + llista + "]";
    }
}
