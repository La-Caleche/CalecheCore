package fr.lacaleche.core.utils.jyaml;

import fr.lacaleche.core.utils.jyaml.file.YamlConfiguration;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.io.File;
import java.io.IOException;

public class Config extends YamlConfiguration {
	private final File file;
	
	public Config(File file) {
		this.file = file;
		try {
			if (!this.file.exists()) this.file.createNewFile();
			this.load(file);
		} catch (IOException e) {
			SentryAPIImpl.getInstance().captureException(e);
		} catch (InvalidConfigurationException e) {
			SentryAPIImpl.getInstance().captureException(e);
		}
		this.save();
	}
	
	public void save() {
		try {
			this.save(this.file);
		} catch (IOException e) {
		}
	}

}