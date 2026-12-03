package kz.iitu.springlab.admin;

import kz.iitu.springlab.security.AppUserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Lab 10, task 3.1: the administrator area. One page listing the users. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    String users(Model model) {
        model.addAttribute("users", users.findAllByOrderByIdAsc());
        return "admin/users";
    }
}
