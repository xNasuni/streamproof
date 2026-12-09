package win.transgirls.streamproof.visuals;

import foundry.imgui.api.ImGuiMC;
import imgui.ImFont;
import imgui.ImFontAtlas;
import imgui.ImFontConfig;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import net.minecraft.resources.Identifier;
import win.transgirls.streamproof.Streamproof;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static win.transgirls.streamproof.Streamproof.LOGGER;
import static win.transgirls.streamproof.Streamproof.mc;
import static win.transgirls.streamproof.visuals.Color.rgba;

public class Style {
    public static final Identifier ICON = Identifier.fromNamespaceAndPath("streamproof", "icon.png");
    private static final int[] SIZES = {16, 18};
    private static final Map<Integer, ImFont> fonts = new HashMap<>();
    private static final List<ImFontConfig> configs = new ArrayList<>();
    private static double bakedGuiScale;

    public static void setup() {
        ImGui.getStyle().setFrameRounding(6f);
        ImGui.getStyle().setWindowRounding(6f);
        ImGui.getStyle().setWindowBorderSize(1f);
        ImGui.getStyle().setPopupRounding(6f);
        ImGui.getStyle().setScrollbarRounding(6f);
        ImGui.getStyle().setGrabRounding(12f);
        ImGui.getStyle().setChildRounding(6f);
        ImGui.getStyle().setTabRounding(6f);
        ImGui.getStyle().setGrabMinSize(15f);
        ImGui.getStyle().setChildBorderSize(0f);
        ImGui.getStyle().setPopupBorderSize(0f);
        ImGui.getStyle().setFrameBorderSize(0f);
        ImGui.getStyle().setTabBorderSize(0f);
        ImGui.getStyle().setScrollbarSize(14f);
        ImGui.getStyle().setWindowPadding(6f, 6f);

        ImGui.pushStyleColor(ImGuiCol.WindowBg, rgba(15, 15, 15, 217));
        ImGui.pushStyleColor(ImGuiCol.TitleBgActive, rgba(15, 15, 15, 255));
        ImGui.pushStyleColor(ImGuiCol.Border, rgba(255, 255, 255, 127));
        ImGui.pushStyleColor(ImGuiCol.CheckMark, rgba(255, 168, 240, 255));
        ImGui.pushStyleColor(ImGuiCol.Button, rgba(28, 28, 28, 255));
        ImGui.pushStyleColor(ImGuiCol.ButtonHovered, rgba(35, 35, 35, 255));
        ImGui.pushStyleColor(ImGuiCol.ButtonActive, rgba(62, 62, 62, 255));
        ImGui.pushStyleColor(ImGuiCol.DockingPreview, rgba(250, 168, 240, 239));
        ImGui.pushStyleColor(ImGuiCol.SliderGrab, rgba(255, 168, 240, 255));
        ImGui.pushStyleColor(ImGuiCol.SliderGrabActive, rgba(255, 196, 245, 255));
        ImGui.pushStyleColor(ImGuiCol.FrameBg, rgba(110, 110, 110, 99));
        ImGui.pushStyleColor(ImGuiCol.FrameBgHovered, rgba(50, 50, 52, 121));
        ImGui.pushStyleColor(ImGuiCol.FrameBgActive, rgba(50, 50, 52, 195));
        ImGui.pushStyleColor(ImGuiCol.ScrollbarGrab, rgba(35, 35, 35, 182));
        ImGui.pushStyleColor(ImGuiCol.ScrollbarGrabHovered, rgba(35, 35, 35, 182));
        ImGui.pushStyleColor(ImGuiCol.ScrollbarGrabActive, rgba(35, 35, 35, 255));
        ImGui.pushStyleColor(ImGuiCol.Header, rgba(240, 196, 255, 108));
        ImGui.pushStyleColor(ImGuiCol.HeaderHovered, rgba(240, 196, 255, 179));
        ImGui.pushStyleColor(ImGuiCol.HeaderActive, rgba(240, 196, 255, 255));
        ImGui.pushStyleColor(ImGuiCol.ResizeGrip, rgba(0, 0, 0, 0));
        ImGui.pushStyleColor(ImGuiCol.ResizeGripHovered, rgba(255, 168, 240, 100));
        ImGui.pushStyleColor(ImGuiCol.ResizeGripActive, rgba(255, 168, 240, 182));
        ImGui.pushStyleColor(ImGuiCol.TextSelectedBg, rgba(252, 135, 255, 89));
        ImGui.pushStyleColor(ImGuiCol.PopupBg, rgba(16, 16, 16, 255));
    }

    public static void registerFonts(ImFontAtlas atlas, float scale) {
        configs.forEach(ImFontConfig::destroy);
        configs.clear();
        fonts.clear();

        float factor = Math.max(scale, (float) mc.getWindow().getGuiScale() / 2f);
        bakedGuiScale = mc.getWindow().getGuiScale();

        try (InputStream fontStream = Streamproof.class.getResourceAsStream("/assets/streamproof/fonts/inter.ttf")) {
            if (fontStream == null) {
                throw new IOException("/assets/streamproof/fonts/inter.ttf not found.");
            }

            byte[] fontBytes = fontStream.readAllBytes();

            for (int size : SIZES) {
                ImFontConfig conf = new ImFontConfig();
                conf.setName(String.format("Inter %dpx", size));
                configs.add(conf);

                fonts.put(size, atlas.addFontFromMemoryTTF(fontBytes, size * factor, conf));
            }

            ImGui.getIO().setFontDefault(getFont(18));
        } catch (Throwable e) {
            LOGGER.error("Streamproof failed to load font, using fallback.", e);
        }
    }

    public static ImFont getFont(int size) {
        return fonts.getOrDefault(size, ImGui.getFont());
    }

    public static void pushFont(int size) {
        ImGui.pushFont(getFont(size), size);
    }

    public static float scale(float value) {
        return value * ImGui.getStyle().getFontScaleMain();
    }

    public static void refreshFonts() {
        if (mc.getWindow().getGuiScale() != bakedGuiScale) {
            ImGuiMC.rebuildFonts();
        }
    }
}
