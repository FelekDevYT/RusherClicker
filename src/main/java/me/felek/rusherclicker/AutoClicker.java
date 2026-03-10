package me.felek.rusherclicker;

import net.minecraft.client.KeyMapping;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.utils.Timer;

public class AutoClicker extends ToggleableModule {

	private final BooleanSetting inScreens = new BooleanSetting("While In Screens", "Click while a screen is open.", true);

	private final EnumSetting<Mode> leftClickMode = new EnumSetting<>("Left Mode", "Method for left clicks.", Mode.Press);
	private final NumberSetting<Integer> leftClickDelay = new NumberSetting<>("Left Delay", "Delay in ticks.", 2, 0, 60);

	private final EnumSetting<Mode> rightClickMode = new EnumSetting<>("Right Mode", "Method for right clicks.", Mode.Press);
	private final NumberSetting<Integer> rightClickDelay = new NumberSetting<>("Right Delay", "Delay in ticks.", 2, 0, 60);

	private Timer rightClickTimer, leftClickTimer;

	public AutoClicker() {
		super("AutoClicker", "Automatically clicks for you", ModuleCategory.PLAYER);
		this.registerSettings(inScreens, leftClickMode, leftClickDelay, rightClickMode, rightClickDelay);

		leftClickDelay.setVisibility(() -> leftClickMode.getValue() == Mode.Press);
		rightClickDelay.setVisibility(() -> rightClickMode.getValue() == Mode.Press);

		leftClickTimer = new Timer();
		rightClickTimer = new Timer();
	}

	@Override
	public void onEnable() {
		rightClickTimer.reset();
		leftClickTimer.reset();
	}

	@Override
	public void onDisable() {
		if (mc.options != null) {//reset
			mc.options.keyAttack.setDown(false);
			mc.options.keyUse.setDown(false);
		}
	}

	@Subscribe
	public void onUpdate(EventUpdate event) {
		if (mc.player == null || mc.options == null) return;
		if (!inScreens.getValue() && mc.screen != null) return;

		switch (leftClickMode.getValue()) {
			case Hold -> {
				mc.options.keyAttack.setDown(true);
			}
			case Press -> {
				if (leftClickTimer.ticksPassed(leftClickDelay.getValue())) {
					KeyMapping.click(mc.options.keyAttack.getDefaultKey());
					leftClickTimer.reset();
				}
			}
			case Disabled -> {
				if (mc.options.keyAttack.isDown()) mc.options.keyAttack.setDown(false);
			}
		}

		switch (rightClickMode.getValue()) {
			case Hold -> {
				mc.options.keyUse.setDown(true);
			}
			case Press -> {
				if (rightClickTimer.ticksPassed(rightClickDelay.getValue())) {
					KeyMapping.click(mc.options.keyUse.getDefaultKey());
					rightClickDelay.reset();
				}
			}
			case Disabled -> {
				if (mc.options.keyUse.isDown()) mc.options.keyUse.setDown(false);
			}
		}
	}

    public enum Mode {
        Disabled,
        Hold,
        Press
    }
}