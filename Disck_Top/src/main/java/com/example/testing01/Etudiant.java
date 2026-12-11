package com.example.testing01;
import  java.time.LocalDate;
public class Etudiant {

    private int       idEtd;
    private String    nom;
    private String    prenom;
    private String    adresse;
    private String    motDePasse;
    private String    telephone;
    private String    email;
    private String    filier;
    private LocalDate dateNaissance;
    private String    sexe;      // "M" ou "F"
    private String    statut;    // "actif" ou "inactif"

    public Etudiant() {}
    public Etudiant(String nom, String prenom, String email,
                    String telephone, String motDePasse) {
        this.nom        = nom;
        this.prenom     = prenom;
        this.email      = email;
        this.telephone  = telephone;
        this.motDePasse = motDePasse;
        this.statut     = "inactif";
    }
    public int       getIdEtd()         { return idEtd; }
    public void      setIdEtd(int id)   { this.idEtd = id; }

    public String    getNom()           { return nom; }
    public void      setNom(String n)   { this.nom = n; }

    public String    getPrenom()        { return prenom; }
    public void      setPrenom(String p){ this.prenom = p; }

    public String    getAdresse()       { return adresse; }
    public void      setAdresse(String a){ this.adresse = a; }

    public String    getMotDePasse()    { return motDePasse; }
    public void      setMotDePasse(String mp){ this.motDePasse = mp; }

    public String    getTelephone()     { return telephone; }
    public void      setTelephone(String t){ this.telephone = t; }

    public String    getEmail()         { return email; }
    public void      setEmail(String e) { this.email = e; }

    public String    getFilier()        { return filier; }
    public void      setFilier(String f){ this.filier = f; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void      setDateNaissance(LocalDate d){ this.dateNaissance = d; }

    public String    getSexe()          { return sexe; }
    public void      setSexe(String s)  { this.sexe = s; }

    public String    getStatut()        { return statut; }
    public void      setStatut(String s){ this.statut = s; }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + email + ")";
    }
}
