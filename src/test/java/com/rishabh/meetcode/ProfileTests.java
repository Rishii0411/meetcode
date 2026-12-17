package com.rishabh.meetcode;

import com.rishabh.meetcode.model.Submission;
import com.rishabh.meetcode.model.User;
import com.rishabh.meetcode.repo.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:profiles;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class ProfileTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired SubmissionRepository submissions;
    @Autowired PasswordEncoder passwords;

    User create(String name, String role) {
        var user = new User();
        user.setUsername(name);
        user.setEmail(name + "@example.test");
        user.setRole(role);
        user.setPassword(passwords.encode("test-password"));
        user = users.save(user);
        var submission = new Submission();
        submission.setUser(user);
        submission.setVerdict("Accepted");
        submission.setSubmittedAt(java.time.LocalDateTime.now());
        submissions.save(submission);
        return user;
    }

    MockHttpSession login(User user) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", user.getUsername()).param("password", "test-password"))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }

    @Test
    void guestCannotSubmitEvenWithValidCsrf() throws Exception {
        mvc.perform(get("/problems/submission-session")).andExpect(status().isUnauthorized());
        var session = login(create("submitter", "USER"));
        mvc.perform(get("/problems/submission-session").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        long before = submissions.count();
        mvc.perform(post("/problems/2/submit").with(csrf())
                        .contentType("application/json").content("{\"code\":\"class Solution {}\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> assertNull(result.getHandler()));
        assertEquals(before, submissions.count());
    }

    @Test
    void onlyOwnerCanDeleteAndOldSessionsCannotInheritReusedNames() throws Exception {
        var owner = create("owner", "USER");
        var other = create("other", "USER");
        var session = login(owner);
        var old = login(owner);
        mvc.perform(post("/dashboard/delete").session(session).param("password","test-password"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/dashboard/delete").session(session).with(csrf()).param("password","invalid"))
                .andExpect(flash().attributeExists("deleteError"));
        assertTrue(users.existsById(owner.getId()));
        mvc.perform(post("/dashboard/delete").session(session).with(csrf())
                        .param("id", other.getId().toString()).param("password","test-password"))
                .andExpect(redirectedUrl("/login?deleted"));
        assertTrue(session.isInvalid());
        assertFalse(users.existsById(owner.getId()));
        assertEquals(0, submissions.countByUser_Id(owner.getId()));
        assertEquals(1, submissions.countByUser_Id(other.getId()));
        create("owner", "USER");
        mvc.perform(get("/dashboard").session(old)).andExpect(redirectedUrl("/login?expired"));
    }

    @Test
    void adminCanSuspendOnlyMembers() throws Exception {
        var admin = create("admin", "ADMIN");
        var second = create("second", "ADMIN");
        var member = create("member", "USER");
        var manager = login(admin);
        var active = login(member);
        var stale = login(member);
        String target = "/admin/users/" + member.getId();
        mvc.perform(get("/admin/dashboard").session(manager)).andExpect(status().isOk());
        assertTrue(users.findByRoleOrderByUsernameAsc("USER").stream()
                .noneMatch(row -> row.getUsername().equals("second")));
        mvc.perform(post(target + "/deactivate").session(active).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(target + "/deactivate").session(manager)).andExpect(status().isForbidden());
        mvc.perform(post("/dashboard/delete").session(manager).with(csrf()).param("password","test-password"))
                .andExpect(status().isForbidden());
        for (var protectedUser : java.util.List.of(admin, second)) {
            mvc.perform(post("/admin/users/" + protectedUser.getId() + "/deactivate")
                    .session(manager).with(csrf())).andExpect(status().isNotFound());
        }
        mvc.perform(post(target + "/deactivate").session(manager).with(csrf()))
                .andExpect(redirectedUrl("/admin/dashboard#members"));
        assertTrue(users.findById(member.getId()).orElseThrow().isDeactivated());
        assertEquals(1, submissions.countByUser_Id(member.getId()));
        assertTrue(users.leaderboard().stream().noneMatch(r -> r.getUsername().equals("member")));
        mvc.perform(get("/dashboard").session(active)).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(post("/login").with(csrf()).param("username","member").param("password","test-password"))
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post(target + "/reactivate").session(manager).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dashboard").session(stale)).andExpect(redirectedUrl("/login?expired"));
        assertTrue(users.leaderboard().stream().anyMatch(r -> r.getUsername().equals("member")));
        login(member);
    }
}
