package deus.painscale.health;

public final class PlayerHealthBackends {
	private static final String CATALYST_BACKEND_CLASS = "deus.painscale.health.CatalystHealthBackend";

	private PlayerHealthBackends() {
	}

	public static PlayerHealthBackend select(boolean catalystPresent) {
		if (!catalystPresent) {
			return new VanillaHealthBackend();
		}
		try {
			Class<?> backendClass = Class.forName(CATALYST_BACKEND_CLASS);
			return (PlayerHealthBackend) backendClass.getDeclaredConstructor().newInstance();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Catalyst is present but its health adapter could not be loaded", e);
		}
	}
}
