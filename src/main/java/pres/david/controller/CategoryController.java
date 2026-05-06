package pres.david.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pres.david.model.Category;
import pres.david.repository.CategoryRepository;

import java.util.List;

// 1. Говорим Спрингу, что это веб-контроллер, который возвращает JSON
@RestController
// 2. Задаем базовый адрес для всех методов внутри этого класса
@RequestMapping("/api/categories")
// 3. Та самая магия, которая разрешит React-у общаться с сервером
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class CategoryController {

    // Подключаем репозиторий (или Сервис, если бы логика была сложной)
    private final CategoryRepository categoryRepository;

    // ==========================================
    // GET-запрос: Получить все категории
    // Адрес: GET http://localhost:8080/api/categories
    // ==========================================
    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // ==========================================
    // POST-запрос: Создать новую категорию
    // Адрес: POST http://localhost:8080/api/categories
    // ==========================================
    @PostMapping
    public Category createCategory(@RequestBody Category category) {
        // @RequestBody берет JSON, который пришлет React, и превращает его в Java-объект Category
        return categoryRepository.save(category);
    }
}