package deus.painscale.gui;

import deus.painscale.PainScale;
import deus.painscale.api.IPainScalePlayer;
import deus.painscale.newsystem.DifficultyProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.HudComponentMovable;
import net.minecraft.client.gui.hud.component.layout.Layout;
import net.minecraft.client.gui.hud.component.layout.LayoutSnap;
import org.lwjgl.opengl.GL11;

import java.awt.*;


public class DifficultyMeter extends HudComponentMovable {
	private final int width = 26;
	private final int height = 16;

	private long previousTime = 0;
	private int lastDifficulty = -1;

	public DifficultyMeter(String key, int xSize, int ySize, LayoutSnap layout) {
		super(key, xSize, ySize, layout);
		previousTime = System.currentTimeMillis();

	}

	@Override
	public boolean isVisible() {
		Minecraft mc = Minecraft.getMinecraft();
		return PainScale.OPTIONS.get_show_level().value && mc.thePlayer != null;
	}

	private void renderBar(Minecraft mc, Gui gui, int x, int y, int level, int points, float partialTick) {


		String text = level + " : " + points;
		int textWidth = mc.font.stringWidth(text);
		int textHeight = mc.font.getFont().fontHeight();
		int textX = x + (width - textWidth) / 2;
		int textY = y + (height - textHeight) / 2;
		gui.drawStringNoShadow(mc.font, text, textX, textY, Color.WHITE.getRGB());
	}



	@Override
	public void render(HudIngame gui, int xSizeScreen, int ySizeScreen, float partialTick) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null) {
			return;
		}

		long currentTime = System.currentTimeMillis();
		long elapsed = currentTime - previousTime;

		IPainScalePlayer player = (IPainScalePlayer) mc.thePlayer;
		DifficultyProfile profile = player.ps$getDifficultyProfile();
		int difficulty = profile.globalPoints();

		if (difficulty != lastDifficulty) {
			previousTime = System.currentTimeMillis();
			lastDifficulty = difficulty;
			elapsed = 0;
		}

		if (elapsed > PainScale.OPTIONS.get_ms_delay_level().value) {
			return;
		}

		int x = this.getLayout().getComponentX(this, xSizeScreen);
		int y = this.getLayout().getComponentY(this, ySizeScreen);

		renderBar(mc, gui, x + 2, y, profile.globalLevel(), profile.globalPoints(), partialTick);
	}


	@Override
	public void renderPreview(Gui gui, Layout layout, int xSizeScreen, int ySizeScreen) {
		Minecraft mc = Minecraft.getMinecraft();
		int x = layout.getComponentX(this, xSizeScreen);
		int y = layout.getComponentY(this, ySizeScreen);
		renderBar(mc, gui, x, y, 1, 0, 0.0f);
	}

	private void setColor(Color color) {
		GL11.glColor4f(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
	}

	public Color lerpColor(Color a, Color b, float t) {
		return new Color(
			(int) (a.getRed() + (b.getRed() - a.getRed()) * t),
			(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
			(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t),
			(int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
	}

	public float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}
}
