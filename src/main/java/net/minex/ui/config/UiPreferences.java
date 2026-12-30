package net.minex.ui.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class UiPreferences {
	public enum ThemeMode {
		MOD_DEFAULT,
		DARK,
		LIGHT
	}

	public enum Preset {
		MIDNIGHT_AMETHYST("Amethyst"),
		OBSIDIAN_SLATE("Slate"),
		EMERALD_FORGE("Emerald"),
		LIGHT_FROST("Light"),
		VANILLA_MINIMAL("Vanilla"),
		HIGH_CONTRAST("Contrast");

		private final String label;

		Preset(String label) {
			this.label = label;
		}

		public String label() {
			return label;
		}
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
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
		.getConfigDir()
		.resolve("minex-ui.json");
	private static UiPreferences instance;

	public ThemeMode themeMode = ThemeMode.MOD_DEFAULT;
	public Preset preset = Preset.MIDNIGHT_AMETHYST;
	public int opacity = 88;
	public CornerStyle cornerStyle = CornerStyle.SOFT;
	public int accentOverride = 0;
	public boolean showHints = true;

	public static UiPreferences get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	public static UiPreferences load() {
		if (!Files.exists(CONFIG_PATH)) {
			UiPreferences prefs = new UiPreferences();
			prefs.save();
			return prefs;
		}
		try {
			String json = Files.readString(CONFIG_PATH);
			UiPreferences loaded = GSON.fromJson(json, UiPreferences.class);
			if (loaded == null) {
				loaded = new UiPreferences();
			}
			loaded.sanitize();
			return loaded;
		} catch (IOException | JsonParseException e) {
			return new UiPreferences();
		}
	}

	public void sanitize() {
		if (themeMode == null) themeMode = ThemeMode.MOD_DEFAULT;
		if (preset == null) preset = Preset.MIDNIGHT_AMETHYST;
		if (cornerStyle == null) cornerStyle = CornerStyle.SOFT;
		opacity = Math.max(50, Math.min(100, opacity));
	}

	public void resetDefaults() {
		themeMode = ThemeMode.MOD_DEFAULT;
		preset = Preset.MIDNIGHT_AMETHYST;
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
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(this));
		} catch (IOException ignored) {
		}
	}
}
