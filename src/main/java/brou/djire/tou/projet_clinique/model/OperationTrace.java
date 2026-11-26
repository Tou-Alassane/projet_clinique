package brou.djire.tou.projet_clinique.model;

import java.time.LocalDateTime;

public class OperationTrace {
    private int id;
    private String acteur;
    private String action;
    private String details;
    private LocalDateTime dateOperation;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getActeur() { return acteur; }
    public void setActeur(String acteur) { this.acteur = acteur; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getDateOperation() { return dateOperation; }
    public void setDateOperation(LocalDateTime dateOperation) { this.dateOperation = dateOperation; }
}
