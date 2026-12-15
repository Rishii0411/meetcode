package com.rishabh.meetcode.service;

import com.rishabh.meetcode.repo.SubmissionRepository;
import com.rishabh.meetcode.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepository users;
    private final SubmissionRepository submissions;
    private final PasswordEncoder encoder;

    @Transactional
    public boolean deleteSelf(AccountPrincipal account, String password) {
        var member = users.lockMember(account.id()).filter(account::matches);
        if (member.isEmpty() || !encoder.matches(password, member.get().getPassword())) return false;
        submissions.deleteForAccount(account.id());
        users.delete(member.get());
        return true;
    }

    @Transactional
    public boolean setDeactivated(Long id, boolean disabled) {
        var member = users.lockMember(id);
        if (member.isEmpty()) return false;
        var user = member.get();
        if (user.isDeactivated() != disabled) {
            user.setDeactivated(disabled);
            user.setAccessRevision(user.getAccessRevision() + 1);
        }
        return true;
    }
}
