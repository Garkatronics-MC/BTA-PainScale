package deus.painscale.gui;

import deus.painscale.api.IPainScaleSettings;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.OptionRange;

public class PainScaleOptions implements IPainScaleSettings {
	private final OptionRange ms_delay_points = GameSettings.register(new OptionRange("painscale.msDelayPoints", 6000, 0, 9999));
	private final OptionRange ms_delay_level = GameSettings.register(new OptionRange("painscale.msDelayLevel", 5000, 0, 9999));
	private final OptionBoolean show_points = GameSettings.register(new OptionBoolean("painscale.showPoints", true));
	private final OptionBoolean show_level = GameSettings.register(new OptionBoolean("painscale.showLevel", true));

	@Override
	public OptionRange get_ms_delay_points() {
		return ms_delay_points;
	}

	@Override
	public OptionRange get_ms_delay_level() {
		return ms_delay_level;
	}

	@Override
	public OptionBoolean get_show_level() {
		return show_level;
	}

	@Override
	public OptionBoolean get_show_points() {
		return show_points;
	}
}
