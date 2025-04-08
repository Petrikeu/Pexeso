package sk.tuke.gamestudio.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import sk.tuke.gamestudio.entity.Rating;

public class RatingServiceRestClient implements RatingService {

    private final String url = "http://localhost:8080/api/rating";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void setRating(Rating rating) throws RatingException {
        restTemplate.postForEntity(url, rating, Rating.class);
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        Integer rating = restTemplate.getForObject(url + "/avg/" + game, Integer.class);
        return rating != null ? rating : 0;
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        Integer rating = restTemplate.getForObject(url + "/" + game + "/" + player, Integer.class);
        return rating != null ? rating : 0;
    }

    @Override
    public void reset() throws RatingException {
        throw new UnsupportedOperationException("Rest is not supported on web interface");
    }
}
