package pl.zorza.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import pl.zorza.client.Config;
import pl.zorza.client.Modules;
import pl.zorza.client.gui.HudEditorScreen;
import pl.zorza.client.gui.ModMenuScreen;
import pl.zorza.client.module.Module;

public class ZorzaScreenshots implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // mała odległość renderowania – w CI (programowe OpenGL) świat ładuje się wtedy szybciej
        context.runOnClient(client -> {
            client.options.getViewDistance().setValue(2);
            client.options.getSimulationDistance().setValue(5);
            client.options.getMaxFps().setValue(20);                 // ekran ładowania nie zjada procesora serwerowi
            // rozmycie tła na ekranie ładowania w programowym OpenGL trwa sekundy na klatkę – świat nie zdążał się wczytać
            client.options.getMenuBackgroundBlurriness().setValue(0);
        });
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getClientWorld().waitForChunksRender();
            context.runOnClient(client -> client.options.getMenuBackgroundBlurriness().setValue(5));   // zrzuty menu jak u graczy
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) {
                    if (m.id.equals("item_counter") || m.id.equals("reach_display") || m.id.equals("keystrokes") || m.id.equals("potion_effects")) m.enabled = true;
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("01-hud");
            // Freelook z prawdziwym klawiszem i ruchem myszy
            context.runOnClient(client -> {
                client.onWindowFocusChanged(true);
                client.mouse.lockCursor();
            });
            context.waitTicks(2);
            context.getInput().moveCursor(200, 0);
            context.waitTicks(3);
            context.runOnClient(client -> pl.zorza.client.ZorzaClient.LOG.info("MOUSE TEST playerYaw={}", client.player.getYaw()));
            context.getInput().holdKey(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT);
            context.waitTicks(5);
            context.getInput().moveCursor(500, -120);
            context.waitTicks(10);
            context.runOnClient(client -> pl.zorza.client.ZorzaClient.LOG.info("FREELOOK TEST active={} camYaw={} playerYaw={} persp={}",
                    Modules.FREELOOK.active, Modules.FREELOOK.yaw, client.player.getYaw(), client.options.getPerspective()));
            context.takeScreenshot("20-freelook-real");
            context.getInput().releaseKey(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT);
            context.waitTicks(5);
            context.runOnClient(client -> {
                Modules.TRAILS.enabled = true;
                Modules.JUMP_CIRCLES.enabled = true;
                Modules.JUMP_PARTICLES.enabled = true;
                Modules.AMBIENT.enabled = true;
                Modules.AMBIENT.density.value = 3;
                client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            });
            context.waitTicks(40);
            context.getInput().holdKeyFor(opts -> opts.forwardKey, 15);
            context.getInput().holdKeyFor(opts -> opts.jumpKey, 3);
            context.waitTicks(4);
            context.runOnClient(client -> pl.zorza.client.ZorzaClient.LOG.info("JUMP TEST onGround={} vy={}", client.player.isOnGround(), client.player.getVelocity().y));
            context.takeScreenshot("21-effects");
            context.runOnClient(client -> {
                Modules.TRAILS.enabled = false;
                Modules.JUMP_CIRCLES.enabled = false;
                Modules.JUMP_PARTICLES.enabled = false;
                Modules.AMBIENT.enabled = false;
                Modules.MOTION_BLUR.enabled = true;
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
            });
            context.runOnClient(client -> Modules.MOTION_BLUR.strength.value = 100);
            sp.getServer().runCommand("execute at @p run fill ^-3 ^ ^5 ^3 ^4 ^5 minecraft:gold_block");
            sp.getServer().runCommand("execute at @p run fill ^-2 ^ ^5 ^2 ^3 ^5 minecraft:air");
            context.waitTicks(10);
            for (int i = 0; i < 6; i++) {
                context.getInput().moveCursor(120, 0);
                context.waitTick();
            }
            context.getInput().moveCursor(120, 0);
            context.takeScreenshot("22-motion-blur");
            context.waitTicks(30);                                   // kamera stoi – obraz ma być ostry, bez smug
            context.takeScreenshot("23-motion-blur-still");
            // wszystkie funkcje Zory naraz – nic nie może się wywalić
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) m.setEnabled(true);
            });
            context.waitTicks(60);
            context.takeScreenshot("30-all-modules");
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) m.setEnabled(false);
            });
            context.waitTicks(5);
            context.runOnClient(client -> {
                Modules.CUSTOM_HITBOXES.enabled = true;
                Modules.CUSTOM_HITBOXES.color.value = 0xFF22C55E;
                Modules.HEALTH.enabled = true;
                Modules.HEALTH.mobs.value = true;
            });
            context.runOnClient(client -> Modules.MOTION_BLUR.enabled = false);
            context.runOnClient(client -> {
                Modules.FREELOOK.active = true;
                Modules.FREELOOK.yaw = client.player.getYaw() + 150;
                Modules.FREELOOK.pitch = 25;
                client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
                Modules.TIME_CHANGER.enabled = true;
                Modules.TIME_CHANGER.time.value = "Sunset";
                client.player.getInventory().setStack(1, new net.minecraft.item.ItemStack(net.minecraft.item.Items.COOKED_BEEF, 25));
            });
            context.waitTicks(20);
            context.takeScreenshot("15-freelook");
            context.runOnClient(client -> {
                Modules.FREELOOK.active = false;
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                //#if MC >= 1.21.5
                //$$ client.player.getInventory().setSelectedSlot(1);
                //#else
                client.player.getInventory().selectedSlot = 1;
                //#endif
                Modules.VIEW_MODEL.enabled = true;
                for (var st : Modules.VIEW_MODEL.settings) {
                    if (st.id.equals("main_ry") && st instanceof pl.zorza.client.module.Setting.Num n) n.value = -25;
                    if (st.id.equals("main_tx") && st instanceof pl.zorza.client.module.Setting.Num n) n.value = -0.15;
                    if (st.id.equals("main_sx") && st instanceof pl.zorza.client.module.Setting.Num n) n.value = 1.4;
                }
            });
            context.waitTicks(20);
            context.runOnClient(client -> {
                client.player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SPEED, 1800, 1));
                client.player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 600, 0));
            });
            context.waitTicks(5);
            context.runOnClient(client -> {
                Modules.HEALTH.enabled = true;
                Modules.HEALTH.mobs.value = true;
                for (var m : Modules.ALL) if (m.id.equals("cooldowns")) m.enabled = true;
                client.player.getItemCooldownManager().set(new net.minecraft.item.ItemStack(net.minecraft.item.Items.ENDER_PEARL), 300);
                client.player.getItemCooldownManager().set(new net.minecraft.item.ItemStack(net.minecraft.item.Items.WIND_CHARGE), 30);
            });
            sp.getServer().runCommand("execute at @p run summon minecraft:zombie ^1 ^ ^4 {NoAI:1b,Health:45f,AbsorptionAmount:6f,attributes:[{id:\"minecraft:max_health\",base:60}]}");
            context.waitTicks(10);
            context.takeScreenshot("16-viewmodel-hotbar");
            sp.getServer().runCommand("gamemode survival @a");
            sp.getServer().runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
            sp.getServer().runCommand("item replace entity @a armor.legs with minecraft:iron_leggings");
            context.waitTicks(10);
            context.takeScreenshot("24a-bars-normal");
            context.runOnClient(client -> {
                Modules.HIDE_BARS.enabled = true;
                Modules.HIDE_BARS.armor.value = true;
                Modules.HIDE_BARS.hunger.value = true;
            });
            context.waitTicks(5);
            context.takeScreenshot("24b-bars-hidden");
            context.runOnClient(client -> Modules.HIDE_BARS.enabled = false);
            // Mini Items: mniejszy przedmiot w prawej ręce, jeszcze mniejszy w lewej
            sp.getServer().runCommand("item replace entity @a weapon.offhand with minecraft:totem_of_undying");
            context.runOnClient(client -> {
                Modules.VIEW_MODEL.enabled = false;
                Modules.MINI_ITEMS.enabled = true;
                Modules.MINI_ITEMS.right.value = 0.5;
                Modules.MINI_ITEMS.left.value = 0.35;
            });
            context.waitTicks(10);
            context.takeScreenshot("25-mini-items");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(Modules.MINI_ITEMS)));
            context.waitTicks(30);
            context.takeScreenshot("26a-mini-items-right");
            context.runOnClient(client -> Modules.MINI_ITEMS.edit.value = "Left hand");
            context.waitTicks(10);
            context.takeScreenshot("26b-mini-items-left");
            context.runOnClient(client -> {
                client.setScreen(null);
                Modules.MINI_ITEMS.enabled = false;
                Modules.VIEW_MODEL.enabled = true;
            });
            // ---- opcje przeniesione z Kosa Visuals
            context.runOnClient(client -> {
                client.setScreen(null);
                for (Module m : Modules.ALL) m.setEnabled(false);
                for (Module m : new Module[]{Modules.DAMAGE_NUMBERS, Modules.HIT_MARKER, Modules.HIT_SHAPES, Modules.HIT_PARTICLES, Modules.HIT_COLOR,
                        Modules.LOW_HP, Modules.HEALTH, Modules.CUSTOM_HITBOXES, Modules.WAYPOINTS, Modules.TARGET_HUD, Modules.KILL_EFFECT}) m.setEnabled(true);
                Modules.HEALTH.mode.value = "Bar";
                Modules.HEALTH.mobs.value = true;
                Modules.CUSTOM_HITBOXES.style.value = "Hologram";
                Modules.HIT_SHAPES.type.value = "Mix";
                Modules.HIT_SHAPES.random.value = true;
                var wp = Modules.WAYPOINTS.addHere("Base");
                var look = client.player.getRotationVec(1f);
                wp.x += (int) (look.x * 40 + look.z * 12);
                wp.z += (int) (look.z * 40 - look.x * 12);
            });
            context.waitTicks(10);
            String[] modes = {"Ghost", "Lightning", "Reaper"};
            for (int k = 0; k < modes.length; k++) {
                String mode = modes[k];
                context.runOnClient(client -> {
                    Modules.KILL_EFFECT.mode.value = mode;
                    for (var e : client.world.getEntities())
                        if (e instanceof net.minecraft.entity.mob.ZombieEntity z) pl.zorza.client.fx.Combat.demo(z, 7.5f, false);
                    pl.zorza.client.fx.KillEffects.spawnTest();
                });
                context.waitTicks(k == 1 ? 3 : 14);
                context.takeScreenshot("4" + k + "-kill-" + mode.toLowerCase());
                context.waitTicks(60);
            }
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) m.setEnabled(false);
                for (Module m : new Module[]{Modules.TARGET_EFFECT, Modules.HALO, Modules.CUSTOM_SKY, Modules.ASPECT, Modules.NAMETAG, Modules.CROSSHAIR, Modules.HEALTH}) m.setEnabled(true);
                Modules.HEALTH.mode.value = "Number";
                Modules.TARGET_EFFECT.preview.value = true;
                Modules.CUSTOM_SKY.night.value = false;
                Modules.NAMETAG.line2.value = "Zora Client";
                client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
                client.player.setPitch(-5f);
            });
            context.waitTicks(20);
            context.takeScreenshot("43-ghosts-halo-sky");
            for (String st : new String[]{"Ring", "Aura"}) {
                context.runOnClient(client -> {
                    Modules.TARGET_EFFECT.style.value = st;
                    Modules.ASPECT.setEnabled(false);
                    Modules.CUSTOM_SKY.preset.value = "Ice";
                });
                context.waitTicks(10);
                context.takeScreenshot("44-" + st.toLowerCase());
            }
            sp.getServer().runCommand("item replace entity @a hotbar.1 with minecraft:diamond_sword");
            sp.getServer().runCommand("setblock ~8 ~-1 ~6 minecraft:lava");
            context.runOnClient(client -> {
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                for (Module m : Modules.ALL) m.setEnabled(false);
                Modules.KNIFE.setEnabled(true);
                client.player.setYaw(client.player.getYaw() + 60f);
                client.player.setPitch(0f);
            });
            for (String st : new String[]{"Crescent", "Fang", "Needle"}) {
                context.runOnClient(client -> Modules.KNIFE.type.value = st);
                context.waitTicks(10);
                context.takeScreenshot("47-knife-" + st.toLowerCase());
            }
            context.runOnClient(client -> {
                Modules.GRAPHICS.setEnabled(true);
                Modules.GRAPHICS.vignette.value = 80;
                Modules.COLOR_GRADE.setEnabled(true);
                Modules.COLOR_GRADE.preset.value = "Juicy";
                Modules.SKY_TEXT.setEnabled(true);
                Modules.SPOTIFY.setEnabled(true);
                Modules.TIME_CHANGER.setEnabled(true);
                Modules.TIME_CHANGER.time.value = "Sunset";
                client.player.setYaw(90f);
            });
            context.waitTicks(40);
            context.takeScreenshot("48-graphics");
            context.runOnClient(client -> pl.zorza.client.ZorzaClient.LOG.info("POSTFX {}", pl.zorza.client.fx.PostFx.status()));
            context.runOnClient(client -> {
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                for (Module m : Modules.ALL) m.setEnabled(false);
                Modules.TARGET_HUD.setEnabled(true);
                client.setScreen(new pl.zorza.client.gui.WaypointScreen());
            });
            context.waitTicks(20);
            context.takeScreenshot("45-waypoints");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(Modules.NAMETAG)));
            context.waitTicks(30);
            context.takeScreenshot("46-nametag-settings");
            sp.getServer().runCommand("gamemode creative @a");
            context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(client.player)));
            context.waitTicks(20);
            context.takeScreenshot("17-inventory");
            context.runOnClient(client -> {
                client.setScreen(null);
                Modules.VIEW_MODEL.enabled = false;
                Modules.TIME_CHANGER.enabled = false;
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
            });
            context.runOnClient(client -> client.setScreen(new HudEditorScreen(true)));
            context.waitTicks(30);
            context.takeScreenshot("02-right-shift");
        context.runOnClient(client -> client.setScreen(new pl.zorza.client.gui.ScaleScreen(null)));
        context.waitTicks(20);
        context.takeScreenshot("19-scale");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(null)));
            context.waitTicks(30);
            context.takeScreenshot("03-mod-menu");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(Modules.ALL.get(3))));
            context.waitTicks(30);
            context.takeScreenshot("04-settings");
            context.runOnClient(client -> {
                Config.compact = true;
                client.setScreen(new ModMenuScreen(null));
            });
            context.waitTicks(30);
            context.takeScreenshot("05-compact");
            context.runOnClient(client -> {
                Config.compact = false;
                client.setScreen(null);
                org.lwjgl.glfw.GLFW.glfwSetWindowSize(client.getWindow().getHandle(), 1600, 900);
            });
            context.waitTicks(40);
            context.runOnClient(client -> client.setScreen(new HudEditorScreen(true)));
            context.waitTicks(30);
            context.takeScreenshot("06-right-shift-big");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(null)));
            context.waitTicks(30);
            context.takeScreenshot("07-mod-menu-big");
            context.runOnClient(client -> client.setScreen(new pl.zorza.client.gui.ZoraModsScreen(null)));
            context.waitTicks(30);
            context.takeScreenshot("10-zora-mods");
            context.runOnClient(client -> client.setScreen(new ModMenuScreen(Modules.KILL_SOUNDS)));
            context.waitTicks(30);
            context.takeScreenshot("08-kill-sounds");
            context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.GameMenuScreen(true)));
            context.waitTicks(30);
            context.takeScreenshot("12-pause");
            context.runOnClient(client -> client.setScreen(null));
        }
        // okno "Połączyć z serwerem?" (dane jak z launchera)
        context.runOnClient(client -> {
            java.util.List<net.minecraft.text.Text> motd = java.util.List.of(
                    net.minecraft.text.Text.literal("ANARCHIA.GG ").formatted(net.minecraft.util.Formatting.WHITE, net.minecraft.util.Formatting.BOLD)
                            .append(net.minecraft.text.Text.literal("» WBIJAJ NA DC.ANARCHIA.GG").formatted(net.minecraft.util.Formatting.YELLOW)),
                    net.minecraft.text.Text.literal("NAPÓJ ANARCHIA JUŻ DOSTĘPNY W ŻABKACH").formatted(net.minecraft.util.Formatting.GREEN));
            client.setScreen(new pl.zorza.client.gui.AutoJoinScreen(new net.minecraft.client.gui.screen.TitleScreen(),
                    new pl.zorza.client.AutoJoin.Data("anarchia.gg", "anarchia.gg", motd, 17316, 17317, null)));
        });
        context.waitTicks(40);
        context.takeScreenshot("09-autojoin");
        context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.TitleScreen()));
        context.waitTicks(40);
        context.takeScreenshot("11-title");
        context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.option.VideoOptionsScreen(
                new net.minecraft.client.gui.screen.TitleScreen(), client, client.options)));
        context.waitTicks(30);
        context.takeScreenshot("13-video-options");
        context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(new net.minecraft.client.gui.screen.TitleScreen())));
        context.waitTicks(30);
        context.takeScreenshot("14-multiplayer");
        context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.multiplayer.DirectConnectScreen(
                new net.minecraft.client.gui.screen.TitleScreen(), b -> {}, new net.minecraft.client.network.ServerInfo("", "", net.minecraft.client.network.ServerInfo.ServerType.OTHER))));
        context.waitTicks(5);
        context.getInput().typeChars("hypixel.net");
        context.waitTicks(80);
        context.takeScreenshot("18-direct-connect");
        context.runOnClient(client -> client.setScreen(new net.minecraft.client.gui.screen.TitleScreen()));
        context.waitTicks(10);
    }
}
