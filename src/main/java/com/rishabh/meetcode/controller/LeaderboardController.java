package com.rishabh.meetcode.controller;

import com.rishabh.meetcode.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class LeaderboardController {
    private final UserRepository users;

    @GetMapping("/leaderboard")
    public String leaderboard(Principal principal, Model model) {
        var standings = users.leaderboard();
        model.addAttribute("standings", standings);
        standings.stream()
                .filter(row -> row.getUsername().equals(principal.getName()))
                .findFirst()
                .ifPresent(row -> model.addAttribute("mine", row));
        return "leaderboard";
    }
}
