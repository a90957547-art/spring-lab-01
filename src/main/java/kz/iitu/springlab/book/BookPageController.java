package kz.iitu.springlab.book;

import jakarta.validation.Valid;
import kz.iitu.springlab.author.AuthorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** The HTML side of the catalogue (Thymeleaf). Forms post here; the JSON API is BookRestController. */
@Controller
@RequestMapping("/books")
public class BookPageController {

    private final BookService books;
    private final AuthorService authors;

    public BookPageController(BookService books, AuthorService authors) {
        this.books = books;
        this.authors = authors;
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("books", books.all());
        return "books/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable long id, Model model) {
        model.addAttribute("book", books.byId(id));
        return "books/detail";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("form", new BookForm());
        model.addAttribute("genres", Genre.values());
        model.addAttribute("authors", authors.all());
        return "books/form";
    }

    @PostMapping
    String create(@Valid @ModelAttribute("form") BookForm form, BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("genres", Genre.values());
            model.addAttribute("authors", authors.all());
            return "books/form";
        }
        BookResponse created = books.create(form.toRequest());
        return "redirect:/books/" + created.id();
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable long id) {
        books.delete(id);
        return "redirect:/books";
    }
}
