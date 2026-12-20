package com.moulberry.flashback;

import com.google.common.collect.Multimap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegistryManager;

import java.io.InputStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Recorded packets carry numeric registry ids (entity types, items, block states). Forge assigns
 * those per world (level.dat) or per server, while the replay world starts on the fresh ids of the
 * mod set: a modded vehicle comes back as another entity, a helmet as another item. So the synced id
 * map is saved with the recording and injected before playback, as Forge does when loading a world.
 * The integrated replay server reverts to the frozen ids when it stops.
 */
public final class ForgeRegistryIds {

    public static final String FILE_NAME = "forge_registries.nbt";

    private ForgeRegistryIds() {
    }

    public static void write(Path recordFolder) {
        CompoundTag tag = new CompoundTag();
        RegistryManager.ACTIVE.takeSnapshot(false).forEach((name, snapshot) -> tag.put(name.toString(), snapshot.write()));
        try {
            NbtIo.writeCompressed(tag, recordFolder.resolve(FILE_NAME).toFile());
        } catch (Exception e) {
            Flashback.LOGGER.error("Unable to save Forge registry ids, modded entities/items may be wrong in playback", e);
        }
    }

    public static void inject(Path replayZip) {
        CompoundTag tag;
        try (FileSystem fs = FileSystems.newFileSystem(replayZip)) {
            Path path = fs.getPath("/" + FILE_NAME);
            if (!Files.exists(path)) {
                return; // replay recorded before this fix: keep the fresh ids
            }
            try (InputStream in = Files.newInputStream(path)) {
                tag = NbtIo.readCompressed(in);
            }
        } catch (Exception e) {
            Flashback.LOGGER.error("Unable to read Forge registry ids from {}", replayZip, e);
            return;
        }

        Map<ResourceLocation, ForgeRegistry.Snapshot> snapshot = new HashMap<>();
        for (String key : tag.getAllKeys()) {
            snapshot.put(new ResourceLocation(key), ForgeRegistry.Snapshot.read(tag.getCompound(key)));
        }
        Multimap<ResourceLocation, ResourceLocation> missing = GameData.injectSnapshot(snapshot, true, true);
        if (!missing.isEmpty()) {
            Flashback.LOGGER.warn("Replay references registry entries missing from this mod set: {}", missing);
        }
    }
}
