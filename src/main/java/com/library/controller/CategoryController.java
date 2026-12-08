package com.library.controller;

import com.library.dto.CategoryForm;
import com.library.entity.Category;
import com.library.exception.InvalidOperationException;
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

/**
 * Handles browser requests for categories.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("bookCounts", categoryService.getBookCounts());
        return "categories/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("categoryForm", new CategoryForm());
        return showForm(model, null);
    }

    @PostMapping
    public String addCategory(@Valid @ModelAttribute("categoryForm") CategoryForm categoryForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showForm(model, null);
        }
        try {
            Category saved = categoryService.create(categoryForm);
            redirectAttributes.addFlashAttribute("successMessage", "Category '" + saved.getName() + "' was added.");
            return "redirect:/categories";
        } catch (InvalidOperationException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showForm(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Category category = categoryService.findById(id);
        CategoryForm form = new CategoryForm();
        form.setName(category.getName());
        form.setDescription(category.getDescription());
        model.addAttribute("categoryForm", form);
        return showForm(model, id);
    }

    @PostMapping("/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("categoryForm") CategoryForm categoryForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showForm(model, id);
        }
        try {
            Category saved = categoryService.update(id, categoryForm);
            redirectAttributes.addFlashAttribute("successMessage", "Category '" + saved.getName() + "' was updated.");
            return "redirect:/categories";
        } catch (InvalidOperationException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showForm(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            String name = categoryService.findById(id).getName();
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category '" + name + "' was deleted.");
        } catch (InvalidOperationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/categories";
    }

    // Moves all books of this category to another category, then deletes this category (one transaction)
    @PostMapping("/{id}/move-and-delete")
    public String moveBooksAndDelete(@PathVariable Long id,
                                     @RequestParam Long targetCategoryId,
                                     RedirectAttributes redirectAttributes) {
        try {
            String name = categoryService.findById(id).getName();
            String targetName = categoryService.findById(targetCategoryId).getName();
            int moved = categoryService.moveBooksAndDelete(id, targetCategoryId);
            redirectAttributes.addFlashAttribute("successMessage",
                    moved + " book(s) moved to '" + targetName + "' and category '" + name + "' was deleted.");
            return "redirect:/categories";
        } catch (InvalidOperationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/categories/" + id + "/edit";
        }
    }

    private String showForm(Model model, Long categoryId) {
        model.addAttribute("categoryId", categoryId);
        if (categoryId != null) {
            model.addAttribute("bookCount", categoryService.countBooksInCategory(categoryId));
            model.addAttribute("otherCategories", categoryService.findAll().stream()
                    .filter(c -> !c.getId().equals(categoryId))
                    .toList());
        }
        return "categories/form";
    }
}
