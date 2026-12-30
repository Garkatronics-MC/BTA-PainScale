package deus.painscale.mechanics;

import java.util.List;

public record ArmorSet<T>(List<T> items) {
	public ArmorSet {
		if (items == null || items.isEmpty()) {
			throw new IllegalArgumentException("An armor set must contain at least one item");
		}
		if (items.contains(null)) {
			throw new IllegalArgumentException("An armor set cannot contain null items");
		}
		items = List.copyOf(items);
	}
}
