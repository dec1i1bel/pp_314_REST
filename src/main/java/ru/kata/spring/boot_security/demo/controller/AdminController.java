package ru.kata.spring.boot_security.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import javax.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String REDIRECT_ADMIN = "redirect:/admin";

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping()
    public ModelAndView listUsers() {
        ModelAndView modelAndView = new ModelAndView("/admin");
        modelAndView.addObject("roles", roleService.findAll());
        modelAndView.addObject("user", new User());
        modelAndView.addObject("users", userService.findAllWithRoles());
        return modelAndView;
    }

    @PostMapping()
    public ModelAndView createUser(
            @ModelAttribute("user") @Valid User user,
            BindingResult result,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        if (result.hasErrors()) {
            ModelAndView mav = new ModelAndView(REDIRECT_ADMIN);
            mav.addObject("roles", roleService.findAll());
            return mav;
        }
        userService.add(user, roleIds);
        return new ModelAndView(REDIRECT_ADMIN);
    }

    @PostMapping("/{id}/edit")
    public ModelAndView updateUser(
            @ModelAttribute("user") @Valid User user,
            BindingResult result,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        ModelAndView mav = new ModelAndView(REDIRECT_ADMIN);
        if (result.hasErrors()) {
            return mav;
        }
        userService.update(user, roleIds);
        return mav;
    }

    @PostMapping("/{id}/delete")
    public ModelAndView deleteUser(@PathVariable("id") Long id) {
        userService.delete(id);
        return new ModelAndView(REDIRECT_ADMIN);
    }
}
