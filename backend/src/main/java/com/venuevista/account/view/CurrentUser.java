package com.venuevista.account.view;

import com.venuevista.account.Role;

public record CurrentUser(Long id, String email, String displayName, Role role) {
}
