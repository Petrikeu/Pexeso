package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Rating;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.transaction.Transactional;

@Transactional
public class RatingServiceJPA implements RatingService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void setRating(Rating rating) throws RatingException {
        try{
            TypedQuery<Rating> query = entityManager.createQuery("SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player", Rating.class);
            query.setParameter("game", rating.getGame());
            query.setParameter("player", rating.getPlayer());
            Rating existingRating = query.getSingleResult();
            existingRating.setRating(rating.getRating());
            existingRating.setRatedOn(rating.getRatedOn());
        } catch(NoResultException nre) {
            entityManager.persist(rating);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        Double avg = entityManager.createQuery("SELECT AVG(r.rating) FROM Rating r WHERE r.game = :game", Double.class)
                .setParameter("game", game)
                .getSingleResult();
        return avg != null ? avg.intValue() : 0;
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        try {
            Integer ratingValue = entityManager.createQuery("SELECT r.rating FROM Rating r WHERE r.game=:game AND r.player=:player", Integer.class)
                    .setParameter("game", game)
                    .setParameter("player", player)
                    .getSingleResult();
            return ratingValue != null ? ratingValue : 0;
        } catch (NoResultException nre) {
            throw new RatingException("Rating of player " + player + " in game " + game + " was not found", nre);
        }
    }

    @Override
    public void reset() {
        entityManager.createNativeQuery("DELETE FROM rating").executeUpdate();
    }
}