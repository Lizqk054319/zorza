package pl.zorza.client.modules;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
//#if MC >= 1.20.3
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
//#else
//$$ import net.minecraft.client.gui.screen.ConnectScreen;
//#endif
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

/** Po rozłączeniu łączy się ponownie; każda kolejna próba czeka dłużej (do 60 s). */
public class AutoReconnect extends Module {
    public final Setting.Num delay = add(new Setting.Num("delay", "First try after (seconds)", 5, 3, 30, 1));
    public final Setting.Num max = add(new Setting.Num("max", "Max tries (0 = no limit)", 0, 0, 20, 1));

    private ServerInfo last;
    private int attempts;
    private boolean cancelled;

    public AutoReconnect() {
        super("auto_reconnect", "Auto Reconnect", "Joins the server again after you get disconnected.", Category.UTILITY, false);
        ClientPlayConnectionEvents.JOIN.register((h, s, mc) -> {
            if (mc.getCurrentServerEntry() != null) last = mc.getCurrentServerEntry();
            attempts = 0;
            cancelled = false;
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof DisconnectedScreen) setup(mc, screen, w, h);
        });
    }

    public String icon() { return "m_reconnect"; }

    private static String s(String pl, String en) {
        return MinecraftClient.getInstance().getLanguageManager().getLanguage().startsWith("pl") ? pl : en;
    }

    private void setup(MinecraftClient mc, Screen screen, int w, int h) {
        if (!enabled || last == null || cancelled || (max.value > 0 && attempts >= max.value)) return;
        long[] at = {System.currentTimeMillis() + Math.min(60, (long) delay.value * (attempts + 1)) * 1000L};
        ButtonWidget now = ButtonWidget.builder(label(at[0]), b -> connect(mc)).dimensions(w / 2 - 100, h - 52, 200, 20).build();
        ButtonWidget no = ButtonWidget.builder(Text.literal(s("Nie łącz ponownie", "Do not reconnect")), b -> {
            cancelled = true;
            b.active = false;
        }).dimensions(w / 2 - 100, h - 28, 200, 20).build();
        Screens.getButtons(screen).add(now);
        Screens.getButtons(screen).add(no);
        ScreenEvents.afterRender(screen).register((sc, ctx, mx, my, d) -> {
            if (cancelled) return;
            now.setMessage(label(at[0]));
            if (System.currentTimeMillis() >= at[0]) {
                at[0] = Long.MAX_VALUE;
                connect(mc);
            }
        });
    }

    private Text label(long at) {
        long left = Math.max(0, (at - System.currentTimeMillis() + 999) / 1000);
        return Text.literal(s("Połącz ponownie (", "Reconnect (") + Math.min(left, 60) + " s)");
    }

    private void connect(MinecraftClient mc) {
        attempts++;
        ServerInfo info = last;
        mc.execute(() -> {
            Screen parent = new MultiplayerScreen(new TitleScreen());
            //#if MC >= 1.20.5
            ConnectScreen.connect(parent, mc, ServerAddress.parse(info.address), info, false, null);
            //#else
            //$$ ConnectScreen.connect(parent, mc, ServerAddress.parse(info.address), info, false);
            //#endif
        });
    }
}
