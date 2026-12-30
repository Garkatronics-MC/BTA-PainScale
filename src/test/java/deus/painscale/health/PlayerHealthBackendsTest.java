package deus.painscale.health;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PlayerHealthBackendsTest {

	@Test
	void selectVanillaBackendWhenCatalystIsAbsent() {
		PlayerHealthBackend backend = PlayerHealthBackends.select(false);

		assertInstanceOf(VanillaHealthBackend.class, backend);
	}
}
