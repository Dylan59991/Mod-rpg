package com.dylan59991.starling.battlepass.core;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import java.util.*;

/** Run with java -ea after compiling against the Gson shipped with Minecraft. */
public final class PassTest {
  static void denied(Runnable action) {
    try {
      action.run();
      throw new AssertionError("accepted");
    } catch (IllegalArgumentException expected) {
    }
  }

  static final long NOW = 1700000000;

  static Rules season() {
    var r = new Rules();
    r.start = NOW;
    r.check();
    return r;
  }

  static void curves() {
    var r = season();
    assert r.total(100) == 100000 && r.cap() == 350;
    var p = new Account.Progress();
    for (int n = 0; n <= r.cap(); n++) {
      p.xp = r.total(n);
      assert p.level(r) == n;
      assert p.prestige(r) == Math.min(5, Math.max(0, 1 + Math.floorDiv(n - 100, 50)));
    }
    r.mode = Mode.LINEAR;
    assert r.total(100) == 550000;
    r.mode = Mode.PROGRESSIVE;
    assert r.total(100) < 550000 && r.threshold(100) == 10000;
    r.mode = Mode.CUSTOM;
    denied(r::check);
    r.custom = new int[r.cap()];
    Arrays.fill(r.custom, 1234);
    r.check();
    assert r.total(100) == 123400;
    r.extra = -1;
    denied(r::check);
  }

  static void purchases() {
    var r = season();
    var a = new Account();
    var p = a.progress(r, NOW);
    denied(() -> a.claim(r, Track.FREE, 1, 0, NOW));
    denied(() -> a.buy(r, Track.PREMIUM, 1000, NOW));
    a.tokens = 3000;
    denied(() -> a.buy(r, Track.PREMIUM, 1, NOW));
    assert a.tokens == 3000;
    p.gain(r, 25000, NOW);
    assert p.level(r) == 25;
    denied(() -> a.claim(r, Track.PREMIUM, 10, 0, NOW));
    a.buy(r, Track.LEGENDARY, 2500, NOW);
    assert a.tokens == 500;
    denied(() -> a.buy(r, Track.LEGENDARY, 2500, NOW));
    denied(() -> a.buy(r, Track.PREMIUM, 1000, NOW));
    denied(() -> a.claim(r, Track.PREMIUM, 25, 2, NOW));
    assert a.mail.isEmpty() && a.tokens == 500;
    a.claim(r, Track.PREMIUM, 25, 1, NOW);
    assert a.mail.size() == 3;
    var loaded = JSON.fromJson(JSON.toJson(a), Account.class);
    denied(() -> loaded.claim(r, Track.PREMIUM, 25, 1, NOW));
    assert loaded.mail.size() == 3 && loaded.tokens == 515;
    loaded.all(r, NOW);
    long balance = loaded.tokens;
    loaded.all(r, NOW);
    assert loaded.tokens == balance;
    denied(() -> a.claim(r, Track.FREE, 1, 0, r.end()));
    denied(() -> a.node(r, "combat1", NOW));
    a.node(r, "combat0", NOW);
    denied(() -> a.node(r, "combat0", NOW));
    for (String id : ITEMS) a.signal(r, "collect", id, 1, NOW);
    a.collection(r, "complete", 100, NOW);
    denied(() -> a.collection(r, "complete", 100, NOW));
    assert !p.secret;
    p.gain(r, 50000, NOW);
    assert p.secret;
  }

  static void missions() {
    var r = season();
    var a = new Account();
    var p = a.progress(r, NOW);
    p.rotate(r, "a", NOW, true);
    assert p.slots.size() == 40;
    int[] counts = new int[3];
    var seen = new HashSet<String>();
    for (var s : p.slots) {
      counts[s.period]++;
      assert seen.add(s.goal().action() + s.goal().target());
    }
    assert Arrays.equals(counts, new int[] {5, 10, 25});
    var old = JSON.toJson(p.slots);
    p.rotate(r, "a", NOW + 1, false);
    assert old.equals(JSON.toJson(p.slots));
    var copy = JSON.fromJson(JSON.toJson(a), Account.class);
    var q = copy.progress(r, NOW);
    q.rotate(r, "a", NOW + 86400, true);
    assert q.slots.size() == 40 && !old.equals(JSON.toJson(q.slots));
    r.shared = true;
    var a1 = new Account.Progress();
    var a2 = new Account.Progress();
    a1.rotate(r, "a", NOW, false);
    a2.rotate(r, "b", NOW, false);
    assert JSON.toJson(a1.slots).equals(JSON.toJson(a2.slots));
    assert Missions.LIBRARY.size() == 1515;
    Set<List<Missions.Goal>> unique = new HashSet<>();
    for (var t : Missions.LIBRARY.values()) {
      assert unique.add(t.goals()) : t.id();
      var s = new Missions.Slot(t.id(), 0, r.end());
      p.slots.clear();
      p.slots.add(s);
      for (var goal : t.goals())
        assert a.signal(r, goal.action(), goal.target(), goal.count(), NOW);
      assert s.done();
    }
    assert p.missions == 1515;
  }

