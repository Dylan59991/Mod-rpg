import com.dylan59991.starling.citadel.CitadelPlan;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/** Export non-empty 16 x 32 x 16 templates for the structure block. Origins in manifest.csv. */
public final class ExportCitadel {
  private static void tag(DataOutputStream d, int type, String name) throws IOException {
    d.writeByte(type);
    d.writeUTF(name);
  }

  private static void vector(DataOutputStream d, String name, int x, int y, int z)
      throws IOException {
    tag(d, 9, name);
    d.writeByte(3);
    d.writeInt(3);
    d.writeInt(x);
    d.writeInt(y);
    d.writeInt(z);
  }

  private static void write(Path file, byte[] chunk, int bottom, List<String> names, int count)
      throws IOException {
    try (var d =
        new DataOutputStream(
            new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file))))) {
      tag(d, 10, "");
      tag(d, 3, "DataVersion");
      d.writeInt(3465);
      vector(d, "size", 16, 32, 16);
      tag(d, 9, "palette");
      d.writeByte(10);
      d.writeInt(names.size());
      for (String name : names) {
        tag(d, 8, "Name");
        d.writeUTF(name);
        d.writeByte(0);
      }
      tag(d, 9, "blocks");
      d.writeByte(10);
      d.writeInt(count);
      for (int y = bottom; y < bottom + 32; y++)
        for (int x = 0; x < 16; x++)
          for (int z = 0; z < 16; z++) {
            int id = chunk[(x * 16 + z) * 256 + y];
            if (id == 0) continue;
            vector(d, "pos", x, y - bottom, z);
            tag(d, 3, "state");
            d.writeInt(id - 1);
            d.writeByte(0);
          }
      tag(d, 9, "entities");
      d.writeByte(10);
      d.writeInt(0);
      d.writeByte(0);
    }
  }

  public static void main(String[] args) throws IOException {
    Path out = Files.createDirectory(Path.of(args[0]));
    long seed = Long.parseLong(args[1]);
    var names = new ArrayList<String>();
    var pattern =
        java.util.regex.Pattern.compile("\"([a-z_]+)\"")
            .matcher(Files.readString(Path.of("src/main/resources/citadel/blocks.json")));
    while (pattern.find()) names.add("starling:" + pattern.group(1));
    if (names.size() != 52) throw new IOException("Unexpected block catalogue");
    for (String key :
        List.of(
            "red_stained_glass",
            "lime_stained_glass",
            "yellow_stained_glass",
            "blue_stained_glass",
            "bookshelf",
            "magma_block")) names.add("minecraft:" + key);
    try (var index = Files.newBufferedWriter(out.resolve("manifest.csv"))) {
      index.write("file,x,y,z,blocks\n");
      for (int x = -16; x <= 15; x++)
        for (int z = -16; z <= 15; z++) {
          var chunk = CitadelPlan.INSTANCE.chunk(x, z, seed);
          int[] counts = new int[8];
          for (int i = 0; i < chunk.length; i++) if (chunk[i] != 0) counts[(i & 255) / 32]++;
          for (int i = 0; i < 8; i++)
            if (counts[i] > 0) {
              String file = "void_" + x + "_" + i + "_" + z + ".nbt";
              write(out.resolve(file), chunk, 32 * i, names, counts[i]);
              index.write(
                  file + "," + 16 * x + "," + 32 * i + "," + 16 * z + "," + counts[i] + "\n");
            }
        }
    }
  }
}
