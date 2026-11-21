// SPDX-License-Identifier: LGPL-3.0-only
// Derived from MoulConfig (https://github.com/NotEnoughUpdates/MoulConfig)

package io.hamlook.aetheria.core.moulconfig.editors;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigProcessor;
import io.hamlook.aetheria.utils.compat.*;
import io.hamlook.aetheria.utils.render.TextRenderUtils;
import lombok.Getter;
import net.minecraft.client.gui.FontRenderer;

public class GuiOptionEditorAccordion extends GuiOptionEditor {

    @Getter
    private final int accordionId;
    private boolean accordionToggled;

    public GuiOptionEditorAccordion(ConfigProcessor.ProcessedOption option, int accordionId) {
        super(option);
        this.accordionToggled = (boolean) option.get();
        this.accordionId = accordionId;
    }

    public boolean getToggled() {
        return accordionToggled;
    }

    public void setToggled(boolean toggled) {
        accordionToggled = toggled;
        option.set(toggled);
    }

    @Override
    public void render(int x, int y, int width) {
        int height = getHeight();
        ThemeContext.panel(x, y, width, height, rowColor());

        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.disableTexture2D();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.color(1, 1, 1, 1);
        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.TRIANGLES, TessellatorCompat.POSITION);
        if (accordionToggled) {
            vb.pos((double) x + 6, (double) y + 6, 0.0D).endVertex();
            vb.pos((double) x + 9.75f, (double) y + 13.5f, 0.0D).endVertex();
            vb.pos((double) x + 13.5f, (double) y + 6, 0.0D).endVertex();
        } else {
            vb.pos((double) x + 6, (double) y + 13.5f, 0.0D).endVertex();
            vb.pos((double) x + 13.5f, (double) y + 9.75f, 0.0D).endVertex();
            vb.pos((double) x + 6, (double) y + 6, 0.0D).endVertex();
        }
        vb.draw();
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.disableBlend();

        FontRenderer fr = MinecraftCompat.getFontRenderer();
        ThemeContext.rect(x, y, 2, height, accordionToggled ? ThemeContext.ACCENT : ThemeContext.LINE);
        TextRenderUtils.drawStringScaledMaxWidth(option.name, fr, x + 18, y + 13, true, width / 3 - 18, ThemeContext.TEXT);
        renderDescription(x, y, width);
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY) {
        return mouseInput(x, y, width, mouseX, mouseY, MouseCompat.getEventButton(), MouseCompat.getEventButtonState());
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY, int button, boolean pressed) {
        if (pressed && mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + getHeight()) {
            setToggled(!accordionToggled);
            return true;
        }

        return false;
    }

    @Override
    public boolean keyboardInput() {
        return false;
    }
}
