package sk.tuke.gamestudio.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.entity.User;
import sk.tuke.gamestudio.service.ScoreService;
import sk.tuke.gamestudio.service.UserService;

@Controller
@Scope(WebApplicationContext.SCOPE_SESSION)
public class UserController {

    private User loggedUser;

    @Autowired
    private UserService userService;
    @Autowired
    private ScoreService scoreService;

    @RequestMapping("/")
    public String index(){
        return "index";
        // index som presunul do templates, tym padom toto musim dat aby pri pociatocnom nacitani to vedelo
    }

    @GetMapping("/login")
    public String showLoginForm(){
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String player, @RequestParam String password){
        if(userService.login(player, password)){
            User newUserFromDB = userService.getUser(player, password);
            if(newUserFromDB != null) {
                loggedUser = newUserFromDB;
                return "redirect:/pexeso/new/chooseDiff";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(){
        return "/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String player, @RequestParam String password){
        User newUser = new User(player, password, "pexeso");
        userService.setUser(newUser);
        loggedUser = newUser;
        return "redirect:/pexeso/new/chooseDiff";
    }

    @GetMapping("logout")
    public String logout(){
        loggedUser = null;
        return "redirect:/";
    }

    @ModelAttribute("loggedUser")
    public User getLoggedUser(){
        return loggedUser;
    }
    /*@RequestMapping("/login")
    public String login(String login, String password){
        if("heslo".equals(password))
            loggedUser = new User(login, password, "pexeso");

        return "redirect:/pexeso";
    }

    @RequestMapping("/logout")
    public String logout(){
        loggedUser = null;

        return "redirect:/";
    }

    public User getLoggedUser(){
        return loggedUser;
    }*/

    public boolean isLogged(){
        return loggedUser != null;
    }
}
