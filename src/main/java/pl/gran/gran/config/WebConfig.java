package pl.gran.gran.config;

import java.io.IOException;
import java.nio.file.Files;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(UploadProperties.class)
public class WebConfig implements WebMvcConfigurer {

	private final UploadProperties uploadProperties;

	public WebConfig(UploadProperties uploadProperties) {
		this.uploadProperties = uploadProperties;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		try {
			Files.createDirectories(uploadProperties.cruxMediaDir());
		} catch (IOException ignored) {
			// served path still registered; first upload will retry mkdir
		}
		String location = uploadProperties.getDir().toAbsolutePath().toUri().toString();
		if (!location.endsWith("/")) {
			location = location + "/";
		}
		registry.addResourceHandler("/uploads/**")
				.addResourceLocations(location);
	}
}
