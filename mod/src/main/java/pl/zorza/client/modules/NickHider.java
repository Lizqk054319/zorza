package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

public class NickHider extends Module {
    public final Setting.Bool others = add(new Setting.Bool("others", "Hide names above other players", true));
    public final Setting.Bool own = add(new Setting.Bool("own", "Hide your nick (chat, TAB, F5)", false));
    public final Setting.Text fake = add(new Setting.Text("fake", "Your fake nick", "", 16, "You")).when(() -> own.value);

    public NickHider() {
        super("nick_hider", "Nick Hider", "Hides nicknames. Only you see the change.", Category.UTILITY, false);
    }

    public String icon() { return "m_nick"; }

    public String filter(String s) {
        if (!enabled || !own.value || s == null || s.length() < 3) return s;
        var ses = net.minecraft.client.MinecraftClient.getInstance().getSession();
        String me = ses == null ? "" : ses.getUsername();
        if (me.length() < 3 || !s.contains(me)) return s;
        return s.replace(me, fake.value.isBlank() ? "You" : fake.value.trim());
    }
}
