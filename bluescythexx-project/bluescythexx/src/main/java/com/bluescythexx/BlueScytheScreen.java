package com.bluescythexx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlueScytheScreen extends Screen {
	private static final int PANEL_W = 250;
	private static final int HEADER_H = 34;
	private static final int PAD = 10;
	private static final int ROW_H = 22;
	private static final int ROW_GAP = 4;
	private static final int FOOTER_H = 34;

	private static final int COL_BORDER = 0xFF2D7DFF;
	private static final int COL_PANEL = 0xFF070A12;
	private static final int COL_HEADER = 0xFF0B1220;
	private static final int COL_ROW = 0xFF0D1424;
	private static final int COL_ROW_HOVER = 0xFF15233F;
	private static final int COL_TEXT = 0xFFE6EEFF;
	private static final int COL_TEXT_DIM = 0xFF6F86B3;
	private static final int COL_ACCENT = 0xFF4DA3FF;
	private static final int COL_TRACK_OFF = 0xFF1A2236;

	private static final SpawnerType[] TYPES = SpawnerType.values();

	public BlueScytheScreen() {
		super(Component.literal("BlueScytheXX"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int panelH() {
		// master row + one row per type
		int rows = TYPES.length + 1;
		return HEADER_H + PAD + rows * (ROW_H + ROW_GAP) + FOOTER_H;
	}

	private int panelX() {
		return (this.width - PANEL_W) / 2;
	}

	private int panelY() {
		return (this.height - panelH()) / 2;
	}

	private int rowX() {
		return panelX() + PAD;
	}

	private int rowW() {
		return PANEL_W - PAD * 2;
	}

	private int rowY(int index) {
		return panelY() + HEADER_H + PAD + index * (ROW_H + ROW_GAP);
	}

	private int footerY() {
		return rowY(TYPES.length + 1) + 2;
	}

	@Override
	protected void init() {
		// Invisible click targets. The pretty drawing is done in render(), on top of them.
		addRenderableWidget(Button.builder(Component.empty(), b -> BlueScytheXX.enabled = !BlueScytheXX.enabled)
				.bounds(rowX(), rowY(0), rowW(), ROW_H).build());

		for (int i = 0; i < TYPES.length; i++) {
			SpawnerType type = TYPES[i];
			addRenderableWidget(Button.builder(Component.empty(), b -> type.enabled = !type.enabled)
					.bounds(rowX(), rowY(i + 1), rowW(), ROW_H).build());
		}

		int halfW = (rowW() - 6) / 2;
		addRenderableWidget(Button.builder(Component.empty(), b -> setAll(true))
				.bounds(rowX(), footerY(), halfW, 20).build());
		addRenderableWidget(Button.builder(Component.empty(), b -> setAll(false))
				.bounds(rowX() + halfW + 6, footerY(), halfW, 20).build());
	}

	private static void setAll(boolean value) {
		for (SpawnerType type : TYPES) {
			type.enabled = value;
		}
	}

	private static boolean inside(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Background + (invisible) widgets first, then our own drawing on top of them.
		super.render(g, mouseX, mouseY, partialTick);

		int px = panelX();
		int py = panelY();
		int ph = panelH();

		// Panel with a blue outline
		g.fill(px - 1, py - 1, px + PANEL_W + 1, py + ph + 1, COL_BORDER);
		g.fill(px, py, px + PANEL_W, py + ph, COL_PANEL);

		// Header
		g.fill(px, py, px + PANEL_W, py + HEADER_H, COL_HEADER);
		g.fill(px, py + HEADER_H - 2, px + PANEL_W, py + HEADER_H, COL_BORDER);
		g.drawString(this.font, Component.literal("BlueScytheXX").withStyle(ChatFormatting.BOLD), px + PAD, py + 8, COL_ACCENT, false);
		g.drawString(this.font, "Spawner ESP", px + PAD, py + 20, COL_TEXT_DIM, false);

		// Master row
		drawRow(g, mouseX, mouseY, 0, "ESP", COL_ACCENT, BlueScytheXX.enabled);

		// One row per spawner type
		for (int i = 0; i < TYPES.length; i++) {
			SpawnerType type = TYPES[i];
			drawRow(g, mouseX, mouseY, i + 1, type.label, type.argb, type.enabled);
		}

		// Footer buttons
		int halfW = (rowW() - 6) / 2;
		drawFooterButton(g, mouseX, mouseY, rowX(), footerY(), halfW, "ALL ON");
		drawFooterButton(g, mouseX, mouseY, rowX() + halfW + 6, footerY(), halfW, "ALL OFF");
	}

	private void drawRow(GuiGraphics g, int mouseX, int mouseY, int index, String label, int stripeColor, boolean on) {
		int x = rowX();
		int y = rowY(index);
		int w = rowW();
		boolean hover = inside(mouseX, mouseY, x, y, w, ROW_H);

		g.fill(x, y, x + w, y + ROW_H, hover ? COL_ROW_HOVER : COL_ROW);
		g.fill(x, y, x + 3, y + ROW_H, stripeColor);
		g.drawString(this.font, label, x + 10, y + (ROW_H - 8) / 2, on ? COL_TEXT : COL_TEXT_DIM, false);

		// Toggle switch
		int tw = 28;
		int th = 12;
		int tx = x + w - tw - 8;
		int ty = y + (ROW_H - th) / 2;
		g.fill(tx, ty, tx + tw, ty + th, on ? COL_BORDER : COL_TRACK_OFF);
		int knobX = on ? tx + tw - th + 1 : tx + 1;
		g.fill(knobX, ty + 1, knobX + th - 2, ty + th - 1, on ? 0xFFFFFFFF : 0xFF5A6A8C);
	}

	private void drawFooterButton(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, String text) {
		boolean hover = inside(mouseX, mouseY, x, y, w, 20);
		g.fill(x, y, x + w, y + 20, hover ? COL_BORDER : COL_HEADER);
		g.fill(x, y, x + w, y + 1, COL_BORDER);
		g.fill(x, y + 19, x + w, y + 20, COL_BORDER);
		g.fill(x, y, x + 1, y + 20, COL_BORDER);
		g.fill(x + w - 1, y, x + w, y + 20, COL_BORDER);
		int tx = x + (w - this.font.width(text)) / 2;
		g.drawString(this.font, text, tx, y + 6, COL_TEXT, false);
	}
}
