package net.minex.ui.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UiPreferences {
	public enum ThemeMode {
		MOD_DEFAULT,
		DARK,
		LIGHT
	}

	public enum CornerStyle {
		SHARP(0, "Sharp"),
		SOFT(2, "Soft"),
		ROUNDED(4, "Rounded");

		private final int radius;
		private final String label;

		CornerStyle(int radius, String label) {
			this.radius = radius;
			this.label = label;
		}

		public int radius() {
			return radius;
		}

		public String label() {
			return label;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, UiPreferences> INSTANCES = new ConcurrentHashMap<>();
	private static volatile String defaultScope = "minex-ui";

	// Transient so Gson does not reflect into java.nio.file.Path internals.
	private transient Path configPath;

	public ThemeMode themeMode = ThemeMode.MOD_DEFAULT;
	public int opacity = 88;
	public CornerStyle cornerStyle = CornerStyle.SOFT;
	public int accentOverride = 0;
	public boolean showHints = true;

	public static void setDefaultScope(String scope) {
		defaultScope = normalizeScope(scope);
	}

	public static UiPreferences get() {
		return forMod(defaultScope);
	}

	public static UiPreferences forMod(String modId) {
		String key = normalizeScope(modId);
		return INSTANCES.computeIfAbsent(key, k -> load(pathFor(k)));
	}

	public static UiPreferences load() {
		return load(pathFor(defaultScope));
	}

	public static UiPreferences load(Path path) {
		if (!Files.exists(path)) {
			UiPreferences prefs = new UiPreferences();
			prefs.configPath = path;
			prefs.save();
			return prefs;
		}
		try {
			String json = Files.readString(path);
			UiPreferences loaded = GSON.fromJson(json, UiPreferences.class);
			if (loaded == null) {
				loaded = new UiPreferences();
			}
			loaded.configPath = path;
			loaded.sanitize();
			return loaded;
		} catch (IOException | JsonParseException e) {
			System.err.println("[minex-ui] Failed to load preferences from " + path + ": " + e.getMessage());
			UiPreferences fallback = new UiPreferences();
			fallback.configPath = path;
			return fallback;
		}
	}

	private static String normalizeScope(String scope) {
		if (scope == null) {
			return "minex-ui";
		}
		String cleaned = scope.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
		return cleaned.isEmpty() ? "minex-ui" : cleaned;
	}

	private static Path pathFor(String scope) {
		String fileName = "minex-ui".equals(scope) ? "minex-ui.json" : scope + "-ui.json";
		Minecraft mc = Minecraft.getInstance();
		Path base = mc != null ? mc.gameDirectory.toPath() : Path.of(".");
		return base.resolve("config").resolve(fileName);
	}

	public void sanitize() {
		if (themeMode == null) themeMode = ThemeMode.MOD_DEFAULT;
		if (cornerStyle == null) cornerStyle = CornerStyle.SOFT;
		opacity = Math.max(0, Math.min(100, opacity));
	}

	public void resetDefaults() {
		themeMode = ThemeMode.MOD_DEFAULT;
		opacity = 88;
		cornerStyle = CornerStyle.SOFT;
		accentOverride = 0;
		showHints = true;
		save();
	}

	public int cornerRadius() {
		return cornerStyle != null ? cornerStyle.radius() : CornerStyle.SOFT.radius();
	}

	public void save() {
		sanitize();
		Path target = configPath != null ? configPath : pathFor(defaultScope);
		try {
			Files.createDirectories(target.getParent());
			Files.writeString(target, GSON.toJson(this));
		} catch (IOException e) {
			System.err.println("[minex-ui] Failed to save preferences to " + target + ": " + e.getMessage());
		}
	}
}
