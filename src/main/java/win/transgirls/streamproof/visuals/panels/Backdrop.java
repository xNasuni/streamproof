package win.transgirls.streamproof.visuals.panels;

import imgui.ImGui;
import imgui.ImGuiIO;
import win.transgirls.streamproof.visuals.Color;
import win.transgirls.streamproof.visuals.candy.EffectOrder;

public class Backdrop extends PanelInterface {
    @Override
    public PanelType getType() {
        return PanelType.Menu;
    }

    @Override
    public void setup() {
        super.setup();
        this.show();
    }

    @Override
    public void render(ImGuiIO io) {
        this.renderEffects(EffectOrder.BeforeOverlay);

        ImGui.getBackgroundDrawList().addRectFilled(0, 0, io.getDisplaySizeX(), io.getDisplaySizeY(), Color.rgba(0, 0, 0, 155));

        this.renderEffects(EffectOrder.BeforeGui);
        this.renderEffects(EffectOrder.InGui);
        this.renderEffects(EffectOrder.AfterGui);
    }
}