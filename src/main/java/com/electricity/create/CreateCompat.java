package com.electricity.create;

import com.electricity.registry.ModBlockEntities;
import com.electricity.registry.ModBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Tout ce qui touche à Create (contrainte, rendu de l'arbre). */
public final class CreateCompat {
    /** Impact de contrainte (unités de contrainte par tr/min). */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(ModBlocks.DYNAMO_50V.get(), () -> 4.0);
        BlockStressValues.IMPACTS.register(ModBlocks.DYNAMO_200V.get(), () -> 16.0);
    }

    public static void clientSetup() {
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.DYNAMO.get())
                .factory(OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(ModBlockEntities.DYNAMO.get(), ctx -> new KineticBlockEntityRenderer<DynamoBlockEntity>(ctx) {
            @Override
            protected SuperByteBuffer getRotatedModel(DynamoBlockEntity be, BlockState state) {
                return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state);
            }
        });
    }

    private CreateCompat() { }
}
