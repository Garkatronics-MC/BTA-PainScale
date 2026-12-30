package deus.painscale.mechanics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmorSetCatalogTest {

	@TempDir
	Path tempDir;

	private Function<String, String> lookup(Map<String, String> items) {
		return items::get;
	}

	@Test
	void defaultsComeFromResourceAndHaveNoNullHoles() {
		ArmorSetCatalog<String> catalog = new ArmorSetCatalog<>(
			tempDir.resolve("armor_sets.json"),
			Function.identity(),
			new Random(1)
		);

		ArmorSet<String> pick = catalog.pickForLevel(0);

		assertNotNull(pick);
		assertFalse(pick.items().isEmpty());
		assertTrue(pick.items().stream().allMatch(Objects::nonNull));
		assertTrue(Files.exists(tempDir.resolve("armor_sets.json")));
	}

	@Test
	void userOverridePreservesMultipleSetsPerLevel() throws IOException {
		Path config = tempDir.resolve("armor_sets.json");
		Files.writeString(config, """
			{
			  "0": [["boots"]],
			  "10": [["a", "b"], ["c", "d"], ["e", "f"]]
			}
			""");
		Map<String, String> items = new HashMap<>();
		for (String id : new String[]{"boots", "a", "b", "c", "d", "e", "f"}) {
			items.put(id, id.toUpperCase());
		}
		ArmorSetCatalog<String> catalog = new ArmorSetCatalog<>(
			config,
			lookup(items),
			new Random(42)
		);

		Set<Set<String>> picked = new HashSet<>();
		for (int i = 0; i < 30; i++) {
			ArmorSet<String> set = catalog.pickForLevel(10);
			assertFalse(set.items().isEmpty());
			assertTrue(set.items().stream().allMatch(Objects::nonNull));
			picked.add(new HashSet<>(set.items()));
		}

		assertTrue(picked.size() > 1);
		for (Set<String> set : picked) {
			assertEquals(2, set.size());
			assertTrue(Set.of("A", "B", "C", "D", "E", "F").containsAll(set));
		}
	}

	@Test
	void seededRandomProducesDeterministicPicks() {
		Path config = tempDir.resolve("armor_sets.json");
		ArmorSetCatalog<String> first = new ArmorSetCatalog<>(config, Function.identity(), new Random(7));
		ArmorSetCatalog<String> second = new ArmorSetCatalog<>(config, Function.identity(), new Random(7));

		for (int level : new int[]{0, 15, 30, 45, 60, 100}) {
			assertEquals(first.pickForLevel(level), second.pickForLevel(level));
		}
	}

	@Test
	void userOverrideOverlaysDefaultsWithoutLosingUnspecifiedTiers() throws IOException {
		Path config = tempDir.resolve("armor_sets.json");
		Files.writeString(config, "{\"0\": [[\"custom\"]]}");
		ArmorSetCatalog<String> catalog = new ArmorSetCatalog<>(
			config,
			id -> id.equals("custom") ? "CUSTOM" : id,
			new Random(11)
		);

		assertEquals(List.of("CUSTOM"), catalog.pickForLevel(0).items());
		assertTrue(catalog.pickForLevel(30).items().stream().anyMatch(item -> item.contains("iron")));
	}

	@Test
	void unknownOverrideItemsFallBackToElementaryDefaults() throws IOException {
		Path config = tempDir.resolve("armor_sets.json");
		Files.writeString(config, "{\"0\": [[\"unknown:item\"]]}");
		ArmorSetCatalog<String> catalog = new ArmorSetCatalog<>(
			config,
			id -> id.startsWith("unknown") ? null : id,
			new Random(3)
		);

		ArmorSet<String> pick = catalog.pickForLevel(0);

		assertNotNull(pick);
		assertFalse(pick.items().isEmpty());
		assertTrue(pick.items().stream().allMatch(Objects::nonNull));
	}
}
