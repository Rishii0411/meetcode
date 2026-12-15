package com.rishabh.meetcode.controller;

import com.rishabh.meetcode.service.AccountPrincipal;
import com.rishabh.meetcode.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profiles;

    @PostMapping("/dashboard/delete")
    public String delete(@RequestParam String password, Authentication auth,
                         HttpServletRequest request, HttpServletResponse response,
                         RedirectAttributes flash) {
        if (!profiles.deleteSelf((AccountPrincipal) auth.getPrincipal(), password)) {
            flash.addFlashAttribute("deleteError", "Check your current password and try again.");
            return "redirect:/dashboard#profile";
        }
        new SecurityContextLogoutHandler().logout(request, response, auth);
        return "redirect:/login?deleted";
    }

    @PostMapping("/admin/users/{id}/{action:deactivate|reactivate}")
    public String changeAccess(@PathVariable Long id, @PathVariable String action,
                               RedirectAttributes flash) {
        boolean disable = action.equals("deactivate");
        if (!profiles.setDeactivated(id, disable)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        flash.addFlashAttribute("profileNotice", disable ? "Profile deactivated." : "Profile reactivated.");
        return "redirect:/admin/dashboard#members";
    }
}
