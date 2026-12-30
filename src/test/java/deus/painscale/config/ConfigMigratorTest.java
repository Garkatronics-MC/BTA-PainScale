package deus.painscale.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigMigratorTest {

	@TempDir
	Path tempDir;

	@Test
	void outdatedConfigIsBackedUpAndRecreated() throws IOException {
		Path configFile = tempDir.resolve("painscale.cfg");
		Path backupDir = tempDir.resolve("painscale_bk");
		Files.writeString(configFile, "old config");
		AtomicBoolean recreated = new AtomicBoolean(false);
		ConfigMigrator migrator = new ConfigMigrator(configFile, backupDir, () -> 123L);

		Optional<Path> backup = migrator.migrate(0, 1, () -> {
			recreated.set(true);
			Files.writeString(configFile, "new config");
		});

		assertTrue(recreated.get());
		assertTrue(backup.isPresent());
		assertEquals(backupDir.resolve("backup_v0_123.cfg"), backup.get());
		assertEquals("old config", Files.readString(backup.get()));
		assertEquals("new config", Files.readString(configFile));
	}

	@Test
	void upToDateConfigIsLeftUntouched() throws IOException {
		Path configFile = tempDir.resolve("painscale.cfg");
		Path backupDir = tempDir.resolve("painscale_bk");
		Files.writeString(configFile, "current config");
		AtomicBoolean recreated = new AtomicBoolean(false);
		ConfigMigrator migrator = new ConfigMigrator(configFile, backupDir, () -> 123L);

		Optional<Path> backup = migrator.migrate(1, 1, () -> recreated.set(true));

		assertFalse(backup.isPresent());
		assertFalse(recreated.get());
		assertEquals("current config", Files.readString(configFile));
		assertFalse(Files.exists(backupDir));
	}

	@Test
	void missingConfigIsRecreatedWithoutBackup() throws IOException {
		Path configFile = tempDir.resolve("painscale.cfg");
		Path backupDir = tempDir.resolve("painscale_bk");
		AtomicBoolean recreated = new AtomicBoolean(false);
		ConfigMigrator migrator = new ConfigMigrator(configFile, backupDir, () -> 123L);

		Optional<Path> backup = migrator.migrate(-1, 0, () -> {
			recreated.set(true);
			Files.writeString(configFile, "fresh config");
		});

		assertTrue(recreated.get());
		assertFalse(backup.isPresent());
		assertEquals("fresh config", Files.readString(configFile));
	}
}
