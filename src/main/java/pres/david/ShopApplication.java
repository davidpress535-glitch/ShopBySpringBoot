package pres.david;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Эта аннотация говорит Спрингу: "Это старт! Просканируй все папки вокруг и найди все Контроллеры и Репозитории"
@SpringBootApplication
public class ShopApplication {

    // Тот самый пропавший метод main — точка входа в программу
    public static void main(String[] args) {
        // Эта строчка запускает сервер (поднимает Tomcat)
        SpringApplication.run(ShopApplication.class, args);
    }
}