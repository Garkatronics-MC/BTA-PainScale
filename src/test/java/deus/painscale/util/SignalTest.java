package deus.painscale.util;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignalTest {

	@Test
	void connectedListenerReceivesEmittedValues() {
		Signal<String> signal = new Signal<>();
		List<String> received = new ArrayList<>();
		Signal.Listener<String> listener = (s, value) -> received.add(value);

		signal.connect(listener);
		signal.emit("first");
		signal.emit("second");

		assertEquals(List.of("first", "second"), received);
	}

	@Test
	void duplicateListenerIsConnectedOnlyOnce() {
		Signal<Integer> signal = new Signal<>();
		List<Integer> received = new ArrayList<>();
		Signal.Listener<Integer> listener = (s, value) -> received.add(value);

		signal.connect(listener);
		signal.connect(listener);
		signal.emit(7);

		assertEquals(List.of(7), received);
	}

	@Test
	void silencedSignalDoesNotNotifyListeners() {
		Signal<String> signal = new Signal<>();
		List<String> received = new ArrayList<>();
		signal.connect((s, value) -> received.add(value));
		signal.silenced = true;

		signal.emit("ignored");

		assertTrue(received.isEmpty());
		assertFalse(signal.getListeners().isEmpty());
	}
}
