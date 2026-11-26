package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.StatistiquesDao;
import brou.djire.tou.projet_clinique.model.Statistiques;

import java.sql.SQLException;

public class StatistiquesService {

    private final StatistiquesDao dao = new StatistiquesDao();

    public Statistiques chargerTableauDeBord() throws SQLException {
        return dao.charger();
    }
}
