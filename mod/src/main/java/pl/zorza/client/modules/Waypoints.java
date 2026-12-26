package pl.zorza.client.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.zorza.client.ZorzaClient;
import pl.zorza.client.compat.M;
import pl.zorza.client.fx.View;
import pl.zorza.client.gui.R;
import pl.zorza.client.gui.WaypointScreen;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Punkty w świecie: nazwa, odległość i kolor. Osobne dla każdego serwera i świata. */
public class Waypoints extends Module {
    public static final class Point {
        public String name = "Waypoint", dim = "minecraft:overworld";
        public int x, y, z, color = 0xFF2F6BFF;
        public boolean on = true, death = false;
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zorza-waypoints.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public final Setting.Bool death = add(new Setting.Bool("death", "Point where you died", true));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.5, 2.0, 0.1));
    public final Setting.Num maxDist = add(new Setting.Num("max_distance", "Max distance (0 = no limit)", 0, 0, 5000, 100));

    private Map<String, List<Point>> all;
    private boolean wasDead = false;

    public Waypoints() {
        super("waypoints", "Waypoints", "Points in the world with name and distance. Key B opens the list.", Category.UTILITY, false);
        add(new Setting.Action("open", "List of your points", "Open", () -> MinecraftClient.getInstance().setScreen(new WaypointScreen())));
    }

    public String icon() { return "m_waypoint"; }

    private Map<String, List<Point>> data() {
        if (all == null) {
            all = new HashMap<>();
            try {
                if (Files.exists(FILE)) {
                    Map<String, List<Point>> m = GSON.fromJson(Files.readString(FILE), new TypeToken<Map<String, List<Point>>>() {}.getType());
                    if (m != null) all.putAll(m);
                }
            } catch (Exception e) {
                ZorzaClient.LOG.warn("Zorza: nie udało się wczytać punktów", e);
            }
        }
        return all;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data()));
        } catch (Exception e) {
            ZorzaClient.LOG.warn("Zorza: nie udało się zapisać punktów", e);
        }
    }

    /** Punkty tego serwera / świata. */
    public List<Point> here() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String key = mc.isInSingleplayer() && mc.getServer() != null ? "sp:" + mc.getServer().getSaveProperties().getLevelName()
                : mc.getCurrentServerEntry() != null ? "mp:" + mc.getCurrentServerEntry().address : "other";
        return data().computeIfAbsent(key, k -> new ArrayList<>());
    }

    public static String dim(MinecraftClient mc) { return mc.world.getRegistryKey().getValue().toString(); }

    public Point addHere(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Point p = new Point();
        p.name = name;
        p.x = (int) Math.floor(mc.player.getX());
        p.y = (int) Math.floor(mc.player.getY());
        p.z = (int) Math.floor(mc.player.getZ());
        p.dim = dim(mc);
        here().add(p);
        save();
        return p;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        boolean dead = mc.player.isDead();
        if (dead && !wasDead && death.value) {
            here().removeIf(p -> p.death);                       // tylko ostatnia śmierć
            Point p = addHere("Death");
            p.death = true;
            p.color = 0xFFFF4D6D;
            save();
        }
        wasDead = dead;
    }

    public void draw(DrawContext c, MinecraftClient mc) {
        if (!enabled) return;
        String dim = dim(mc);
        R.pxPerUnit = (float) mc.getWindow().getScaleFactor();
        for (Point p : here()) {
            if (!p.on || !dim.equals(p.dim)) continue;
            double dist = Math.sqrt(mc.player.squaredDistanceTo(p.x + 0.5, p.y + 1, p.z + 0.5));
            if (maxDist.value > 0 && dist > maxDist.value) continue;
            float[] s = View.project(p.x + 0.5, p.y + 1.6, p.z + 0.5);
            if (s == null) continue;
            // im bliżej środka ekranu, tym wyraźniej
            float off = (float) Math.hypot(s[0] - c.getScaledWindowWidth() / 2f, s[1] - c.getScaledWindowHeight() / 2f);
            float a = off < 40 ? 1f : 0.75f, k = (float) size.value;
            String d = dist < 1000 ? Math.round(dist) + " m" : String.format(java.util.Locale.ROOT, "%.1f km", dist / 1000);
            float w = R.width(p.name, 9, R.SEMI) + 5 + R.width(d, 8, R.MEDIUM);
            M.push(c);
            M.translate(c, s[0], s[1]);
            M.scale(c, k, k);
            int x = Math.round(-w / 2);
            R.round(c, x - 5, -30, Math.round(w) + 10, 15, 5, R.alpha(0xB30C0C10, a));
            R.text(c, p.name, x, -26.5f, 9, R.alpha(0xFFFFFFFF, a), R.SEMI);
            R.text(c, d, x + w - R.width(d, 8, R.MEDIUM), -26, 8, R.alpha(0xFFB8B8C4, a), R.MEDIUM);
            R.icon(c, p.death ? "m_skull" : "m_waypoint", -6, -12, 12, R.alpha(p.color | 0xFF000000, a));
            M.pop(c);
        }
    }
}
