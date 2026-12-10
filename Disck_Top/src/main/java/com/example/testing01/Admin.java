package com.example.testing01;

public class Admin {
    private int    idAdm;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String service;

    public Admin() {}

    public Admin(String nom, String prenom, String email,
                 String motDePasse, String service) {
        this.nom        = nom;
        this.prenom     = prenom;
        this.email      = email;
        this.motDePasse = motDePasse;
        this.service    = service;
    }

    public int    getIdAdm()           { return idAdm; }
    public void   setIdAdm(int id)     { this.idAdm = id; }

    public String getNom()             { return nom; }
    public void   setNom(String n)     { this.nom = n; }

    public String getPrenom()          { return prenom; }
    public void   setPrenom(String p)  { this.prenom = p; }

    public String getEmail()           { return email; }
    public void   setEmail(String e)   { this.email = e; }

    public String getMotDePasse()      { return motDePasse; }
    public void   setMotDePasse(String mp){ this.motDePasse = mp; }

    public String getService()         { return service; }
    public void   setService(String s) { this.service = s; }

    @Override

    public String toString() {
        return prenom + " " + nom + " (" + service + ")";
    }
}