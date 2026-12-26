package pl.zorza.client.modules;

import pl.zorza.client.fx.PostFx;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;

/** Efekty grafiki bez shaderpacka: poświata, mgła, promienie słońca, winieta i wyostrzenie. */
public class GraphicsFx extends Module {
    public static final List<String> LEVELS = List.of("Low", "Medium", "High", "Ultra");
    public final Setting.Choice quality = add(new Setting.Choice("quality", "Quality", "Medium", () -> LEVELS));
    public final Setting.Bool bloom = add(new Setting.Bool("bloom", "Bloom (lights glow)", true));
    public final Setting.Num bloomPower = add(new Setting.Num("bloom_power", "Bloom strength %", 55, 5, 100, 5)).when(() -> bloom.value);
    public final Setting.Num bloomFrom = add(new Setting.Num("bloom_from", "Bloom brightness threshold %", 72, 40, 98, 1)).when(() -> bloom.value);
    public final Setting.Bool atmosphere = add(new Setting.Bool("atmosphere", "Atmosphere (fog)", true));
    public final Setting.Num haze = add(new Setting.Num("haze", "Distant fog %", 45, 0, 100, 5)).when(() -> atmosphere.value);
    public final Setting.Num valley = add(new Setting.Num("valley", "Fog in valleys %", 50, 0, 100, 5)).when(() -> atmosphere.value);
    public final Setting.Num scatter = add(new Setting.Num("scatter", "Sun in the fog %", 60, 0, 100, 5)).when(() -> atmosphere.value);
    public final Setting.Bool dayColors = add(new Setting.Bool("day_colors", "Colors of the time of day", true)).when(() -> atmosphere.value);
    public final Setting.Num dayPower = add(new Setting.Num("day_power", "Time of day strength %", 60, 5, 100, 5)).when(() -> atmosphere.value && dayColors.value);
    public final Setting.Bool rays = add(new Setting.Bool("rays", "Sun rays", true)).when(() -> atmosphere.value);
    public final Setting.Num raysPower = add(new Setting.Num("rays_power", "Sun rays strength %", 50, 5, 100, 5)).when(() -> atmosphere.value && rays.value);
    public final Setting.Num vignette = add(new Setting.Num("vignette", "Vignette (dark corners) %", 28, 0, 100, 2));
    public final Setting.Num sharpen = add(new Setting.Num("sharpen", "Sharpening %", 0, 0, 100, 5));

    public GraphicsFx() {
        super("graphics", "Graphics", "Bloom, fog, sun rays, vignette and sharpening. Turns itself off with a shader pack.", Category.VISUAL, false);
        add(new Setting.Info("state", "Status", PostFx::status));
    }

    public String icon() { return "sparkles"; }
}
