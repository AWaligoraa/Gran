package pl.gran.gran.config;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gran.upload")
public class UploadProperties {

	/**
	 * Directory for user-uploaded crux photos (relative to working dir or absolute).
	 */
	private Path dir = Path.of("uploads");

	public Path getDir() {
		return dir;
	}

	public void setDir(Path dir) {
		this.dir = dir;
	}

	public Path cruxMediaDir() {
		return dir.resolve("crux-media");
	}
}
