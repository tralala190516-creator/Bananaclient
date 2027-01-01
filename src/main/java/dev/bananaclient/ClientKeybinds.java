
/*
 * This file is part of the Meteor Client distribution.
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.themes.meteor.widgets;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.utils.AlignmentX;
import meteordevelopment.meteorclient.gui.widgets.pressable.WPressable;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.util.Mth;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;

public class WMeteorModule extends WPressable implements MeteorWidget {
    private final Module module;
    private final String title;

    private double titleWidth;
    private double statusWidth;

    private double animationProgress1;
    private double animationProgress2;

    public WMeteorModule(Module module, String title) {
        this.module = module;
        this.title = title;
        this.tooltip = module.description;

        if (module.isActive()) {
            animationProgress1 = 1;
            animationProgress2 = 1;
        }
    }

    @Override
    public double pad() {
        return theme.scale(4);
    }

    @Override
    protected void onCalculateSize() {
        double pad = pad();

        if (titleWidth == 0) {
            titleWidth = theme.textWidth(title);
        }

        statusWidth = theme.textWidth("OFF");

        width = pad + titleWidth + theme.scale(10) + statusWidth + pad;
        height = pad + theme.textHeight() + pad;
    }

    @Override
    protected void onPressed(int button) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) {
            module.toggle();
        } else if (button == GLFW_MOUSE_BUTTON_RIGHT) {
            mc.gui.setScreen(theme.moduleScreen(module));
        }
    }

    @Override
    protected void onRender(
        GuiRenderer renderer,
        double mouseX,
        double mouseY,
        double delta
    ) {
        MeteorGuiTheme theme = theme();
        double pad = pad();

        animationProgress1 += delta * 4 *
            ((module.isActive() || mouseOver) ? 1 : -1);
        animationProgress1 = Mth.clamp(animationProgress1, 0, 1);

        animationProgress2 += delta * 6 *
            (module.isActive() ? 1 : -1);
        animationProgress2 = Mth.clamp(animationProgress2, 0, 1);

        if (animationProgress1 > 0) {
            renderer.quad(
                x, y,
                width * animationProgress1,
                height,
                theme.moduleBackground.get()
            );
        }

        if (animationProgress2 > 0) {
            renderer.quad(
                x,
                y + height * (1 - animationProgress2),
                theme.scale(2),
                height * animationProgress2,
                theme.accentColor.get()
            );
        }

        // Module status
        String status = module.isActive() ? "ON" : "OFF";

        double currentStatusWidth = theme.textWidth(status);

        // Space reserved for the module title
        double titleAreaWidth =
            width - pad * 2 - statusWidth - theme.scale(10);

        double titleX = this.x + pad;

        if (theme.moduleAlignment.get() == AlignmentX.Center) {
            titleX += titleAreaWidth / 2 - titleWidth / 2;
        } else if (theme.moduleAlignment.get() == AlignmentX.Right) {
            titleX += titleAreaWidth - titleWidth;
        }

        // Draw module name
        renderer.text(
            title,
            titleX,
            y + pad,
            theme.textColor.get(),
            false
        );

        // Draw ON / OFF on the right
        double statusX =
            this.x + width - pad - currentStatusWidth;

        int statusColor = module.isActive()
            ? theme.accentColor.get()
            : theme.textColor.get();

        renderer.text(
            status,
            statusX,
            y + pad,
            statusColor,
            false
        );
    }
}
