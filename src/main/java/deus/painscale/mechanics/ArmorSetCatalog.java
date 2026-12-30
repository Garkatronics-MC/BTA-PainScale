package deus.painscale.mechanics;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Function;

public class ArmorSetCatalog<T> {
	public static final String DEFAULT_RESOURCE = "/assets/painscale/armor_sets.json";
	private static final Logger LOGGER = LoggerFactory.getLogger(ArmorSetCatalog.class);
	private static final Type CONFIG_TYPE = new TypeToken<TreeMap<Integer, List<List<String>>>>() {}.getType();

	private final NavigableMap<Integer, List<ArmorSet<T>>> sets;
	private final ArmorSet<T> defaultSet;
	private final Random random;

	public ArmorSetCatalog(Path configFile, Function<String, T> itemLookup, Random random) {
		this.random = random;
		Map<Integer, List<List<String>>> defaults = readJson(openDefaultResource());
		NavigableMap<Integer, List<ArmorSet<T>>> resolvedDefaults = resolve(defaults, itemLookup);
		NavigableMap<Integer, List<ArmorSet<T>>> resolvedSets = new TreeMap<>(resolvedDefaults);
		if (Files.exists(configFile)) {
			try (Reader reader = Files.newBufferedReader(configFile)) {
				Map<Integer, List<List<String>>> overrides = new Gson().fromJson(reader, CONFIG_TYPE);
				if (overrides != null) {
					NavigableMap<Integer, List<ArmorSet<T>>> resolvedOverrides = resolve(overrides, itemLookup);
					resolvedSets.putAll(resolvedOverrides);
				}
			} catch (IOException | RuntimeException e) {
				LOGGER.warn("Failed to load armor set overrides from {}", configFile, e);
			}
		} else {
			writeDefaults(configFile, defaults);
		}

		if (resolvedSets.isEmpty()) {
			throw new IllegalStateException("Armor sets contain no resolvable items");
		}
		this.sets = resolvedSets;
		NavigableMap<Integer, List<ArmorSet<T>>> defaultSource = resolvedDefaults.isEmpty() ? resolvedSets : resolvedDefaults;
		this.defaultSet = defaultSource.firstEntry().getValue().get(0);
	}

	public ArmorSet<T> pickForLevel(int level) {
		List<ArmorSet<T>> candidates = setsForLevel(level);
		return candidates.get(random.nextInt(candidates.size()));
	}

	private List<ArmorSet<T>> setsForLevel(int level) {
		Map.Entry<Integer, List<ArmorSet<T>>> entry = sets.floorEntry(level);
		if (entry == null) {
			return List.of(defaultSet);
		}
		return entry.getValue();
	}

	private static Map<Integer, List<List<String>>> readJson(InputStream input) {
		if (input == null) {
			throw new IllegalStateException("Missing armor set resource " + DEFAULT_RESOURCE);
		}
		try (Reader reader = new java.io.InputStreamReader(input)) {
			Map<Integer, List<List<String>>> parsed = new Gson().fromJson(reader, CONFIG_TYPE);
			return parsed == null ? Map.of() : parsed;
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read armor set resource " + DEFAULT_RESOURCE, e);
		}
	}

	private static InputStream openDefaultResource() {
		return ArmorSetCatalog.class.getResourceAsStream(DEFAULT_RESOURCE);
	}

	private static void writeDefaults(Path configFile, Map<Integer, List<List<String>>> defaults) {
		try {
			Path parent = configFile.toAbsolutePath().getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Gson gson = new GsonBuilder().setPrettyPrinting().create();
			try (Writer writer = Files.newBufferedWriter(configFile)) {
				gson.toJson(defaults, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("Failed to write default armor sets to {}", configFile, e);
		}
	}

	private static <T> NavigableMap<Integer, List<ArmorSet<T>>> resolve(
		Map<Integer, List<List<String>>> raw,
		Function<String, T> itemLookup
	) {
		TreeMap<Integer, List<ArmorSet<T>>> resolved = new TreeMap<>();
		raw.forEach((level, rawSets) -> {
			if (rawSets == null) return;
			List<ArmorSet<T>> levelSets = new ArrayList<>();
			for (List<String> rawSet : rawSets) {
				if (rawSet == null) continue;
				List<T> items = new ArrayList<>();
				for (String id : rawSet) {
					if (id == null) continue;
					T item = itemLookup.apply(id);
					if (item != null) {
						items.add(item);
					}
				}
				if (!items.isEmpty()) {
					levelSets.add(new ArmorSet<>(items));
				}
			}
			if (!levelSets.isEmpty()) {
				resolved.put(level, List.copyOf(levelSets));
			}
		});
		return resolved;
	}
}
