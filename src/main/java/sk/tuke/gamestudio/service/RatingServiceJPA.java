package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Rating;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.transaction.Transactional;
//co znamena trancasctional?
// kazda metoda v tejto triede je transakciou

@Transactional
public class RatingServiceJPA implements RatingService {
    //preco nikde nieje new entityManager?
    // persistentContext za mna vytvori, nemusi byt jedinecny, nechame to na spring aby to menezoval

    @PersistenceContext
    private EntityManager entityManager;

    //najprv pouzit dopit jedneho zaznamu, podla toho ci existuje zaznam alebo nie tak bud zmenim alebo vyrobim nove hodnoty (staci zavolat settery) a ak tam nebol objekt tak zavolam persist (

    @Override
    public void setRating(Rating rating) throws RatingException {
        try{
            TypedQuery<Rating> query = entityManager.createQuery("SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player", Rating.class);
            query.setParameter("game", rating.game());
            query.setParameter("player", rating.player());
            Rating existingRating = query.getSingleResult();
            existingRating.setRating(rating.rating());
            existingRating.setRatedOn(rating.ratedOn());
        } catch(NoResultException nre) {
            entityManager.persist(rating);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        Double avg = entityManager.createQuery(
                        "SELECT AVG(r.rating) FROM Rating r WHERE r.game = :game", Double.class)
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