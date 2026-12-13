package pl.gran.gran.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class YoutubeIds {

	private static final Pattern ID = Pattern.compile("^[A-Za-z0-9_-]{6,20}$");
	private static final Pattern FROM_URL = Pattern.compile(
			"(?:youtu\\.be/|youtube\\.com/(?:watch\\?v=|embed/|shorts/))([A-Za-z0-9_-]{6,20})");

	private YoutubeIds() {
	}

	public static String normalize(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		String value = raw.trim();
		if (ID.matcher(value).matches()) {
			return value;
		}
		Matcher matcher = FROM_URL.matcher(value);
		if (matcher.find()) {
			return matcher.group(1);
		}
		throw new IllegalArgumentException("Niepoprawny YouTube ID lub link");
	}
}
