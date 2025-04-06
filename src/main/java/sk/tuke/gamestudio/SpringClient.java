package sk.tuke.gamestudio;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sk.tuke.gamestudio.pexeso.consoleui.ConsoleUI;
import sk.tuke.gamestudio.pexeso.core.Field;
import sk.tuke.gamestudio.service.*;

@SpringBootApplication //zapnem spring, poviem mu, kde ma hladat komponenty, kde ma ich zacat hladat
@Configuration //na oznacenie ze tu budu komponenty springu
public class SpringClient {

    public static void main(String[] args) {
        SpringApplication.run(SpringClient.class);
    }

    @Bean //definujem komponent pre spring
    public CommandLineRunner runner(ConsoleUI ui) {
        return args -> ui.showGameMenu();
    }

    @Bean
    public ConsoleUI consoleUI(Field field) {
        return new ConsoleUI();
    }

    @Bean
    public Field field() {
        return new Field(4, 4);
    }

    @Bean
    public ScoreService scoreService() {
        return new ScoreServiceJPA();
    }

    @Bean
    public CommentService commentService(){
        return new CommentServiceJPA();
    }

    @Bean
    public RatingService ratingService(){
        return new RatingServiceJPA();
    }
}