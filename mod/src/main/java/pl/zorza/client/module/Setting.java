package pl.zorza.client.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.function.Supplier;

public abstract class Setting {
    public final String id;
    public final String name;
    private Supplier<Boolean> visible = () -> true;

    protected Setting(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** Pokazuj to ustawienie tylko, gdy warunek jest spełniony (np. wybrana lewa ręka). */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T when(Supplier<Boolean> cond) {
        this.visible = cond;
        return (T) this;
    }

    public boolean visible() { return visible.get(); }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement e);

    public abstract void reset();

    public static class Bool extends Setting {
        public boolean value;
        private final boolean def;

        public Bool(String id, String name, boolean def) {
            super(id, name);
            this.value = this.def = def;
        }

        public JsonElement toJson() { return new JsonPrimitive(value); }

        public void fromJson(JsonElement e) { value = e.getAsBoolean(); }

        public void reset() { value = def; }
    }

    public static class Num extends Setting {
        public double value;
        public final double min, max, step;
        private final double def;

        public Num(String id, String name, double def, double min, double max, double step) {
            super(id, name);
            this.value = this.def = def;
            this.min = min;
            this.max = max;
            this.step = step;
        }

        public void set(double v) {
            v = Math.round(v / step) * step;
            value = Math.max(min, Math.min(max, v));
        }

        public JsonElement toJson() { return new JsonPrimitive(value); }

        public void fromJson(JsonElement e) { set(e.getAsDouble()); }

        public void reset() { value = def; }
    }

    public static class Color extends Setting {
        public static final int[] PALETTE = {
                0xFFFFFFFF, 0xFFB0B0B8, 0xFF2F6BFF, 0xFF7C4DFF, 0xFFD946EF, 0xFFFF4D6D,
                0xFFFF7A1A, 0xFFF5B400, 0xFF22C55E, 0xFF14B8A6, 0xFF06B6D4, 0xFF000000};
        public int value;
        private final int def;

        public Color(String id, String name, int def) {
            super(id, name);
            this.value = this.def = def;
        }

        /** Tęcza: kolor sam płynnie zmienia odcień (value jest podmieniane co klatkę). */
        public boolean rainbow = false;

        public void tickRainbow() {
            if (!rainbow) return;
            float h = (System.currentTimeMillis() % 6000L) / 6000f;
            value = 0xFF000000 | net.minecraft.util.math.MathHelper.hsvToRgb(h, 0.7f, 1f);
        }

        public JsonElement toJson() { return rainbow ? new JsonPrimitive("rainbow") : new JsonPrimitive(value); }

        public void fromJson(JsonElement e) {
            rainbow = e.isJsonPrimitive() && e.getAsJsonPrimitive().isString();
            if (!rainbow) value = e.getAsInt();
        }

        public void reset() {
            value = def;
            rainbow = false;
        }
    }

    /** Pole tekstowe (np. własny nick). */
    public static class Text extends Setting {
        public String value;
        public final int max;
        public final String hint;
        private final String def;

        public Text(String id, String name, String def, int max, String hint) {
            super(id, name);
            this.value = this.def = def;
            this.max = max;
            this.hint = hint;
        }

        public JsonElement toJson() { return new JsonPrimitive(value); }

        public void fromJson(JsonElement e) {
            value = e.getAsString();
            if (value.length() > max) value = value.substring(0, max);
        }

        public void reset() { value = def; }
    }

    /** Przycisk w ustawieniach (np. "Test"). */
    public static class Action extends Setting {
        public final String label;
        public final Runnable run;

        public Action(String id, String name, String label, Runnable run) {
            super(id, name);
            this.label = label;
            this.run = run;
        }

        public JsonElement toJson() { return null; }

        public void fromJson(JsonElement e) {}

        public void reset() {}
    }

    /** Wybór z listy (np. dźwięk) – lista może się zmieniać, np. pliki z folderu. */
    public static class Choice extends Setting {
        public String value;
        private final String def;
        private final Supplier<List<String>> options;

        public Choice(String id, String name, String def, Supplier<List<String>> options) {
            super(id, name);
            this.value = this.def = def;
            this.options = options;
        }

        public List<String> options() { return options.get(); }

        public void cycle(int dir) {
            List<String> o = options();
            if (o.isEmpty()) return;
            int i = o.indexOf(value);
            value = o.get(Math.floorMod((i < 0 ? 0 : i) + dir, o.size()));
        }

        public JsonElement toJson() { return new JsonPrimitive(value); }

        public void fromJson(JsonElement e) {
            if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {   // stare ustawienie: numer dźwięku
                List<String> o = options();
                int i = e.getAsInt() - 1;
                value = i >= 0 && i < o.size() ? o.get(i) : def;
            } else value = e.getAsString();
        }

        public void reset() { value = def; }
    }

    /** Sam napis z wartością (bez zapisu), np. "Main hand: Right". */
    public static class Info extends Setting {
        private final Supplier<String> value;

        public Info(String id, String name, Supplier<String> value) {
            super(id, name);
            this.value = value;
        }

        public String value() {
            try { return value.get(); } catch (Throwable t) { return "-"; }
        }

        public JsonElement toJson() { return null; }

        public void fromJson(JsonElement e) {}

        public void reset() {}
    }
}
