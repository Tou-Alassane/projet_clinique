package brou.djire.tou.projet_clinique.model;

public class Service {
    private int id;
    private String libelle;
    private String description;

    public Service() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return libelle; }
}