  static void safety() {
    var r = season();
    var seen = new HashSet<String>();
    for (var track : Track.values())
      for (int i = 1; i <= r.cap(); i++) seen.add(r.prizes(track, i).get(0).value());
    assert seen.size() == 50;
    Set<String> voidItems = new HashSet<>();
    for (Track t : Track.values()) {
      for (int level = 1; level <= 100; level++) {
        var prizes = r.prizes(t, level);
        assert prizes.size() <= 10;
        if (level % 25 == 0) assert prizes.size() == new int[] {0, 4, 5, 6, 9}[level / 25];
        for (var prize : prizes)
          if (prize.kind().equals("item") && VOID_ITEMS.contains(prize.value().substring(9)))
            voidItems.add(prize.value().substring(9));
      }
    }
    assert voidItems.size() == 50 && voidItems.containsAll(VOID_ITEMS);
    Account partial = new Account();
    var state = partial.progress(r, NOW);
    state.gain(r, 100000, NOW);
    state.history.put("FREE:5", NOW - 1);
    denied(() -> partial.claimOne(r, Track.FREE, 5, 2, 0, NOW));
    denied(() -> partial.claimOne(r, Track.FREE, 10, -1, 0, NOW));
    denied(() -> partial.claimOne(r, Track.FREE, 10, 4, 0, NOW));
    denied(() -> partial.claimOne(r, Track.PREMIUM, 10, 0, 0, NOW));
    partial.claimOne(r, Track.FREE, 10, 3, 0, NOW);
    assert partial.mail.size() == 1;
    var reload = JSON.fromJson(JSON.toJson(partial), Account.class);
    denied(() -> reload.claimOne(r, Track.FREE, 10, 3, 0, NOW));
    reload.claim(r, Track.FREE, 10, 0, NOW);
    assert reload.mail.size() == 2 && reload.tokens == 10;
    denied(() -> reload.claimOne(r, Track.FREE, 10, 0, 0, NOW));
    denied(() -> reload.claim(r, Track.FREE, 10, 0, NOW));
    reload.mail.addAll(Collections.nCopies(8190, item("seasonal_ingot")));
    denied(() -> reload.claimOne(r, Track.FREE, 11, 0, 0, NOW));
    assert Account.mask(reload.progress(r, NOW), Track.FREE, 11) == 0;
    reload.mail.clear();
    reload.claimOne(r, Track.FREE, 11, 0, 0, NOW);
    reload.claimOne(r, Track.FREE, 11, 1, 0, NOW);
    assert reload.progress(r, NOW).history.containsKey("FREE:11");
    reload.claimOne(r, Track.FREE, 25, 2, 0, NOW);
    reload.all(r, NOW);
    assert reload.progress(r, NOW).history.containsKey("FREE:25");
    denied(() -> reload.claimOne(r, Track.FREE, 25, 2, 1, NOW));
    var a = new Account();
    var p = a.progress(r, NOW);
    p.gain(r, 10000000, NOW);
    a.all(r, NOW);
    var first = a.mail.size();
    assert first == 704 : first;
    var b = JSON.fromJson(JSON.toJson(a), Account.class);
    b.all(r, NOW);
    assert b.mail.size() == first;
    registerReward("starling:test", List.of(item("seasonal_ingot")));
    denied(() -> registerReward("starling:test", List.of(item("seasonal_ingot"))));
    r.rewards.put("FREE:1", List.of(new Prize("bundle", "starling:test", 1)));
    r.check();
    assert r.prizes(Track.FREE, 1).get(0).value().equals("starling:seasonal_ingot");
    r.rewards.put("FREE:1", List.of(new Prize("bundle", "starling:missing", 1)));
    denied(r::check);
  }

  static void bonuses() {
    var r = season();
    var a = new Account();
    var p = a.progress(r, NOW);
    p.boost(r, 25, 10, NOW);
    p.boost(r, 50, 5, NOW);
    assert p.bonus(r, NOW) == 50;
    r.stacking = Rules.Stack.ADD;
    assert p.bonus(r, NOW) == 75;
    p.gain(r, 100, NOW);
    assert p.xp == 175;
    assert p.bonus(r, NOW + 5) == 25;
    assert p.bonus(r, NOW + 10) == 0;
    var e = season();
    e.id = "winter";
    r.events.add(e);
    r.check();
    assert a.progress(e, NOW).xp == 0;
    var config = JSON.fromJson(JSON.toJson(r), Rules.class);
    config.check();
  }

  public static void main(String[] args) {
    if (!PassTest.class.desiredAssertionStatus()) throw new AssertionError("use -ea");
    curves();
    purchases();
    missions();
    bonuses();
    safety();
    System.out.println("OK: curves, purchases and persistence, missions, boosts and events");
  }
}
