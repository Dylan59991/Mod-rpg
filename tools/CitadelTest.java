import static com.dylan59991.starling.citadel.Atlas.*;

import com.dylan59991.starling.citadel.*;
import java.util.*;

public final class CitadelTest {
  public static void main(String[] args) {
    if (!CitadelTest.class.desiredAssertionStatus()) throw new AssertionError("enable -ea");
    var rooms = new ArrayList<>(ROOMS);
    rooms.addAll(HIDDEN);
    assert ROOMS.size() == 15 && HIDDEN.size() == 25;
    var plan = CitadelPlan.INSTANCE;
    int[] bounds = {999, -999, 999, -999, 999, -999};
    long count = 0;
    for (int x = -16; x < 16; x++)
      for (int z = -16; z < 16; z++) {
        byte[] a = plan.chunk(x, z, 41);
        assert Arrays.equals(a, plan.chunk(x, z, 41));
        for (int i = 0; i < a.length; i++)
          if (a[i] != 0) {
            int u = x * 16 + (i >> 12), v = i & 255, w = z * 16 + (i >> 8 & 15);
            count++;
            bounds[0] = Math.min(bounds[0], u);
            bounds[1] = Math.max(bounds[1], u);
            bounds[2] = Math.min(bounds[2], v);
            bounds[3] = Math.max(bounds[3], v);
            bounds[4] = Math.min(bounds[4], w);
            bounds[5] = Math.max(bounds[5], w);
          }
      }
    System.out.println("Solids " + count + " bounds " + Arrays.toString(bounds));
    assert Arrays.equals(bounds, new int[] {-256, 255, 0, 255, -256, 255});
    assert plan.chunk(-17, 0, 41) == null;
    for (var r : rooms) {
      for (var q : rooms)
        if (r != q)
          assert Math.abs(q.x() - r.x()) * 2 >= r.w() + q.w()
                  || Math.abs(q.z() - r.z()) * 2 >= r.d() + q.d()
                  || r.y() >= q.y() + q.h()
                  || q.y() >= r.y() + r.h()
              : r + " overlaps " + q;
      int i = ((r.x() & 15) * 16 + (r.z() & 15)) * 256 + r.y();
      byte[] a = plan.chunk(r.x() >> 4, r.z() >> 4, 41);
      assert a[i] != 0 && a[i + 1] == 0 && a[i + 2] == 0 : r;
      if (ROOMS.contains(r)) {
        assert here(r.x(), r.y() + 1, r.z()) == r.id();
        assert at(r.x() - 4, r.y() + 1, r.z()) == 36 && at(r.x() + 4, r.y() + 1, r.z()) == 34 : r;
      } else assert at(r.x(), r.y() + 1, r.z() - 3) == 39 : r;
    }
    Journey j = new Journey();
    j.entered = true;
    j.met.add(1);
    for (int i = 1; i <= 50; i++) j.items.add(i);
    assert !j.allowed(14) && !j.allowed(15);
    j.bosses.addAll(List.of(1, 2, 3, 4));
    j.altar = true;
    assert j.allowed(14) && !j.allowed(15);
    j.bosses.add(5);
    j.riddle = true;
    assert j.allowed(15);
    j.corrupt(150);
    assert j.corruption == 100;
    j.corrupt(-110);
    assert j.corruption == 0 && j.peak == 100;
    System.out.println("OK geometry, landing pads, story gates, corruption");
  }

  static int at(int x, int y, int z) {
    return CitadelPlan.INSTANCE.chunk(x >> 4, z >> 4, 41)[((x & 15) * 16 + (z & 15)) * 256 + y];
  }
}
