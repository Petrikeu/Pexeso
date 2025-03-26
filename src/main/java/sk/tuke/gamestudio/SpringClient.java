package sk.tuke.gamestudio;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import sk.tuke.gamestudio.pexeso.core.Bot;
import sk.tuke.gamestudio.pexeso.consoleui.ConsoleUI;
import sk.tuke.gamestudio.pexeso.core.Field;
import sk.tuke.gamestudio.service.ScoreService;
import sk.tuke.gamestudio.service.ScoreServiceJPA;

@SpringBootApplication
public class SpringClient {
    public static void main(String[] args) {
        SpringApplication.run(SpringClient.class);
    }

    @Bean
    public CommandLineRunner runner(ConsoleUI consoleUI) {
        return args -> consoleUI.showGameMenu();
    }

    @Bean
    public Field field() {
        return new Field(4, 4);
    }

    @Bean
    public Bot bot() {
        return new Bot();
    }

    @Bean
    public ConsoleUI consoleUI(Field field) {
        return new ConsoleUI(field);
    }

    @Bean
    public ScoreService scoreService() {
        return new ScoreServiceJPA();
    }
}
