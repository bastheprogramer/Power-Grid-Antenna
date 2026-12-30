package com.vsdguzman.powergridantenna.Collections;

import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.core.AntennaRegistry;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final String ANTENNA_REGISTRY_NAME = "antenna_registry";
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES,
            PowerGridAntenna.MODID
    );

    public static final Supplier<AttachmentType<AntennaRegistry>> ANTENNA_REGISTRY =
            ATTACHMENT_TYPES.register(
                    ANTENNA_REGISTRY_NAME,
                    () -> AttachmentType.builder(AntennaRegistry::new)
                            .serialize(AntennaRegistry.CODEC)
                            .build()
            );
}
