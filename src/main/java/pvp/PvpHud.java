package pvp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "pvphud", name = "PvP HUD", version = "1.0", clientSideOnly = true)
public class PvpHud {
    // ADD NEW THINGS: put a name here, then add its text in text() below
    private static final String[] NAMES = {"FPS", "CPS", "Coords", "Keys"};

    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding menuKey =
            new KeyBinding("Open PvP menu", Keyboard.KEY_RSHIFT, "PvP HUD");
    private final List<Long> clicks = new ArrayList<Long>();
    private Configuration config;

    private String text(String name) {
        if (name.equals("FPS")) return "FPS: " + Minecraft.getDebugFPS();
        if (name.equals("CPS")) return "CPS: " + clicks.size();
        if (name.equals("Coords")) return "XYZ: " + (int) Math.floor(mc.thePlayer.posX) + " "
                + (int) Math.floor(mc.thePlayer.posY) + " " + (int) Math.floor(mc.thePlayer.posZ);
        if (name.equals("Keys")) return key("W", Keyboard.KEY_W) + key("A", Keyboard.KEY_A)
                + key("S", Keyboard.KEY_S) + key("D", Keyboard.KEY_D);
        return name;
    }

    private String key(String label, int code) {
        return (Keyboard.isKeyDown(code) ? "\u00a7a" : "\u00a77") + label + " ";
    }

    private boolean on(String name) {
        return config.get("hud", name, false).getBoolean();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        config.load();
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (menuKey.isPressed()) mc.displayGuiScreen(new Menu());
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.button == 0 && event.buttonstate) clicks.add(System.currentTimeMillis());
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Text event) {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.get(0) > 1000) clicks.remove(0);
        int y = 5;
        for (String name : NAMES) {
            if (!on(name)) continue;
            mc.fontRendererObj.drawStringWithShadow(text(name), 5, y, 0xFFFFFF);
            y += 11;
        }
    }

    private class Menu extends GuiScreen {
        @Override
        public void initGui() {
            buttonList.clear();
            for (int i = 0; i < NAMES.length; i++) {
                buttonList.add(new GuiButton(i, width / 2 - 60, 45 + i * 24, 120, 20, label(NAMES[i])));
            }
        }

        private String label(String name) {
            return name + (on(name) ? " \u00a7aON" : " \u00a7cOFF");
        }

        @Override
        protected void actionPerformed(GuiButton button) throws IOException {
            String name = NAMES[button.id];
            config.get("hud", name, false).set(!on(name));
            config.save();
            button.displayString = label(name);
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            drawDefaultBackground();
            drawCenteredString(fontRendererObj, "PvP HUD", width / 2, 28, 0xFF5555);
            super.drawScreen(mouseX, mouseY, partialTicks);
        }

        @Override
        public boolean doesGuiPauseGame() {
            return false;
        }
    }
}
