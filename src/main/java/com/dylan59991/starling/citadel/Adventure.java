package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.citadel.Atlas.*;
import static com.dylan59991.starling.citadel.Citadel.*;

import com.dylan59991.starling.battlepass.*;
import com.dylan59991.starling.battlepass.core.Rules;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;

public final class Adventure {
  public static long now() {
    return BattleData.now();
  }

  static Ledger data(ServerPlayer p) {
    return Ledger.get(p.getServer());
  }

  static Journey state(ServerPlayer p) {
    return Ledger.player(p);
  }

  static boolean inside(ServerPlayer p) {
    return p.level().dimension().equals(VOID);
  }

  static int zone(ServerPlayer p) {
    var pos = p.blockPosition();
    return inside(p) ? here(pos.getX(), pos.getY(), pos.getZ()) : 0;
  }

  static void message(ServerPlayer p, String id) {
    VoidWire.notice(p, id);
    p.displayClientMessage(tr(id), true);
  }

  static void signal(ServerPlayer p, String key) {
    Gameplay.signal(p, "citadel", key, 1);
  }

  static void rep(ServerPlayer p, int n) {
    var j = state(p);
    j.reputation = Math.min(10000000, j.reputation + n);
    signal(p, "reputation");
    data(p).setDirty();
  }

  static void corrupt(ServerPlayer p, int n) {
    var j = state(p);
    if (n > 0 && j.possessedUntil > now()) return;
    if (n > 0
        && (p.getOffhandItem().is(item(26)) || p.getItemBySlot(EquipmentSlot.CHEST).is(item(15))))
      n = (n + 1) / 2;
    int old = j.corruption;
    j.corrupt(n);
    if (j.corruption < old) signal(p, "purify");
    if (n > 0 && old / 20 != j.corruption / 20)
      p.sendSystemMessage(tr("corruption").append(" " + j.corruption + " %"));
    if (j.corruption == 100) {
      j.possessedUntil = now() + 6;
      effect(p, MobEffects.MOVEMENT_SLOWDOWN, 100, 4);
      effect(p, MobEffects.WEAKNESS, 100, 3);
    }
    data(p).setDirty();
  }

  static void effect(ServerPlayer p, MobEffect e, int time, int strength) {
    p.addEffect(new MobEffectInstance(e, time, strength, true, false));
  }

  public static void received(ServerPlayer p, Item item) {
    int n = items.indexOf(item) + 1;
    if (n > 0 && state(p).items.add(n)) {
      data(p).setDirty();
      signal(p, "collection");
      if (n >= 19 && n <= 24) signal(p, "relic");
    }
  }

  static boolean has(ServerPlayer p, int n) {
    return p.getInventory().countItem(item(n)) > 0;
  }

  static boolean take(ServerPlayer p, int n, int count) {
    var inv = p.getInventory();
    if (inv.countItem(item(n)) < count) return false;
    int left = count;
    for (int k = 0; k < inv.getContainerSize() && left > 0; k++) {
      var stack = inv.getItem(k);
      if (stack.is(item(n))) {
        int moved = Math.min(stack.getCount(), left);
        stack.shrink(moved);
        left -= moved;
      }
    }
    inv.setChanged();
    return left == 0;
  }

  static boolean give(ServerPlayer p, int n, int count) {
    var d = BattleData.get(p);
    var mail = d.account(p).mail;
    if (mail.size() >= 8192) {
      message(p, "full");
      return false;
    }
    mail.add(new Rules.Prize("item", "starling:" + ITEMS.get(n - 1), count));
    d.setDirty();
    d.deliver(p);
    return true;
  }

  static boolean ready(Journey j, String k) {
    return now() >= j.clocks.getOrDefault(k, 0L);
  }

  static void timer(ServerPlayer p, String k, int seconds) {
    state(p).clocks.put(k, now() + seconds);
    data(p).setDirty();
  }

