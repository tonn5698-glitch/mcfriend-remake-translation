package net.fabricmc.loader.api;

import net.fabricmc.loader.api.metadata.ModMetadata;
import java.util.Optional;

public interface ModContainer {
    /** В настоящем Fabric Loader возвращается напрямую, без Optional. */
    ModMetadata getMetadata();

    static ModContainer of(ModMetadata metadata) {
        return () -> metadata;
    }
}
