package com.dylan59991.starling.citadel;

import com.mojang.serialization.Codec;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;

/** Stateless chunk-local generation. The normal chunk status and region files own recovery. */
public final class VoidGenerator extends ChunkGenerator {
  public static final Codec<VoidGenerator> CODEC =
      BiomeSource.CODEC
          .fieldOf("biome_source")
          .xmap(VoidGenerator::new, VoidGenerator::getBiomeSource)
          .codec();
  private final BlockState[] palette = new BlockState[59];

  public VoidGenerator(BiomeSource source) {
    super(source);
    palette[0] = Blocks.AIR.defaultBlockState();
    for (int i = 1; i <= 52; i++) palette[i] = Citadel.block(i).defaultBlockState();
    int n = 53;
    for (Block b :
        List.of(
            Blocks.RED_STAINED_GLASS,
            Blocks.LIME_STAINED_GLASS,
            Blocks.YELLOW_STAINED_GLASS,
            Blocks.BLUE_STAINED_GLASS,
            Blocks.BOOKSHELF,
            Blocks.MAGMA_BLOCK)) palette[n++] = b.defaultBlockState();
  }

  protected Codec<? extends ChunkGenerator> codec() {
    return CODEC;
  }

  public int getGenDepth() {
    return 256;
  }

  public int getMinY() {
    return 0;
  }

  public int getSeaLevel() {
    return 0;
  }

  private byte[] data(int x, int z, RandomState state) {
    return CitadelPlan.INSTANCE.chunk(
        x, z, state.getOrCreateRandomFactory(Citadel.ID).at(x, 0, z).nextLong());
  }

  public CompletableFuture<ChunkAccess> fillFromNoise(
      Executor executor,
      Blender blender,
      RandomState state,
      StructureManager manager,
      ChunkAccess chunk) {
    return CompletableFuture.supplyAsync(
        () -> {
          var pos = chunk.getPos();
          var data = data(pos.x, pos.z, state);
          if (data == null) return chunk;
          var cursor = new BlockPos.MutableBlockPos();
          var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
          var floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
          for (int i = 0; i < data.length; i++)
            if (data[i] != 0) {
              int x = i >> 12, z = i >> 8 & 15, y = i & 255;
              var b = palette[data[i]];
              chunk.setBlockState(
                  cursor.set(pos.getMinBlockX() + x, y, pos.getMinBlockZ() + z), b, false);
              surface.update(x, y, z, b);
              floor.update(x, y, z, b);
            }
          return chunk;
        },
        executor);
  }

  public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor h, RandomState state) {
    var values = new BlockState[256];
    byte[] col = data(x >> 4, z >> 4, state);
    for (int y = 0; y < 256; y++)
      values[y] = palette[col == null ? 0 : col[((x & 15) * 16 + (z & 15)) * 256 + y]];
    return new NoiseColumn(0, values);
  }

  public int getBaseHeight(
      int x, int z, Heightmap.Types type, LevelHeightAccessor h, RandomState state) {
    var column = getBaseColumn(x, z, h, state);
    for (int y = 255; y >= 0; y--) if (type.isOpaque().test(column.getBlock(y))) return y + 1;
    return 0;
  }

  public void addDebugScreenInfo(List<String> lines, RandomState state, BlockPos pos) {
    lines.add("Starling / " + Citadel.ID + " / " + Atlas.here(pos.getX(), pos.getY(), pos.getZ()));
  }

  public void applyCarvers(
      WorldGenRegion a,
      long b,
      RandomState c,
      BiomeManager d,
      StructureManager e,
      ChunkAccess f,
      GenerationStep.Carving g) {}

  public void buildSurface(WorldGenRegion a, StructureManager b, RandomState c, ChunkAccess d) {}

  public void spawnOriginalMobs(WorldGenRegion a) {}
}
