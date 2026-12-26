package pl.zorza.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Locale;

/**
 * Co gra w Spotify – przez systemowe sterowanie multimediami Windows (bez logowania i bez internetu).
 * Pomocniczy proces działa tylko wtedy, gdy moduł jest włączony, i kończy się razem z grą.
 */
public final class Media {
    public record Song(String title, String artist, boolean playing, long pos, long dur, long at) {
        /** Pozycja w utworze teraz (ms). */
        public long now() { return Math.min(dur <= 0 ? Long.MAX_VALUE : dur, pos + (playing ? System.currentTimeMillis() - at : 0)); }
    }

    public static volatile Song song;
    public static final boolean SUPPORTED = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    private static Process proc;
    private static long startedAt = 0;
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("zorza");

    private Media() {}

    public static void tick(boolean wanted) {
        if (!SUPPORTED) return;
        boolean alive = proc != null && proc.isAlive();
        if (wanted && !alive && System.currentTimeMillis() - startedAt > 15000) start();
        else if (!wanted && alive) stop();
    }

    public static void stop() {
        if (proc != null) proc.destroy();
        proc = null;
        song = null;
        startedAt = 0;
    }

    private static void start() {
        startedAt = System.currentTimeMillis();
        try (InputStream in = Media.class.getResourceAsStream("/assets/zorza/media.ps1")) {
            Files.createDirectories(DIR);
            Path ps = DIR.resolve("media.ps1");
            Files.copy(in, ps, StandardCopyOption.REPLACE_EXISTING);
            Files.deleteIfExists(DIR.resolve("media.cmd.txt"));
            Process p = proc = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", ps.toAbsolutePath().toString(),
                    "-CmdFile", DIR.resolve("media.cmd.txt").toAbsolutePath().toString(), "-ParentId", String.valueOf(ProcessHandle.current().pid()))
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            Thread t = new Thread(() -> read(p), "Zora media");
            t.setDaemon(true);
            t.start();
            Runtime.getRuntime().addShutdownHook(new Thread(p::destroy));
        } catch (Throwable e) {
            ZorzaClient.LOG.warn("Zorza: nie udało się odczytać Spotify", e);
        }
    }

    private static void read(Process p) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            for (String l; (l = r.readLine()) != null; ) {
                if (p != proc) return;
                String[] a = l.trim().split(" ", -1);
                song = a.length == 6 && a[0].equals("SONG") ? new Song(dec(a[1]), dec(a[2]), a[3].equals("1"), Long.parseLong(a[4]), Long.parseLong(a[5]), System.currentTimeMillis()) : null;
            }
        } catch (Exception ignored) {
        }
        if (p == proc) song = null;
    }

    private static String dec(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }

    /** toggle / next / prev */
    public static void command(String c) {
        if (proc == null || !proc.isAlive()) return;
        try {
            Files.writeString(DIR.resolve("media.cmd.txt"), c);
        } catch (Exception ignored) {
        }
    }
}
