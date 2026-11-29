package io.hamlook.aetheria.features.capes.ui;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.features.capes.Cape;
import io.hamlook.aetheria.features.capes.CapeManager;
import io.hamlook.aetheria.repo.RepoLinks;
import io.hamlook.aetheria.utils.KeybindHelper;
import io.hamlook.aetheria.utils.UrlOpener;
import io.hamlook.aetheria.utils.compat.*;
import io.hamlook.aetheria.utils.render.RenderUtils;
import io.hamlook.aetheria.utils.render.ThemeTextures;
import net.minecraft.client.gui.FontRenderer;

public class CapeSelectorGUI extends AetheriaBaseScreen {

    private static final int GAP = 12;
    private static final int PAD = 16;
    private static final int HEADER_H = 28;
    private static final int FOOTER_H = 32;
    private static final String DISCORD_LINK = "Missing one? Suggest a cape on our Discord";

    private final ThemeContext.HitList hits = new ThemeContext.HitList();
    private final CapeGrid grid = new CapeGrid();
    private RenderUtils.CollapsingField search;
    private EquippedCape equipped;

    private int compH;
    private int capeX, capeY, capeW;
    private int knownCapeCount = -1;
    private boolean draggingThumb;
    private boolean openedOnce;

    @Override
    protected void onInitGui() {
        ThemeTextures.ensure();
        CapeTextures.ensure();
        if (search == null) {
            search = new RenderUtils.CollapsingField("Search capes...", 16)
                    .onChange(grid::setFilter);
        }
        if (equipped == null) equipped = new EquippedCape();
        KeyboardCompat.enableRepeatEvents(true);
        layout();
        syncCapes();
        if (!openedOnce) {
            openedOnce = true;
            grid.markOpened();
            grid.scrollToWorn(currentCapeId());
        }
    }

    private void syncCapes() {
        knownCapeCount = CapeManager.capes.size();
        grid.setCapes(CapeManager.capes.values());
    }

    private void layout() {
        int compW = Math.max(420, Math.min(960, super.width - 48));
        compH = Math.max(260, Math.min(560, super.height - 48));
        int compX = (super.width - compW) / 2;
        int compY = (super.height - compH) / 2;

        int rightW = Math.max(150, compW / 3);
        capeW = compW - rightW - GAP;
        capeX = compX;
        capeY = compY;

        grid.layout(capeX + PAD, capeY + HEADER_H, capeW - 2 * PAD, compH - HEADER_H - FOOTER_H);
        if (search != null) search.bounds(capeX + PAD, capeY + 6, 120, 16);
        equipped.layout(compX + capeW + GAP, compY, rightW, compH);
    }

    @Override
    protected void onDrawScreen(int mouseX, int mouseY, float partialTicks) {
        //#if MC < 1.21
        drawDefaultBackground();
        //#endif
        layout();
        hits.clear(mouseX, mouseY);
        if (CapeManager.capes.size() != knownCapeCount) syncCapes();

        ThemeContext.smoothRounded(capeX, capeY, capeW, compH, 6, CapePalette.PANEL);

        FontRenderer font = MinecraftCompat.getFontRenderer();
        search.render(ThemeContext.LINE, ThemeContext.MUTED);

        String player = localPlayerName();
        String wornId = CapeManager.getCapeIdForPlayer(player);
        if (grid.isEmpty()) {
            String empty = search.value().isEmpty() ? "No capes are available yet." : "No capes match your search.";
            ThemeContext.textCenter(font, empty, capeX + capeW / 2, capeY + compH / 2, ThemeContext.MUTED);
        } else {
            grid.draw(font, hits, mouseX, mouseY, partialTicks, player, wornId);
        }

        Cape equippedCape = wornId == null ? null : CapeManager.getCape(wornId);
        equipped.draw(font, hits, partialTicks, wornId, equippedCape, player);

        drawFooter(font);
    }

    private void drawFooter(FontRenderer font) {
        int footerY = capeY + compH - FOOTER_H;
        ThemeContext.rect(capeX + 6, footerY, capeW - 12, 1, ThemeContext.withAlpha(ThemeContext.TEXT, 0.07f));

        int linkX = capeX + PAD;
        int linkY = footerY + 11;
        int linkW = ThemeContext.width(font, DISCORD_LINK);
        ThemeContext.text(font, DISCORD_LINK, linkX, linkY, ThemeContext.ACCENT);
        if (hits.hover(linkX, linkY, linkW, 12)) {
            ThemeContext.rect(linkX, linkY + 9, linkW, 1, ThemeContext.ACCENT);
        }
        hits.add(linkX, footerY + 8, linkW, 12, null, () -> UrlOpener.open(RepoLinks.discord()));
    }

    private String localPlayerName() {
        return MinecraftCompat.getLocalPlayer() == null || MinecraftCompat.getLocalWorld() == null ? ""
                : MinecraftCompat.getLocalPlayer().getGameProfile().getName();
    }

    private String currentCapeId() {
        return CapeManager.getCapeIdForPlayer(localPlayerName());
    }

    @Override
    protected void onMouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) return;
        if (search.mouseClicked(mouseX, mouseY, button)) return;
        if (hits.click(mouseX, mouseY)) return;
        if (grid.beginThumbDrag(mouseX, mouseY)) {
            draggingThumb = true;
            return;
        }
        if (equipped != null) equipped.mousePressed(mouseX, mouseY);
    }

    @Override
    protected void onMouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (button != 0) return;
        if (draggingThumb) {
            grid.dragThumb(mouseY);
        } else if (equipped != null) {
            equipped.mouseMoved(mouseX);
        }
    }

    @Override
    protected void onMouseReleased(int mouseX, int mouseY, int button) {
        if (button != 0) return;
        draggingThumb = false;
        grid.endThumbDrag();
        if (equipped != null) equipped.mouseReleased();
    }

    private void handleWheel(float notches, int mouseX, int mouseY) {
        grid.handleWheel(notches, mouseX, mouseY);
    }

    //#if MC < 1.16
    @Override
    protected void onHandleMouseInput() {
        int wheel = MouseCompat.getEventDWheel();
        if (wheel != 0) handleWheel(wheel / 120f, GuiScreenUtils.getMouseX(), GuiScreenUtils.getMouseY());
    }
    //#else
    //$$ @Override
    //$$ protected void onMouseScrolled(int mouseX, int mouseY, double verticalAmount) {
    //$$     handleWheel((float) verticalAmount, mouseX, mouseY);
    //$$ }
    //#endif

    @Override
    protected boolean onBeforeVanillaKeys(char typedChar, int keyCode, int modifiers) {
        return search != null && search.consumeBeforeVanilla(keyCode);
    }

    @Override
    protected void onKeyTyped(char typedChar, int keyCode) {
        if (search.keyTyped(typedChar, keyCode)) return;
        if (!KeybindHelper.isEscapeKey(keyCode)) return;
        MinecraftCompat.displayGuiScreen(null);
    }

    //#if MC < 1.21
    //#else
    //$$ @Override
    //$$ protected void onCharTyped(char typedChar, int modifiers) {
    //$$     if (search == null) return;
    //$$     search.keyTyped(typedChar, 0);
    //$$ }
    //#endif

    @Override
    protected void guiClosed() {
        if (search != null) search.deactivate();
        KeyboardCompat.enableRepeatEvents(false);
        ATHRConfig.saveConfig();
    }

}
