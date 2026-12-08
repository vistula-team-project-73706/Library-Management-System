package com.library.controller;

import com.library.dto.BookForm;
import com.library.entity.Book;
import com.library.exception.InvalidOperationException;
import com.library.service.BookService;
import com.library.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Handles all browser requests for books and returns Thymeleaf pages.
 * The controller does not contain business rules; it calls BookService.
 */
@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    // GET /books, GET /books?keyword=java&searchBy=author, GET /books?categoryId=2
    @GetMapping
    public String listBooks(@RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "title") String searchBy,
                            @RequestParam(required = false) Long categoryId,
                            Model model) {
        List<Book> books;
        if (categoryId != null) {
            books = bookService.findByCategory(categoryId);
            model.addAttribute("selectedCategory", categoryService.findById(categoryId));
        } else {
            books = bookService.search(keyword, searchBy);
        }
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("searchBy", searchBy);
        return "books/list";
    }

    // GET /books/5
    @GetMapping("/{id}")
    public String showBook(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.findById(id));
        return "books/details";
    }

    // GET /books/new -> empty form
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        return showForm(model, null);
    }

    // POST /books -> save new book
    @PostMapping
    public String addBook(@Valid @ModelAttribute("bookForm") BookForm bookForm,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showForm(model, null);
        }
        try {
            Book saved = bookService.create(bookForm);
            redirectAttributes.addFlashAttribute("successMessage", "Book '" + saved.getTitle() + "' was added.");
            return "redirect:/books/" + saved.getId();
        } catch (InvalidOperationException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showForm(model, null);
        }
    }

    // GET /books/5/edit -> form filled with the current values
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("bookForm", bookService.toForm(book));
        return showForm(model, id);
    }

    // POST /books/5 -> save changes
    @PostMapping("/{id}")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("bookForm") BookForm bookForm,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showForm(model, id);
        }
        try {
            Book saved = bookService.update(id, bookForm);
            redirectAttributes.addFlashAttribute("successMessage", "Book '" + saved.getTitle() + "' was updated.");
            return "redirect:/books/" + id;
        } catch (InvalidOperationException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showForm(model, id);
        }
    }

    // POST /books/5/delete
    @PostMapping("/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Book book = bookService.findById(id);
        bookService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Book '" + book.getTitle() + "' was deleted.");
        return "redirect:/books";
    }

    // POST /books/5/availability -> available <-> borrowed
    @PostMapping("/{id}/availability")
    public String changeAvailability(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Book book = bookService.changeAvailability(id);
        String status = book.isAvailable() ? "available" : "borrowed";
        redirectAttributes.addFlashAttribute("successMessage", "Book '" + book.getTitle() + "' is now " + status + ".");
        return "redirect:/books/" + id;
    }

    // Shared code for the add and edit pages
    private String showForm(Model model, Long bookId) {
        model.addAttribute("bookId", bookId);
        model.addAttribute("categories", categoryService.findAll());
        return "books/form";
    }
}