  static void enter(ServerPlayer p, boolean op) {
    var j = state(p);
    if (inside(p)) {
      leave(p);
      return;
    }
    ServerLevel target = p.getServer().getLevel(VOID);
    if (target == null) {
      message(p, "missing");
      return;
    }
    if (!op
        && (!has(p, 40)
            || p.experienceLevel < ACCESS.get()
            || !ready(j, "travel")
            || target.players().size() >= CAP.get())) {
      message(p, "access");
      return;
    }
    j.origin = p.level().dimension().location().toString();
    j.x = p.getX();
    j.y = p.getY();
    j.z = p.getZ();
    if (j.started == 0) j.started = now();
    j.entered = true;
    j.attuned = true;
    travel(p, j.checkpoint);
    if (!j.reduced) play(p, 0);
  }

  static void play(ServerPlayer p, int id) {
    p.playNotifySound(sounds.get(id), id == 2 ? SoundSource.PLAYERS : SoundSource.MUSIC, .6f, 1);
  }

  static void leave(ServerPlayer p) {
    if (!inside(p)) return;
    var j = state(p);
    var key = ResourceLocation.tryParse(j.origin);
    var world =
        key == null ? null : p.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, key));
    if (world == null || world.dimension().equals(VOID)) {
      world = p.getServer().overworld();
      var pos = world.getSharedSpawnPos();
      j.x = pos.getX() + .5;
      j.y = pos.getY() + 1;
      j.z = pos.getZ() + .5;
    }
    teleport(p, world, j.x, j.y, j.z);
  }

  private static void teleport(ServerPlayer p, ServerLevel world, double x, double y, double z) {
    p.stopRiding();
    p.teleportTo(world, x, y, z, 180, 0);
    p.fallDistance = 0;
    timer(p, "travel", COOLDOWN.get());
    effect(p, MobEffects.DAMAGE_RESISTANCE, 50, 2);
  }

  static void travel(ServerPlayer p, int id) {
    var j = state(p);
    if (!j.allowed(id)) {
      message(p, "locked");
      return;
    }
    var r = room(id);
    var world = p.getServer().getLevel(VOID);
    if (world == null) {
      message(p, "missing");
      return;
    }
    teleport(p, world, r.x() + .5, r.y() + 1, r.z() + .5);
    discover(p, id);
    ensureNpcs(world, id);
  }

  static void discover(ServerPlayer p, int id) {
    if (state(p).zones.add(id)) {
      rep(p, 15);
      signal(p, "zone");
      p.sendSystemMessage(tr("zone" + id));
    }
  }

  static void secret(ServerPlayer p, int id) {
    var j = state(p);
    if (id < 1
        || id > 25
        || zone(p) != (id - 1) % 15 + 1
        || !j.met.contains(1)
        || !ready(j, "travel")) return;
    boolean known = j.rooms.contains(id);
    boolean unlocked =
        known
            || switch (id % 5) {
              case 0 -> j.bosses.contains(id / 5);
              case 1 -> has(p, 41);
              case 2 -> j.rank() >= id / 8;
              case 3 -> j.quests.contains(1);
              default -> j.clocks.getOrDefault("rune", 0L) > now();
            };
    if (!unlocked) {
      message(p, "hint" + id % 5);
      return;
    }
    var r = HIDDEN.get(id - 1);
    teleport(p, p.serverLevel(), r.x() + .5, r.y() + 1, r.z() + .5);
    if (j.rooms.add(id)) {
      rep(p, 30);
      signal(p, "secret");
      p.sendSystemMessage(tr("hidden" + id));
    }
  }

  static int hidden(ServerPlayer p) {
    if (inside(p))
      for (var r : HIDDEN)
        if (r.contains(p.getBlockX(), p.getBlockY(), p.getBlockZ())) return r.id();
    return 0;
  }

  static void chest(ServerPlayer p, boolean rare) {
    int id = rare ? hidden(p) : zone(p);
    var j = state(p);
    String k = (rare ? "hidden" : "chest") + id;
    if (id == 0 || rare && !j.rooms.contains(id) || !rare && !j.allowed(id)) return;
    if (!ready(j, k)) {
      message(p, "wait");
      return;
    }
    if (give(
        p,
        rare ? new int[] {19, 20, 25, 26, 27, 28, 29, 39, 41, 42, 49, 50}[id % 12] : 30,
        rare ? 1 : 4)) {
      timer(p, k, event(p, 4) ? 900 : 43200);
      play(p, 2);
    }
  }

  static boolean nearPad(ServerPlayer p) {
    if (!inside(p)) return false;
    int id = zone(p);
    if (id > 0) {
      var r = room(id);
      return p.distanceToSqr(r.x() + .5, r.y() + 1, r.z() + .5) < 100;
    }
    return hidden(p) > 0;
  }

  static void ensureNpcs(ServerLevel level, int zone) {
    var r = room(zone);
    for (int i = 1; i <= 12; i++)
      if (NPC_ROOM[i - 1] == zone) {
        int x = r.x() + (i == 2 ? -6 : i == 4 ? 6 : 0), z = r.z() - 4;
        if (!level.hasChunkAt(new BlockPos(x, r.y(), z))) continue;
        int role = -i;
        if (level
            .getEntitiesOfClass(
                Resident.class,
                new AABB(x - 4, r.y(), z - 4, x + 4, r.y() + 5, z + 4),
                e -> e.role == role)
            .isEmpty()) Resident.spawn(level, role, zone, x, r.y() + 1, z, 0, List.of());
      }
  }

  static boolean near(ServerPlayer p, int npc) {
    return npc >= 1
        && npc <= 12
        && zone(p) == NPC_ROOM[npc - 1]
        && !p.serverLevel()
            .getEntitiesOfClass(
                Resident.class,
                p.getBoundingBox().inflate(6),
                e ->
                    e.role == -npc
                        && e.isAlive()
                        && e.distanceToSqr(p) <= 36
                        && p.hasLineOfSight(e))
            .isEmpty();
  }

  static void meet(ServerPlayer p, int npc) {
    if (!near(p, npc) || p.isSpectator()) return;
    var j = state(p);
    if (npc == 12 && !j.bosses.contains(5)) {
      message(p, "locked");
      return;
    }
    if (j.met.add(npc)) rep(p, 10);
    VoidWire.show(p, npc, 0);
  }

  static boolean task(Journey j, int n) {
    return switch (n) {
      case 1 -> j.met.contains(1);
      case 2 -> j.kills >= 3;
      case 3 -> j.rooms.size() >= 3;
      case 4 -> j.seals();
      case 5 -> j.bosses.contains(5);
      case 6 -> j.bosses.contains(6);
      case 7 -> j.items.size() >= 10;
      case 8 -> j.arena >= 3;
      default -> false;
    };
  }

  static boolean service(ServerPlayer p, int n, int option) {
    if (!near(p, n) || option < 1 || option > 8 || !state(p).met.contains(n)) return false;
    var j = state(p);
    ItemStack stack = p.getMainHandItem();
    int price = Math.max(1, PRICE.get() - j.rank() / 3);
    if (BattleData.get(p).account(p).mail.size() > 8189) return false;
    switch (n) {
      case 1 -> {
        if (option == 1 && ready(j, "travel")) travel(p, 2);
        else return false;
      }
      case 2, 7 -> {
        if (n == 7 && j.rank() < 1) return false;
        int pick = offer(n, option, now());
        if (pick == 0 || !take(p, 30, price + (n == 7 && !event(p, 3) ? 3 : 0))) return false;
        give(p, pick, 1);
      }
      case 3 -> {
        if (option == 1 && stack.isDamaged() && take(p, 30, price)) stack.setDamageValue(0);
        else if (option == 2 && take(p, 30, 4)) {
          give(p, 35, 1);
          signal(p, "forge");
        } else if (option == 3
            && stack.isDamageableItem()
            && stack.getEnchantmentLevel(Enchantments.UNBREAKING) < 5
            && take(p, 35, 1)) {
          VoidEnchantments.upgrade(stack, Enchantments.UNBREAKING);
          signal(p, "forge");
        } else if (option == 4 && has(p, 31) && has(p, 32)) {
          take(p, 31, 1);
          take(p, 32, 1);
          give(p, 33, 1);
          signal(p, "forge");
        } else return false;
      }
      case 4 -> {
        if (option == 1 && j.corruption > 0 && take(p, 30, 1)) corrupt(p, -50);
        else if (option == 2 && take(p, 30, price)) give(p, 44, 1);
        else return false;
      }
      case 5 -> {
        if (option == 7 || option == 8) {
          boolean daily = option == 7;
          long period = daily ? now() / 86400 : now() / 604800;
          String slot = daily ? "daily" : "weekly";
          if ((daily ? j.day != period || j.dailyKills < 5 : j.week != period || j.weeklyKills < 30)
              || j.clocks.getOrDefault(slot, -1L) == period) return false;
          j.clocks.put(slot, period);
        } else if (!task(j, option) || !j.quests.add(option)) return false;
        rep(p, 40);
        give(p, option == 1 ? 41 : option == 4 ? 42 : 30, 1);
        BattleData.get(p).awardCitadel(p, 500, 15);
      }
      case 6 -> {
        if (j.items.size() < option * 10 || option < 1 || option > 5 || !j.quests.add(100 + option))
          return false;
        give(p, option == 5 ? 50 : option + 10, 1);
        rep(p, 50);
      }
      case 8 -> {
        if (!ready(j, "study")) return false;
        timer(p, "study", 86400);
        rep(p, 20);
        give(p, 34, 1);
      }
      case 9 -> {
        return arena(p);
      }
      case 10 -> {
        var enchantment =
            switch (option) {
              case 1 -> Enchantments.MENDING;
              case 2 -> VoidEnchantments.EDGE;
              case 3 -> VoidEnchantments.WARD;
              default -> null;
            };
        if (enchantment == null
            || !stack.isDamageableItem()
            || !enchantment.canEnchant(stack)
            || stack.getEnchantmentLevel(enchantment) >= enchantment.getMaxLevel()
            || stack.getAllEnchantments().keySet().stream()
                .anyMatch(other -> other != enchantment && !other.isCompatibleWith(enchantment))
            || !take(p, option == 1 ? 34 : 33, 1)) return false;
        VoidEnchantments.upgrade(stack, enchantment);
      }
      case 11 -> {
        if (j.pet >= 3 || !take(p, 30, price * (j.pet + 1))) return false;
        j.pet++;
      }
      case 12 -> {
        if (!j.bosses.contains(5) || j.riddle || option != 4) return false;
        j.riddle = true;
        signal(p, "riddle");
        rep(p, 50);
      }
      default -> {
        return false;
      }
    }
    data(p).setDirty();
    play(p, 2);
    return true;
  }

  public static int offer(int npc, int choice, long time) {
    if (choice < 1 || choice > 3) return 0;
    return npc == 2
        ? new int[] {11, 12, 14}[choice - 1]
        : new int[] {25, 26, 27, 28, 29, 42}[(int) ((time / 21600 + choice) % 6)];
  }

  static boolean arena(ServerPlayer p) {
    var j = state(p);
    if (zone(p) != 12) return false;
    if (!enemies(p, 12).isEmpty()) return false;
    if (now() - j.arenaStart > 180 || j.waves >= 5) {
      j.waves = 0;
      j.arenaStart = now();
    }
    var r = room(12);
    j.waveRemaining = 0;
    for (int n = 0; n < j.waves + 2; n++) {
      var enemy =
          Resident.spawn(
              p.serverLevel(),
              15 + n % 4,
              12,
              r.x() + n * 2,
              r.y() + 1,
              r.z() - 11,
              j.difficulty,
              List.of(p));
      if (enemy != null) {
        enemy.wave = true;
        j.waveRemaining++;
      }
    }
    data(p).setDirty();
    return j.waveRemaining > 0;
  }

  static List<Resident> enemies(ServerPlayer p, int id) {
    var r = room(id);
    return p.serverLevel()
        .getEntitiesOfClass(
            Resident.class,
            new AABB(
                r.x() - r.w() / 2,
                r.y(),
                r.z() - r.d() / 2,
                r.x() + r.w() / 2,
                r.y() + r.h(),
                r.z() + r.d() / 2),
            e -> e.role > 0 && e.isAlive());
  }

  static boolean summon(ServerPlayer p, int n, boolean admin) {
    if (n < 1 || n > 14 || zone(p) != BOSS_ROOM[n - 1] || !nearPad(p)) return false;
    int id = zone(p);
    var r = room(id);
    var j = state(p);
    if (BattleData.get(p).account(p).mail.size() > 8188) return false;
    if (!admin && (!j.allowed(id) || !ready(j, "boss" + n) || n == 6 && !has(p, 42))) return false;
    if (enemies(p, id).stream().anyMatch(e -> e.role <= 14)) return false;
    var party =
        p.serverLevel().players().stream()
            .filter(
                a ->
                    a != p
                        && a.isAlive()
                        && !a.isSpectator()
                        && zone(a) == id
                        && state(a).allowed(id)
                        && state(a).difficulty == j.difficulty
                        && ready(state(a), "boss" + n))
            .limit(CAP.get() - 1)
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    party.add(p);
    if (Resident.spawn(p.serverLevel(), n, id, r.x(), r.y() + 1, r.z() - 12, j.difficulty, party)
        == null) return false;
    for (var a : party) play(a, 1);
    if (n == 6) {
      data(p).events.put("start7", now());
      data(p).setDirty();
    }
    return true;
  }

  static void victory(ServerPlayer p, int n, int challenge, boolean wave) {
    var j = state(p);
    j.kills++;
    if (j.day != now() / 86400) {
      j.day = now() / 86400;
      j.dailyKills = 0;
    }
    if (j.week != now() / 604800) {
      j.week = now() / 604800;
      j.weeklyKills = 0;
    }
    j.dailyKills++;
    j.weeklyKills++;
    for (int i = 1; i <= 7; i++)
      if (event(p, i) && (i != 6 || wave) && (i != 7 || n == 6))
        j.clocks.put("joined" + i, start(p, i));
    signal(p, "creature");
    if (wave && --j.waveRemaining == 0 && now() - j.arenaStart <= 180) {
      j.arena = Math.max(j.arena, ++j.waves);
      signal(p, "wave");
      give(p, 30, j.waves);
      rep(p, 15);
    }
    if (n > 14) {
      if (p.getRandom().nextInt(100) < Citadel.LOOT.get())
        give(p, 30 + p.getRandom().nextInt(6), 1);
      if (event(p, 1)) signal(p, "invasion");
      data(p).setDirty();
      return;
    }
    if (!ready(j, "boss" + n) || !j.allowed(BOSS_ROOM[n - 1])) return;
    if (BattleData.get(p).account(p).mail.size() > 8188) {
      message(p, "full");
      return;
    }
    j.victories.merge(n, 1, Integer::sum);
    j.bosses.add(n);
    timer(p, "boss" + n, RESPAWN.get());
    int reward = (int) Math.max(1, (1 + challenge + (j.corruption >= 80 ? 1 : 0)) * REWARD.get());
    give(p, Atlas.LOOT[n - 1], 1);
    give(p, 30, Math.min(64, 3 * reward));
    if (p.getRandom().nextInt(100) < Citadel.LOOT.get()) give(p, 1 + p.getRandom().nextInt(18), 1);
    if (n == 6) {
      if (j.finished == 0) {
        j.finished = now();
        j.cleanRun = j.deaths == 0;
        j.pureRun = j.peak <= 20;
      }
      j.highest = Math.max(j.highest, challenge + 1);
      signal(p, "oblivion");
      if (challenge > 0) signal(p, "hard");
      if (challenge == 3) give(p, 50, 1);
    }
    signal(p, n <= 6 ? "boss" : "mini");
    rep(p, 35 * reward);
    BattleData.get(p).awardCitadel(p, n <= 6 ? 1000 : 350, 10 * reward);
    p.sendSystemMessage(tr("victory").append(tr("boss" + n)));
  }

  static long start(ServerPlayer p, int n) {
    var forced = data(p).events.getOrDefault("start" + n, 0L);
    if (n == 7) return forced;
    long seconds = PERIOD.get(n - 1).get();
    return Math.max(forced, now() / seconds * seconds);
  }

  static boolean event(ServerPlayer p, int n) {
    return start(p, n) > 0 && now() - start(p, n) < (n == 6 ? 3600 : 300);
  }

  static void action(ServerPlayer p, String key, int id, int arg) {
    var j = state(p);
    boolean ok = false;
    if (Set.of("award", "event", "service", "rank").contains(key)
        && BattleData.get(p).account(p).mail.size() > 8188) {
      message(p, "full");
      return;
    }
    switch (key) {
      case "service" -> ok = service(p, id, arg);
      case "boss" -> ok = summon(p, id, false);
      case "difficulty" -> {
        if (id >= 0 && id < 4 && (!inside(p) || zone(p) == 1 || zone(p) == 2)) {
          j.difficulty = id;
          ok = true;
        }
      }
      case "travel" -> {
        if (nearPad(p)
            && ready(j, "travel")
            && j.allowed(id)
            && (id <= 13 || id == 14 && j.altar || id == 15 && j.riddle)) {
          travel(p, id);
          ok = true;
        }
      }
      case "lore" -> {
        if (id >= 1 && id <= 15 && j.zones.contains(id) && j.quests.add(300 + id)) {
          rep(p, 10);
          ok = true;
        }
      }
      case "return" -> {
        if (inside(p)) {
          leave(p);
          ok = true;
        }
      }
      case "secret" -> {
        if (nearPad(p)) secret(p, id);
        return;
      }
      case "altar" -> {
        if (zone(p) == 13 && nearPad(p) && j.seals() && !j.altar) {
          j.altar = true;
          rep(p, 50);
          ok = true;
        }
      }
      case "settings" -> {
        j.reduced = !j.reduced;
        ok = true;
      }
      case "rank" -> {
        if (id >= 1 && id <= j.rank() + 1 && j.quests.add(200 + id)) {
          give(p, id == 10 ? 48 : 30, id);
          ok = true;
        }
      }
      case "award" -> {
        if (j.earned(id) && j.awards.add(id)) {
          rep(p, 25);
          BattleData.get(p).awardCitadel(p, 500, 25);
          give(p, 30, 4);
          ok = true;
          if (id == 10) {
            BattleData.get(p).account(p).unlocks.put("title:void_master", 1);
            BattleData.get(p).setDirty();
          }
        }
      }
      case "event" -> {
        if (id >= 1
            && id <= 7
            && inside(p)
            && event(p, id)
            && j.clocks.getOrDefault("event" + id, -1L) < start(p, id)
            && j.clocks.getOrDefault("joined" + id, -2L) == start(p, id)) {
          j.clocks.put("event" + id, start(p, id));
          give(p, 29 + id, 1);
          rep(p, 10);
          ok = true;
        }
      }
      case "rune" -> {
        if (nearPad(p) && id == 4 && ready(j, "rune")) {
          timer(p, "rune", 120);
          signal(p, "riddle");
          ok = true;
        }
      }
      default -> {
        return;
      }
    }
    if (ok) data(p).setDirty();
    message(p, ok ? "done" : "locked");
  }
}
