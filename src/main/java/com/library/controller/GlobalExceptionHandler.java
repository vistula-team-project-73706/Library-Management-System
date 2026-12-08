package com.library.controller;

import com.library.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Turns errors from the page controllers into a friendly error page (templates/error.html).
 */
@ControllerAdvice(assignableTypes = {HomeController.class, BookController.class, CategoryController.class})
public class GlobalExceptionHandler {

    // e.g. /books/999 when book 999 does not exist
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException e, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", e.getMessage());
        return "error";
    }

    // e.g. /books/abc - "abc" is not a number
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(MethodArgumentTypeMismatchException e, Model model) {
        model.addAttribute("status", 400);
        model.addAttribute("message", "Invalid request: '" + e.getValue() + "' is not a valid value for " + e.getName() + ".");
        return "error";
    }
}
