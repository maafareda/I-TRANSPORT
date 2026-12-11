package com.example.testing01;

import java.sql.Time;

public class Trajet {
    private int idTraj;
    private String lieuDepart;
    private String destination;
    private double distanceKm;
    private Time dureeEstimee;
    private boolean disponi;

    // Constructeurs
    public Trajet() {}

    public Trajet(int idTraj, String lieuDepart, String destination, double distanceKm, Time dureeEstimee, boolean disponi) {
        this.idTraj = idTraj;
        this.lieuDepart = lieuDepart;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.dureeEstimee = dureeEstimee;
        this.disponi = disponi;
    }

    // Getters & Setters
    public int getIdTraj() { return idTraj; }
    public void setIdTraj(int idTraj) { this.idTraj = idTraj; }

    public String getLieuDepart() { return lieuDepart; }
    public void setLieuDepart(String lieuDepart) { this.lieuDepart = lieuDepart; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public Time getDureeEstimee() { return dureeEstimee; }
    public void setDureeEstimee(Time dureeEstimee) { this.dureeEstimee = dureeEstimee; }

    public boolean isDisponi() { return disponi; }
    public void setDisponi(boolean disponi) { this.disponi = disponi; }
}