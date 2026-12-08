package com.library.controller;

import com.library.service.BookService;
import com.library.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Shows the home page with simple statistics.
 */
@Controller
public class HomeController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public HomeController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("bookCount", bookService.countBooks());
        model.addAttribute("availableCount", bookService.countAvailableBooks());
        model.addAttribute("categoryCount", categoryService.countCategories());
        return "index"; // -> templates/index.html
    }
}
