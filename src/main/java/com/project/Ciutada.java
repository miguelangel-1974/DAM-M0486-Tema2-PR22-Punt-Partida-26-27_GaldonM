package com.project;

import java.io.Serializable;

import jakarta.persistence.*;

// Entitat Ciutada: és el costat "Many" de la relació 1:N (com Item als exemples)
@Entity
@Table(name = "Ciutada")
public class Ciutada implements Serializable {

    // Clau primària autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ciutadaId", unique = true, nullable = false)
    private long ciutadaId;

    @Column(name = "nom")
    private String nom;

    @Column(name = "cognom")
    private String cognom;

    @Column(name = "edat")
    private int edat;

    // Costat propietari de la relació: la taula Ciutada té la clau forana ciutatId
    // LAZY: la ciutat no es carrega fins que es demana
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciutatId")
    private Ciutat ciutat;

    // Constructor buit obligatori per Hibernate (el fa servir amb reflexió)
    public Ciutada() {}

    public Ciutada(String nom, String cognom, int edat) {
        this.nom = nom;
        this.cognom = cognom;
        this.edat = edat;
    }

    // Getters i setters
    public long getCiutadaId() {
        return ciutadaId;
    }

    public void setCiutadaId(long ciutadaId) {
        this.ciutadaId = ciutadaId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCognom() {
        return cognom;
    }

    public void setCognom(String cognom) {
        this.cognom = cognom;
    }

    public int getEdat() {
        return edat;
    }

    public void setEdat(int edat) {
        this.edat = edat;
    }

    public Ciutat getCiutat() {
        return ciutat;
    }

    public void setCiutat(Ciutat ciutat) {
        this.ciutat = ciutat;
    }

    // El HashSet fa servir equals/hashCode per comparar elements i no tenir duplicats.
    // Comparem pel ciutadaId, així dos objectes amb el mateix id són el mateix ciutadà.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ciutada)) return false;
        Ciutada altre = (Ciutada) o;
        return ciutadaId == altre.ciutadaId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(ciutadaId);
    }

    // Exemple: 1: Tony Happy (20 anys)
    @Override
    public String toString() {
        return ciutadaId + ": " + nom + " " + cognom + " (" + edat + " anys)";
    }
}
