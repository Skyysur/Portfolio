package com.portfolio.particleshow;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ParticleShowManager {
    private static final int MIN_TICKS = 15 * 20;
    private static final int MAX_TICKS = 20 * 20;

    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> running = new HashMap<>();

    public ParticleShowManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void start(Player player, ShowType type) {
        stop(player.getUniqueId());
        int totalTicks = MIN_TICKS + (int) (Math.random() * (MAX_TICKS - MIN_TICKS + 1));

        BukkitTask task = new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    running.remove(player.getUniqueId());
                    return;
                }

                Location center = player.getLocation().clone().add(0, 1.2, 0);
                render(type, center, tick, totalTicks);
                tick++;

                if (tick >= totalTicks) {
                    finale(center.getWorld(), center);
                    cancel();
                    running.remove(player.getUniqueId());
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        running.put(player.getUniqueId(), task);
    }

    public void stop(UUID uuid) {
        BukkitTask task = running.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    public void stopAll() {
        running.values().forEach(BukkitTask::cancel);
        running.clear();
    }

    private void render(ShowType type, Location c, int tick, int totalTicks) {
        switch (type) {
            case VORTEX -> vortex(c, tick);
            case HELIX -> helix(c, tick);
            case SUPERNOVA -> supernova(c, tick, totalTicks);
            case GALAXY -> galaxy(c, tick);
            case PHOENIX -> phoenix(c, tick);
            case QUANTUM -> quantum(c, tick);
            case RIFT -> rift(c, tick);
            case CATHEDRAL -> cathedral(c, tick);
        }
    }

    private void vortex(Location c, int tick) {
        World w = c.getWorld();
        double y = (tick % 80) * 0.05;
        for (int i = 0; i < 72; i++) {
            double a = i * 0.25 + tick * 0.28;
            double r = 0.6 + (i % 6) * 0.18;
            Location p = c.clone().add(Math.cos(a) * r, y % 4, Math.sin(a) * r);
            w.spawnParticle(Particle.DUST, p, 1, new Particle.DustOptions(Color.fromRGB(150, 20 + (i * 3) % 200, 255), 1.2f));
        }
        if (tick % 8 == 0) {
            w.playSound(c, Sound.BLOCK_BEACON_AMBIENT, 0.5f, 1.6f);
        }
    }

    private void helix(Location c, int tick) {
        World w = c.getWorld();
        double phase = tick * 0.24;
        for (int i = 0; i < 80; i++) {
            double y = (i * 0.045 + tick * 0.03) % 3.8;
            double a = i * 0.4 + phase;
            Location p1 = c.clone().add(Math.cos(a) * 1.4, y, Math.sin(a) * 1.4);
            Location p2 = c.clone().add(Math.cos(a + Math.PI) * 1.4, y, Math.sin(a + Math.PI) * 1.4);
            w.spawnParticle(Particle.END_ROD, p1, 1, 0, 0, 0, 0);
            w.spawnParticle(Particle.SONIC_BOOM, p2, 0, 0, 0, 0, 0);
            w.spawnParticle(Particle.WITCH, c.clone().add(0, y, 0), 1, 0.08, 0.03, 0.08, 0.005);
        }
        if (tick % 10 == 0) {
            w.playSound(c, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.9f, 1.8f);
        }
    }

    private void supernova(Location c, int tick, int totalTicks) {
        World w = c.getWorld();
        double progress = tick / (double) totalTicks;
        double r = 0.5 + progress * 5.0;
        for (int i = 0; i < 120; i++) {
            double a = (Math.PI * 2 / 120) * i + tick * 0.08;
            double y = Math.sin(a * 3 + tick * 0.2) * 0.5;
            Location p = c.clone().add(Math.cos(a) * r, y, Math.sin(a) * r);
            w.spawnParticle(Particle.FIREWORK, p, 1, 0.01, 0.01, 0.01, 0.02);
            w.spawnParticle(Particle.DUST, p, 1, new Particle.DustOptions(Color.fromRGB(255, 100 + (i % 120), 30), 1.0f));
        }
        if (tick % 6 == 0) {
            w.playSound(c, Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 0.8f, 1.0f + (float) progress);
        }
    }

    private void galaxy(Location c, int tick) {
        World w = c.getWorld();
        for (int arm = 0; arm < 4; arm++) {
            for (int i = 0; i < 55; i++) {
                double t = i / 8.5 + tick * 0.09;
                double r = 0.4 + i * 0.07;
                double a = t + arm * (Math.PI / 2.0);
                Location p = c.clone().add(Math.cos(a) * r, Math.sin(t * 1.8) * 0.6 + 1, Math.sin(a) * r);
                w.spawnParticle(Particle.ENCHANT, p, 1, 0, 0, 0, 0);
                w.spawnParticle(Particle.GLOW, p, 1, 0, 0, 0, 0.005);
            }
        }
        if (tick % 12 == 0) {
            w.playSound(c, Sound.BLOCK_RESPAWN_ANCHOR_AMBIENT, 0.7f, 0.75f);
        }
    }

    private void phoenix(Location c, int tick) {
        World w = c.getWorld();
        double flap = Math.sin(tick * 0.35) * 1.3;
        for (int i = -28; i <= 28; i++) {
            double x = i * 0.07;
            double wing = Math.pow(Math.abs(x), 1.4) * 0.9;
            Location left = c.clone().add(-0.5 + x, 1.5 - wing + flap * (1 - Math.abs(x) / 2.5), 0.0 + x * 0.3);
            Location right = c.clone().add(0.5 - x, 1.5 - wing + flap * (1 - Math.abs(x) / 2.5), 0.0 + x * 0.3);
            w.spawnParticle(Particle.FLAME, left, 1, 0.02, 0.02, 0.02, 0.003);
            w.spawnParticle(Particle.SOUL_FIRE_FLAME, right, 1, 0.02, 0.02, 0.02, 0.002);
        }
        w.spawnParticle(Particle.LAVA, c.clone().add(0, 1.1, 0), 4, 0.3, 0.1, 0.3, 0.0);
        if (tick % 14 == 0) {
            w.playSound(c, Sound.ENTITY_BLAZE_SHOOT, 0.9f, 0.6f + (float) Math.random() * 0.6f);
        }
    }

    private void quantum(Location c, int tick) {
        World w = c.getWorld();
        for (int i = 0; i < 50; i++) {
            double phi = i * 2.39996323 + tick * 0.15;
            double theta = (i * 0.13 + tick * 0.05) % Math.PI;
            double r = 1.3 + Math.sin(tick * 0.06 + i * 0.2) * 0.7;
            double x = r * Math.sin(theta) * Math.cos(phi);
            double y = r * Math.cos(theta);
            double z = r * Math.sin(theta) * Math.sin(phi);
            Location p = c.clone().add(x, y + 1.2, z);
            w.spawnParticle(Particle.ELECTRIC_SPARK, p, 1, 0, 0, 0, 0.02);
            w.spawnParticle(Particle.PORTAL, p, 1, 0, 0, 0, 0.02);
        }
        if (tick % 9 == 0) {
            w.playSound(c, Sound.BLOCK_BEACON_POWER_SELECT, 0.8f, 1.9f);
        }
    }

    private void rift(Location c, int tick) {
        World w = c.getWorld();
        double wobble = Math.sin(tick * 0.2) * 0.4;
        for (int i = 0; i < 100; i++) {
            double a = (Math.PI * 2 / 100) * i;
            double x = Math.cos(a) * (2.2 + wobble * Math.sin(a * 3));
            double y = Math.sin(a * 2 + tick * 0.15) * 1.6;
            Location p = c.clone().add(x, y + 1.6, Math.sin(a) * 0.5);
            w.spawnParticle(Particle.DRAGON_BREATH, p, 1, 0.01, 0.02, 0.01, 0.01);
            if (i % 5 == 0) {
                w.spawnParticle(Particle.SCULK_SOUL, p, 1, 0, 0, 0, 0.0);
            }
        }
        if (tick % 7 == 0) {
            w.playSound(c, Sound.ENTITY_ENDERMAN_TELEPORT, 0.6f, 0.5f);
        }
    }

    private void cathedral(Location c, int tick) {
        World w = c.getWorld();
        for (int ring = 0; ring < 5; ring++) {
            double y = 0.5 + ring * 0.7;
            double radius = 0.8 + ring * 0.5;
            for (int i = 0; i < 36; i++) {
                double a = i * (Math.PI * 2 / 36) + tick * 0.04 * (ring + 1);
                Location p = c.clone().add(Math.cos(a) * radius, y, Math.sin(a) * radius);
                w.spawnParticle(Particle.HAPPY_VILLAGER, p, 1, 0, 0, 0, 0);
                if (i % 9 == 0) {
                    Vector toCenter = c.toVector().subtract(p.toVector()).normalize().multiply(0.06);
                    w.spawnParticle(Particle.TOTEM_OF_UNDYING, p, 0, toCenter.getX(), toCenter.getY(), toCenter.getZ(), 1);
                }
            }
        }
        if (tick % 20 == 0) {
            w.playSound(c, Sound.BLOCK_BELL_RESONATE, 0.9f, 1.0f);
        }
    }

    private void finale(World w, Location c) {
        w.spawnParticle(Particle.FIREWORK, c.clone().add(0, 2, 0), 150, 2.2, 1.4, 2.2, 0.15);
        w.spawnParticle(Particle.TOTEM_OF_UNDYING, c.clone().add(0, 1.5, 0), 60, 1.5, 1.0, 1.5, 0.05);
        w.playSound(c, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE_FAR, 1.0f, 1.2f);
        w.playSound(c, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.35f, 1.7f);
    }
}
