package com.venuevista.account;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminAccountBootstrapTests {

	private final AppUserRepository users = mock(AppUserRepository.class);
	private final PasswordEncoder passwords = mock(PasswordEncoder.class);
	private final ApplicationArguments arguments = mock(ApplicationArguments.class);

	@Test
	void promotesOnlyTheConfiguredExistingAccount() {
		AppUser account = new AppUser("admin@example.com", "hash", "Admin", Role.CUSTOMER);
		given(users.findByEmail("admin@example.com")).willReturn(Optional.of(account));
		given(passwords.matches("correct-password", "hash")).willReturn(true);

		new AdminAccountBootstrap(users, passwords, " admin@example.com ", "correct-password")
				.run(arguments);

		assertThat(account.getRole()).isEqualTo(Role.ADMIN);
		verify(users).save(account);
	}

	@Test
	void failsExplicitlyWhenTheConfiguredEmailHasNoAccount() {
		given(users.findByEmail("missing@example.com")).willReturn(Optional.empty());

		assertThatThrownBy(() -> new AdminAccountBootstrap(
				users, passwords, "missing@example.com", "correct-password").run(arguments))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("register that email");
	}

	@Test
	void refusesToPromoteAnAccountUnlessTheConfiguredPasswordMatches() {
		AppUser account = new AppUser("admin@example.com", "hash", "Admin", Role.CUSTOMER);
		given(users.findByEmail("admin@example.com")).willReturn(Optional.of(account));
		given(passwords.matches("wrong-password", "hash")).willReturn(false);

		assertThatThrownBy(() -> new AdminAccountBootstrap(
				users, passwords, "admin@example.com", "wrong-password").run(arguments))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("does not match");
		assertThat(account.getRole()).isEqualTo(Role.CUSTOMER);
	}
}
