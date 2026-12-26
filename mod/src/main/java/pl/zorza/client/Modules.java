package pl.zorza.client;

import pl.zorza.client.module.Module;
import pl.zorza.client.modules.*;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static Zoom ZOOM;
    public static HitSounds HIT_SOUNDS;
    public static KillSounds KILL_SOUNDS;
    public static Gamma GAMMA;
    public static Freelook FREELOOK;
    public static LowFire LOW_FIRE;
    public static TimeChanger TIME_CHANGER;
    public static ClearWeather CLEAR_WEATHER;
    public static ViewModel VIEW_MODEL;
    public static MiniItems MINI_ITEMS;
    public static HealthIndicators HEALTH;
    public static HudScale HUD_SCALE;
    public static Trails TRAILS;
    public static JumpCircles JUMP_CIRCLES;
    public static JumpParticles JUMP_PARTICLES;
    public static AmbientParticles AMBIENT;
    public static MotionBlur MOTION_BLUR;
    public static CustomHitboxes CUSTOM_HITBOXES;
    public static CustomCrosshair CROSSHAIR;
    public static HideBars HIDE_BARS;

    public static TargetHud TARGET_HUD;
    public static TargetEffect TARGET_EFFECT;
    public static KillEffect KILL_EFFECT;
    public static DamageNumbers DAMAGE_NUMBERS;
    public static HitColor HIT_COLOR;
    public static HitMarker HIT_MARKER;
    public static HitParticles HIT_PARTICLES;
    public static HitShapes HIT_SHAPES;
    public static LowHp LOW_HP;
    public static TotemSounds TOTEM_SOUNDS;
    public static ClickSounds CLICK_SOUNDS;
    public static Halo HALO;
    public static AspectRatio ASPECT;
    public static CustomSky CUSTOM_SKY;
    public static CustomNametag NAMETAG;
    public static Waypoints WAYPOINTS;
    public static ItemInfo ITEM_INFO;
    public static NickHider NICK_HIDER;
    public static AutoReconnect RECONNECT;
    public static ColorGrade COLOR_GRADE;
    public static GraphicsFx GRAPHICS;
    public static Knife KNIFE;
    public static SpotifyHud SPOTIFY;
    public static SkyText SKY_TEXT;

    private Modules() {}

    public static void init() {
        // HUD
        ALL.add(new FpsHud());
        ALL.add(new CpsHud());
        ALL.add(new CoordinatesHud());
        ALL.add(new ArmorStatusHud());
        ALL.add(new PotionEffectsHud());
        ALL.add(new KeystrokesHud());
        ALL.add(new ItemCounterHud());
        ALL.add(new ClockHud());
        ALL.add(new DirectionHud());
        ALL.add(new PingHud());
        ALL.add(new SpeedHud());
        ALL.add(new ServerAddressHud());
        ALL.add(new MemoryHud());
        ALL.add(new WatermarkHud());
        // Combat
        ALL.add(TARGET_HUD = new TargetHud());
        ALL.add(TARGET_EFFECT = new TargetEffect());
        ALL.add(KILL_EFFECT = new KillEffect());
        ALL.add(DAMAGE_NUMBERS = new DamageNumbers());
        ALL.add(HIT_COLOR = new HitColor());
        ALL.add(HIT_MARKER = new HitMarker());
        ALL.add(HIT_PARTICLES = new HitParticles());
        ALL.add(HIT_SHAPES = new HitShapes());
        ALL.add(LOW_HP = new LowHp());
        ALL.add(TOTEM_SOUNDS = new TotemSounds());
        ALL.add(CLICK_SOUNDS = new ClickSounds());
        ALL.add(HALO = new Halo());
        ALL.add(ASPECT = new AspectRatio());
        ALL.add(CUSTOM_SKY = new CustomSky());
        ALL.add(NAMETAG = new CustomNametag());
        ALL.add(WAYPOINTS = new Waypoints());
        ALL.add(ITEM_INFO = new ItemInfo());
        ALL.add(NICK_HIDER = new NickHider());
        ALL.add(COLOR_GRADE = new ColorGrade());
        ALL.add(GRAPHICS = new GraphicsFx());
        ALL.add(KNIFE = new Knife());
        ALL.add(SPOTIFY = new SpotifyHud());
        ALL.add(SKY_TEXT = new SkyText());
        ALL.add(RECONNECT = new AutoReconnect());
        ALL.add(new ReachDisplayHud());
        ALL.add(new ComboCounterHud());
        ALL.add(HIT_SOUNDS = new HitSounds());
        ALL.add(KILL_SOUNDS = new KillSounds());
        ALL.add(GAMMA = new Gamma());
        ALL.add(FREELOOK = new Freelook());
        ALL.add(LOW_FIRE = new LowFire());
        ALL.add(TIME_CHANGER = new TimeChanger());
        ALL.add(CLEAR_WEATHER = new ClearWeather());
        ALL.add(VIEW_MODEL = new ViewModel());
        ALL.add(MINI_ITEMS = new MiniItems());
        ALL.add(HEALTH = new HealthIndicators());
        ALL.add(new CooldownsHud());
        ALL.add(HUD_SCALE = new HudScale());
        ALL.add(TRAILS = new Trails());
        ALL.add(JUMP_CIRCLES = new JumpCircles());
        ALL.add(JUMP_PARTICLES = new JumpParticles());
        ALL.add(AMBIENT = new AmbientParticles());
        ALL.add(MOTION_BLUR = new MotionBlur());
        ALL.add(CUSTOM_HITBOXES = new CustomHitboxes());
        ALL.add(HIDE_BARS = new HideBars());
        ALL.add(new DayCounterHud());
        ALL.add(new HurtCam());
        // Utility
        ALL.add(ZOOM = new Zoom());
        ALL.add(new ToggleSprint());
        ALL.add(CROSSHAIR = new CustomCrosshair());
        // Client
        ALL.add(new MenuSettings());
    }
}
