package deus.painscale.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.function.LongSupplier;

public class ConfigMigrator {
	@FunctionalInterface
	public interface ConfigRecreator {
		void recreate() throws IOException;
	}

	private final Path configFile;
	private final Path backupDir;
	private final LongSupplier clock;

	public ConfigMigrator(Path configFile, Path backupDir) {
		this(configFile, backupDir, System::currentTimeMillis);
	}

	public ConfigMigrator(Path configFile, Path backupDir, LongSupplier clock) {
		this.configFile = configFile;
		this.backupDir = backupDir;
		this.clock = clock;
	}

	public Optional<Path> migrate(int foundVersion, int expectedVersion, ConfigRecreator recreate) throws IOException {
		if (foundVersion == expectedVersion) {
			return Optional.empty();
		}

		Files.createDirectories(backupDir);
		Path backupPath = null;
		if (Files.exists(configFile)) {
			String backupName = "backup_v" + foundVersion + "_" + clock.getAsLong() + ".cfg";
			backupPath = backupDir.resolve(backupName);
			Files.move(configFile, backupPath, StandardCopyOption.REPLACE_EXISTING);
		}

		recreate.recreate();
		return Optional.ofNullable(backupPath);
	}
}
