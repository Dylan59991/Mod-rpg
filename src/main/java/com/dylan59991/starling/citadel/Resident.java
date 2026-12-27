package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.citadel.Citadel.*;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Resident extends PathfinderMob {
  public final int role;
  private final ServerBossEvent bar;
  private final Set<UUID> party = new HashSet<>();
  private float pool = 100;
  private int challenge, room = 1, phase;
  public boolean wave;

  public Resident(EntityType<? extends Resident> type, Level level, int role) {
    super(type, level);
    this.role = role;
    var name = tr(role < 0 ? "npc" + (-role) : "boss" + role);
    setCustomName(name);
    setCustomNameVisible(role < 0);
    setPersistenceRequired();
    bar =
        role > 0 && role <= 14
            ? new ServerBossEvent(
                name, BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10)
            : null;
    goalSelector.addGoal(0, new LookAtPlayerGoal(this, Player.class, 8));
    if (role > 0) {
      goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    } else setInvulnerable(true);
  }

  static AttributeSupplier.Builder stats() {
    return Mob.createMobAttributes()
        .add(Attributes.ATTACK_DAMAGE, 5)
        .add(Attributes.MOVEMENT_SPEED, .26)
        .add(Attributes.FOLLOW_RANGE, 36)
        .add(Attributes.KNOCKBACK_RESISTANCE, .75);
  }

  public static Resident spawn(
      ServerLevel level,
      int role,
      int room,
      int x,
      int y,
      int z,
      int difficulty,
      List<ServerPlayer> players) {
    var mob = Residents.TYPES.get(role < 0 ? -role - 1 : 11 + role).create(level);
    if (mob == null) return null;
    mob.moveTo(x + .5, y, z + .5, 0, 0);
    mob.room = room;
    mob.challenge = difficulty;
    if (role > 0) {
      players.forEach(p -> mob.party.add(p.getUUID()));
      mob.pool =
          (float)
              ((role <= 14 ? HEALTH.get(role - 1).get() : 32 + role)
                  * (1 + .45 * difficulty)
                  * (1 + Math.max(0, players.size() - 1) * .52));
      mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.min(1000, mob.pool));
      mob.setHealth(mob.getMaxHealth());
      mob.getAttribute(Attributes.ATTACK_DAMAGE)
          .setBaseValue(
              (role <= 6 ? 8 : role <= 14 ? 6 : 4) * (1 + .24 * difficulty) * DAMAGE.get());
    }
    if (!level.addFreshEntity(mob)) return null;
    level.sendParticles(ParticleTypes.REVERSE_PORTAL, x + .5, y + 1, z + .5, 30, .6, 1, .6, .03);
    return mob;
  }

  public void remove(RemovalReason reason) {
    if (bar != null) bar.removeAllPlayers();
    super.remove(reason);
  }

  public boolean isPushable() {
    return role > 0;
  }

  public boolean canChangeDimensions() {
    return false;
  }

  public boolean canAttack(LivingEntity e) {
    return role > 0 && e instanceof Player && party.contains(e.getUUID()) && super.canAttack(e);
  }

  protected InteractionResult mobInteract(Player p, InteractionHand hand) {
    if (role >= 0) return InteractionResult.PASS;
    if (p instanceof ServerPlayer sp && hand == InteractionHand.MAIN_HAND)
      Adventure.meet(sp, -role);
    return InteractionResult.sidedSuccess(level().isClientSide);
  }

  public boolean hurt(DamageSource source, float amount) {
    if (role < 0
        || !(source.getEntity() instanceof ServerPlayer sp)
        || !party.contains(sp.getUUID())
        || distanceToSqr(sp) > 48 * 48
        || !inRoom(sp)) return false;
    // Vanilla caps max health at 1024. Project the configured effective pool onto the actual
    // attribute.
    return super.hurt(source, amount * getMaxHealth() / pool);
  }

  private boolean inRoom(Entity e) {
    var p = e.blockPosition();
    return Atlas.room(room).contains(p.getX(), p.getY(), p.getZ());
  }

  public void startSeenByPlayer(ServerPlayer p) {
    super.startSeenByPlayer(p);
    if (bar != null && isAlive() && party.contains(p.getUUID()) && inRoom(p)) bar.addPlayer(p);
  }

  public void stopSeenByPlayer(ServerPlayer p) {
    super.stopSeenByPlayer(p);
    if (bar != null) bar.removePlayer(p);
  }

  public void tick() {
    super.tick();
    if (role <= 0 || !(level() instanceof ServerLevel world) || tickCount % 10 != 0 || !isAlive())
      return;
    var r = Atlas.room(room);
    if (!inRoom(this)) teleportTo(r.x() + .5, r.y() + 1, r.z() - 9);
    if (tickCount % 100 == 0
        && world.players().stream()
            .noneMatch(p -> party.contains(p.getUUID()) && inRoom(p) && p.isAlive())) {
      discard();
      return;
    }
    if (bar == null) return;
    for (var p : world.players())
      if (party.contains(p.getUUID())) {
        if (inRoom(p)) bar.addPlayer(p);
        else bar.removePlayer(p);
      }
    float ratio = getHealth() / getMaxHealth();
    int stages = role == 6 ? 5 : 3;
    int next = Math.min(stages, 1 + (int) ((1 - ratio) * stages));
    if (next != phase) {
      phase = next;
      world.sendParticles(
          ParticleTypes.DRAGON_BREATH, getX(), getY() + 1, getZ(), 50, 1, 1, 1, .12);
      playSound(SoundEvents.WITHER_AMBIENT, .5f, .65f);
      if (phase > 1) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, phase - 1));
    }
    bar.setProgress(Math.max(0, ratio));
    bar.setName(
        tr("boss" + role)
            .append(
                "   "
                    + (int) Math.ceil(pool * ratio)
                    + " / "
                    + (int) Math.ceil(pool)
                    + "   ◆ "
                    + phase));
    int frequency = Math.max(4, 12 - phase - challenge);
    if (tickCount / 10 % frequency != 0) return;
    for (var p : world.players())
      if (party.contains(p.getUUID()) && inRoom(p) && !p.isCreative() && !p.isSpectator()) {
        int skill = role == 6 ? phase - 1 : (role + phase + tickCount / 10 / frequency) % 5;
        switch (skill) {
          case 0 -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 1));
          case 1 -> p.push((getX() - p.getX()) * .08, .35, (getZ() - p.getZ()) * .08);
          case 2 -> Adventure.corrupt(p, 4 + challenge);
          case 3 -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 65));
          case 4 -> p.addEffect(new MobEffectInstance(MobEffects.WITHER, 65, 1));
        }
        if (distanceToSqr(p) < 81 || challenge >= 2)
          p.hurt(damageSources().indirectMagic(this, this), 2 + phase);
        world.sendParticles(
            ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 16, .4, .6, .4, .4);
      }
  }

  public void die(DamageSource source) {
    if (isAlive() || dead) return;
    super.die(source);
    if (bar != null) bar.removeAllPlayers();
    if (level() instanceof ServerLevel world && role > 0) {
      for (var p : world.players())
        if (party.contains(p.getUUID()) && inRoom(p) && p.isAlive() && !p.isSpectator())
          Adventure.victory(p, role, challenge, wave);
      world.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 55, 1, 1, 1, .05);
    }
  }

  protected SoundEvent getHurtSound(DamageSource s) {
    return SoundEvents.ENDERMAN_HURT;
  }

  protected SoundEvent getDeathSound() {
    return SoundEvents.WITHER_SKELETON_DEATH;
  }

  public void addAdditionalSaveData(CompoundTag n) {
    super.addAdditionalSaveData(n);
    n.putInt("room", room);
    n.putInt("difficulty", challenge);
    n.putFloat("pool", pool);
    n.putBoolean("wave", wave);
    n.putString("party", String.join(",", party.stream().map(UUID::toString).toList()));
  }

  public void readAdditionalSaveData(CompoundTag n) {
    super.readAdditionalSaveData(n);
    room = n.getInt("room");
    challenge = n.getInt("difficulty");
    pool = Math.max(1, n.getFloat("pool"));
    wave = n.getBoolean("wave");
    for (String id : n.getString("party").split(","))
      if (!id.isBlank()) party.add(UUID.fromString(id));
    if (room < 1 || room > 15) room = 1;
  }
}
