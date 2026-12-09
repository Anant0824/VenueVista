package com.venuevista.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@Profile("admin-bootstrap")
public class AdminAccountBootstrap implements ApplicationRunner {

	private final AppUserRepository users;
	private final PasswordEncoder passwords;
	private final String adminEmail;
	private final String adminPassword;

	public AdminAccountBootstrap(
			AppUserRepository users,
			PasswordEncoder passwords,
			@Value("${VENUEVISTA_ADMIN_EMAIL:}") String adminEmail,
			@Value("${VENUEVISTA_ADMIN_PASSWORD:}") String adminPassword) {
		this.users = users;
		this.passwords = passwords;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminPassword)) {
			throw new IllegalStateException(
					"Set VENUEVISTA_ADMIN_EMAIL and VENUEVISTA_ADMIN_PASSWORD for the admin-bootstrap profile.");
		}

		AppUser admin = users.findByEmail(adminEmail.trim())
				.orElseThrow(() -> new IllegalStateException(
						"No account exists for VENUEVISTA_ADMIN_EMAIL; register that email before bootstrapping admin access."));
		if (!admin.isEnabled()) {
			throw new IllegalStateException("The account configured for admin access is disabled.");
		}
		if (!passwords.matches(adminPassword, admin.getPasswordHash())) {
			throw new IllegalStateException("VENUEVISTA_ADMIN_PASSWORD does not match the registered account.");
		}

		admin.promoteToAdmin();
		users.save(admin);
	}
}
