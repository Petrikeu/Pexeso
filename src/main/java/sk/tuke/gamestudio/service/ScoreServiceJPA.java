package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Score;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Transactional //tranzakcia je mnozina prikazov pre databazu, ked zbehne bez erroru, nahodi to tam, ak nie, tak vrati spät
public class ScoreServiceJPA implements ScoreService {

    @PersistenceContext //toto je objekt ktory ja nemam, ale ty ano, tak ho vytvor
    private EntityManager entityManager; //poskytuje update, select, add, delete..

    @Override
    public void addScore(Score score) throws ScoreException {
        entityManager.persist(score);
    }

    @Override
    public List<Score> getTopScores(String game) throws ScoreException {
        return entityManager.createQuery("SELECT s FROM Score s WHERE s.game=:game ORDER BY s.value DESC")
                .setParameter("game", game)
                .setMaxResults(5)
                .getResultList();
    }

    @Override
    public void reset() {
        entityManager.createNativeQuery("DELETE FROM score").executeUpdate();
    }
}