package sk.tuke.gamestudio.server.webservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sk.tuke.gamestudio.entity.User;
import sk.tuke.gamestudio.service.UserService;

@RestController
@RequestMapping("/api/register")
public class UserServiceRest {

    @Autowired
    private UserService userService;

    @PostMapping
    public void setUser(@RequestBody User user){
        userService.setUser(user);
    }

    @GetMapping("/login/{player}/{password}")
    public boolean login(@PathVariable String player, @PathVariable String password){
        return userService.login(player, password);
    }

}
