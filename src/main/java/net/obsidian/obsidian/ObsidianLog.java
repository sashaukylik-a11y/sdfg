package net.obsidian.obsidian;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Obsidian keeps its own log file, completely separate from Minecraft's
 * latest.log / debug.log. This way, "clear logs" (the DELETE action) only
 * ever touches this one file and never touches the game's own logs or
 * anything else on disk.
 */
public final class ObsidianLog {

	private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final Path LOG_DIR = FabricLoader.getInstance().getGameDir().resolve("config").resolve("obsidian");
	private static final Path LOG_FILE = LOG_DIR.resolve("obsidian.log");

	private ObsidianLog() {
	}

	public static synchronized void write(String message) {
		try {
			Files.createDirectories(LOG_DIR);
			String line = "[" + LocalDateTime.now().format(TIMESTAMP) + "] " + message + System.lineSeparator();
			try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(
					LOG_FILE,
					StandardOpenOption.CREATE,
					StandardOpenOption.APPEND
			))) {
				writer.print(line);
			}
		} catch (IOException ignored) {
			// Logging failures should never crash the client.
		}
	}

	/**
	 * Clears only Obsidian's own log file. Never touches latest.log,
	 * debug.log, or anything else belonging to Minecraft or other mods,
	 * and never searches the disk for other files.
	 */
	public static synchronized void clear() {
		try {
			Files.createDirectories(LOG_DIR);
			Files.write(LOG_FILE, new byte[0], StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException ignored) {
			// If this fails there's nothing more we can safely do.
		}
	}
}
