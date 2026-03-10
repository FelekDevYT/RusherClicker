package me.felek.rusherclicker;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.plugin.Plugin;

public class RusherClicker extends Plugin {

	@Override
	public void onLoad() {
		final AutoClicker ac = new AutoClicker();
		RusherHackAPI.getModuleManager().registerFeature(ac);

		this.getLogger().info("RusherClicker initialized");
	}

	@Override
	public void onUnload() {
		this.getLogger().info("Example plugin unloaded!");
	}
}