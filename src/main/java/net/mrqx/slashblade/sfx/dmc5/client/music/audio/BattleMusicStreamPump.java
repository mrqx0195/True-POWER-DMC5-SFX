package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.mrqx.slashblade.sfx.dmc5.mixin.client.AccessorSoundEngine;
import net.mrqx.slashblade.sfx.dmc5.mixin.client.AccessorSoundManager;

import javax.annotation.Nullable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Real-time wall-clock pump for {@link BattleMusicAudioStream}.
 * <p>
 * Minecraft normally only calls {@link Channel#updateStream()} from {@code SoundEngine.tick()},
 * which slows down whenever {@code /tick rate} is reduced below 20 TPS (e.g. {@code /tick rate 1..5}).
 * Because battle music uses low-latency 4 x 80ms (~320ms) OpenAL buffers, relying on game ticks
 * causes OpenAL buffer underruns ({@code AL_STOPPED}) and premature channel release.
 * This pump dispatches {@link Channel#updateStream()} onto Minecraft's own sound executor thread
 * on a wall-clock ~35ms cadence while playback is active and unpaused.
 */
public final class BattleMusicStreamPump {
    public static final BattleMusicStreamPump INSTANCE = new BattleMusicStreamPump();
    
    private static final long PUMP_INTERVAL_MS = 35L;
    private static final long PUMP_INTERVAL_NS = PUMP_INTERVAL_MS * 1_000_000L;
    
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "TruePower-BattleMusic-Pump");
        thread.setDaemon(true);
        return thread;
    });
    
    private final AtomicLong lastPumpNs = new AtomicLong(0L);
    private volatile boolean gamePaused = false;
    @Nullable
    private volatile ActiveTarget activeTarget;
    @Nullable
    private ScheduledFuture<?> scheduledTask;
    
    public synchronized void attach(Minecraft mc, BattleMusicSoundInstance sound) {
        this.clear();
        this.gamePaused = mc.isPaused();
        ChannelAccess.ChannelHandle handle = lookupChannelHandle(mc, sound);
        if (handle == null) {
            return;
        }
        this.activeTarget = new ActiveTarget(sound, sound.getAudioStream(), handle);
        this.lastPumpNs.set(System.nanoTime());
        this.scheduledTask = this.scheduler.scheduleWithFixedDelay(
            this::pumpFromScheduler,
            PUMP_INTERVAL_MS,
            PUMP_INTERVAL_MS,
            TimeUnit.MILLISECONDS
        );
    }
    
    public void onRenderFrame(Minecraft mc, @Nullable BattleMusicSoundInstance expectedSound) {
        boolean paused = mc.isPaused();
        this.gamePaused = paused;
        if ((expectedSound == null) || expectedSound.isStopped() || expectedSound.getAudioStream().isFinished()) {
            if (this.activeTarget != null) {
                this.clear();
            }
            return;
        }
        ActiveTarget target = this.activeTarget;
        if ((target == null) || (target.sound() != expectedSound)) {
            this.attach(mc, expectedSound);
            target = this.activeTarget;
        }
        if (!paused && (target != null)) {
            this.pumpIfDue(target);
        }
    }
    
    public synchronized void clear() {
        this.activeTarget = null;
        if (this.scheduledTask != null) {
            this.scheduledTask.cancel(false);
            this.scheduledTask = null;
        }
    }
    
    private void pumpFromScheduler() {
        if (this.gamePaused) {
            return;
        }
        ActiveTarget target = this.activeTarget;
        if (target == null) {
            return;
        }
        if (target.stream().isFinished() || target.handle().isStopped()) {
            return;
        }
        this.pumpIfDue(target);
    }
    
    private void pumpIfDue(ActiveTarget target) {
        if (target.stream().isFinished() || target.handle().isStopped()) {
            return;
        }
        long now = System.nanoTime();
        long prev = this.lastPumpNs.get();
        if ((now - prev) < PUMP_INTERVAL_NS) {
            return;
        }
        if (!this.lastPumpNs.compareAndSet(prev, now)) {
            return;
        }
        BattleMusicAudioStream stream = target.stream();
        if (!stream.tryBeginPump(now)) {
            return;
        }
        target.handle().execute(channel -> {
            try {
                if (!this.gamePaused) {
                    channel.updateStream();
                }
            } finally {
                stream.endPump();
            }
        });
    }
    
    @Nullable
    private static ChannelAccess.ChannelHandle lookupChannelHandle(Minecraft mc, BattleMusicSoundInstance sound) {
        SoundEngine soundEngine = ((AccessorSoundManager) mc.getSoundManager()).truePowerDmc5Sfx$getSoundEngine();
        if ((soundEngine == null) || !((AccessorSoundEngine) soundEngine).truePowerDmc5Sfx$isLoaded()) {
            return null;
        }
        return ((AccessorSoundEngine) soundEngine).truePowerDmc5Sfx$getInstanceToChannel().get(sound);
    }
    
    private record ActiveTarget(
        BattleMusicSoundInstance sound,
        BattleMusicAudioStream stream,
        ChannelAccess.ChannelHandle handle
    ) {
    }
}
