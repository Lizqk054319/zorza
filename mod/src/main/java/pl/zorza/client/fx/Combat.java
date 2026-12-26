package pl.zorza.client.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import pl.zorza.client.Modules;
import pl.zorza.client.ZorzaClient;

/** Śledzi walkę: w kogo bijesz, czy cios zadał obrażenia i czy cel zginął. Inne moduły tylko to czytają. */
public final class Combat {
    private Combat() {}

    // ostatni atakowany (do wykrycia zabójstwa)
    private static LivingEntity last;
    private static int lastTicks;
    private static Vec3d lastPos = Vec3d.ZERO;
    private static float lastYaw;
    // cios czekający na potwierdzenie (serwer odsyła "zraniony")
    private static LivingEntity pending;
    private static long pendingAt;
    private static int pendingHurt, dmgAge;
    private static float pendingHp;
    private static boolean pendingCrit, dmgWait;
    // cel do Target HUD
    private static LivingEntity target;
    private static long seenAt, fightAt;

    public static long hitAt, killAt;

    public static void onAttack(LivingEntity e) {
        long now = System.currentTimeMillis();
        pending = e;
        pendingAt = now;
        pendingHurt = e.hurtTime;
        pendingHp = e.getHealth();
        pendingCrit = crit();
        dmgWait = true;
        dmgAge = 0;
        last = e;
        lastTicks = 0;
        remember(e);
        if (e instanceof PlayerEntity) {
            target = e;
            seenAt = fightAt = now;
        }
    }

    private static void remember(LivingEntity e) {
        lastPos = new Vec3d(e.getX(), e.getY(), e.getZ());
        lastYaw = e.getYaw();
    }

    private static boolean crit() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && p.getAttackCooldownProgress(0.5f) > 0.9f && p.fallDistance > 0 && !p.isOnGround() && !p.isClimbing()
                && !p.isTouchingWater() && !p.hasStatusEffect(StatusEffects.BLINDNESS) && !p.hasVehicle() && !p.isSprinting();
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            last = pending = target = null;
            return;
        }
        long now = System.currentTimeMillis();
        if (pending != null) {
            // liczba obrażeń: o ile spadło życie po ciosie
            if (dmgWait) {
                float hp = pending.getHealth();
                if (hp < pendingHp - 0.05f) {
                    HitFx.number(pending, pendingHp - hp, pendingCrit);
                    dmgWait = false;
                } else if (++dmgAge > 8) dmgWait = false;
            }
            if (pendingAt > 0) {
                if (pending.hurtTime > pendingHurt) {
                    confirmed(mc, pending, now);
                    pendingAt = 0;
                } else pendingHurt = pending.hurtTime;
                if (now - pendingAt > 600) pendingAt = 0;
            }
            if (!dmgWait && pendingAt == 0) pending = null;
        }
        if (last != null) {
            if (last.isDead() || last.getHealth() <= 0) {
                kill(last, now);
                last = null;
            } else if (last.isRemoved() || ++lastTicks > 100) last = null;
            else remember(last);
        }
        if (mc.crosshairTarget instanceof EntityHitResult hr && hr.getEntity() instanceof PlayerEntity p && p != mc.player) {
            if (p != target) fightAt = 0;
            target = p;
            seenAt = now;
        }
    }

    private static void confirmed(MinecraftClient mc, LivingEntity e, long now) {
        hitAt = now;
        ZorzaClient.combo = now - ZorzaClient.lastHitTime > 3000 ? 1 : ZorzaClient.combo + 1;
        ZorzaClient.lastHitTime = now;
        HitFx.shapes(e);
        var hp = Modules.HIT_PARTICLES;
        if (hp.enabled) particles(mc, e);
    }

    private static void particles(MinecraftClient mc, Entity e) {
        String t = Modules.HIT_PARTICLES.type.value;
        for (int i = 0; i < (int) Modules.HIT_PARTICLES.amount.value; i++) {
            if (!t.equals("Magic")) mc.particleManager.addEmitter(e, ParticleTypes.CRIT, 2);
            if (!t.equals("Critical")) mc.particleManager.addEmitter(e, ParticleTypes.ENCHANTED_HIT, 2);
        }
    }

    private static void kill(LivingEntity e, long now) {
        killAt = now;
        var k = Modules.KILL_EFFECT;
        if (e instanceof PlayerEntity || k.mobs.value)
            KillEffects.spawn(lastPos, lastYaw, e instanceof AbstractClientPlayerEntity p ? pl.zorza.client.compat.Gfx.skin(p) : null);
    }

    /** Przeciwnik: ten, na którego patrzysz (2,5 s) albo z którym walczysz (10 s). */
    public static LivingEntity target() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (target == null || mc.player == null || target.isRemoved() || mc.world == null || mc.world.getEntityById(target.getId()) != target) return null;
        long now = System.currentTimeMillis();
        return now - seenAt <= 2500 || (now - fightAt <= 10000 && target.squaredDistanceTo(mc.player) < 4096) ? target : null;
    }

    /** Pokaz (testy i zrzuty ekranu): udaje trafienie i zabójstwo wskazanej istoty. */
    public static void demo(LivingEntity e, float dmg, boolean kill) {
        long now = System.currentTimeMillis();
        MinecraftClient mc = MinecraftClient.getInstance();
        remember(e);
        confirmed(mc, e, now);
        HitFx.number(e, dmg, true);
        if (kill) kill(e, now);
    }
}
