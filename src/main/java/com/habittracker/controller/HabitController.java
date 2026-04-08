package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.model.User;
import com.habittracker.service.HabitService;
import com.habittracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HabitController {

    private final HabitService habitService;
    private final UserService userService;

    public HabitController(HabitService habitService, UserService userService) {
        this.habitService = habitService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<Habit> habits = habitService.getHabitsByUser(user);
        long done = habits.stream().filter(Habit::isDone).count();
        model.addAttribute("habits", habits);
        model.addAttribute("totalHabits", habits.size());
        model.addAttribute("doneHabits", done);
        model.addAttribute("pendingHabits", habits.size() - done);
        model.addAttribute("username", user.getUsername());
        return "index";
    }

    @PostMapping("/add")
    public String addHabit(@RequestParam String name,
                           @RequestParam(required = false) String time,
                           @RequestParam(required = false) String category,
                           @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        habitService.addHabit(name, time, category, user);
        return "redirect:/";
    }

    @PostMapping("/toggle/{id}")
    public String toggleHabit(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        habitService.toggleHabit(id, user);
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteHabit(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        habitService.deleteHabit(id, user);
        return "redirect:/";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password) {
        userService.register(username, password);
        return "redirect:/login?registered";
    }
}