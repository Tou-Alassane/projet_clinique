package brou.djire.tou.projet_clinique.model;

import java.math.BigDecimal;

public class Prestation {
    private int id;
    private String libelle;
    private BigDecimal prix;
    private String categorie;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
}
