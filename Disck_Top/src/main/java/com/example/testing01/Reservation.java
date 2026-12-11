//classe Reservation
package com.example.testing01;
import  java.time.LocalDateTime;
public class Reservation {

    private int           idRes;
    private LocalDateTime dateHrRes;
    private int           nbPlaces;
    private String        statut;       // "en_attente" | "confirmee" | "annulee"
    private String        moyenPaiem;   // "especes" | "carte" | "virement"
    private double        montantTotal;
    private int           idEtudiant;
    private int           idTrajet;
    public Reservation() {
        this.statut     = "en_attente";
        this.moyenPaiem = "especes";
        this.nbPlaces   = 1;
    }
    public Reservation(int idEtudiant, int idTrajet,
                       int nbPlaces, String moyenPaiem, double montant) {
        this.idEtudiant  = idEtudiant;
        this.idTrajet    = idTrajet;
        this.nbPlaces    = nbPlaces;
        this.moyenPaiem  = moyenPaiem;
        this.montantTotal = montant;
        this.dateHrRes   = LocalDateTime.now();
        this.statut      = "en_attente";
    }
    public int           getIdRes()            { return idRes; }
    public void          setIdRes(int id)       { this.idRes = id; }

    public LocalDateTime getDateHrRes()         { return dateHrRes; }
    public void          setDateHrRes(LocalDateTime d){ this.dateHrRes = d; }

    public int           getNbPlaces()          { return nbPlaces; }
    public void          setNbPlaces(int n)     { this.nbPlaces = n; }

    public String        getStatut()            { return statut; }
    public void          setStatut(String s)    { this.statut = s; }

    public String        getMoyenPaiem()        { return moyenPaiem; }
    public void          setMoyenPaiem(String m){ this.moyenPaiem = m; }

    public double        getMontantTotal()      { return montantTotal; }
    public void          setMontantTotal(double m){ this.montantTotal = m; }

    public int           getIdEtudiant()        { return idEtudiant; }
    public void          setIdEtudiant(int id)  { this.idEtudiant = id; }

    public int           getIdTrajet()          { return idTrajet; }
    public void          setIdTrajet(int id)    { this.idTrajet = id; }

    @Override
    public String toString() {
        return "Réservation #" + idRes + " — " + nbPlaces + " place(s) — " + statut;
    }
}
