package sk.tuke.gamestudio.service;


import sk.tuke.gamestudio.entity.User;

public interface UserService {
    void setUser(User user);
    boolean login(String player, String password);
    User getUser(String player, String password);
}
