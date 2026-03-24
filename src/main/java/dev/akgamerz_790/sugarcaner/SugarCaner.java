package dev.akgamerz_790.sugarcaner;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SugarCaner implements ModInitializer {
	public static final String MOD_ID = "sugarcaner";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// 🔁 Toggle state
	public static boolean ENABLED = false;

	@Override
	public void onInitialize() {
		LOGGER.info("[SugarCaner] SugarCaner loaded...");
	}
}