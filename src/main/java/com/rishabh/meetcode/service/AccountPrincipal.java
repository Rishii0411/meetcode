package com.rishabh.meetcode.service;

import com.rishabh.meetcode.model.User;
import org.springframework.security.core.authority.AuthorityUtils;

public final class AccountPrincipal extends org.springframework.security.core.userdetails.User {
    private final Long id;
    private final long revision;

    public AccountPrincipal(User user) {
        super(user.getUsername(), user.getPassword(), !user.isDeactivated(), true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_" + user.getRole()));
        id = user.getId();
        revision = user.getAccessRevision();
    }

    public Long id() { return id; }

    public boolean matches(User user) {
        return id.equals(user.getId()) && revision == user.getAccessRevision()
                && !user.isDeactivated() && getUsername().equals(user.getUsername())
                && getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + user.getRole()));
    }
}
