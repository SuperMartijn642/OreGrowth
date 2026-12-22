package com.supermartijn642.oregrowth.content;

import com.supermartijn642.oregrowth.OreGrowthClient;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Created 06/07/2025 by SuperMartijn642
 */
public class OreGrowthBlockItemModel implements ItemModel {

    private final RandomSource random = RandomSource.create();

    private final ItemModel original;
    private final List<ItemTintSource> tints;
    private final Supplier<Vector3fc[]> extents;
    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    public OreGrowthBlockItemModel(CuboidItemModelWrapper original){
        this.original = original;
        this.tints = original.tints;
        this.extents = original.extents;
        this.properties = original.properties;
        this.transformation = original.transformation;
    }

    @Override
    public void update(ItemStackRenderState renderState, ItemStack stack, ItemModelResolver modelResolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int k){
        // The block model may not be baked yet when another mod loads models dynamically
        OreGrowthBlockBakedModel model = OreGrowthClient.itemModel;
        if(model == null){
            this.original.update(renderState, stack, modelResolver, displayContext, level, owner, k);
            return;
        }

        renderState.appendModelIdentityElement(this);
        ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
        if(stack.hasFoil()){
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            renderState.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
            renderState.setAnimated();
        }

        if(!this.tints.isEmpty()){
            IntList tintLayers = layer.tintLayers();
            for(ItemTintSource tintSource : this.tints){
                int tint = tintSource.calculate(stack, level, owner == null ? null : owner.asLivingEntity());
                tintLayers.add(tint);
                renderState.appendModelIdentityElement(tint);
            }
        }

        layer.setExtents(this.extents);
        layer.setLocalTransform(this.transformation);
        this.properties.applyToLayer(layer, displayContext);
        List<BlockStateModelPart> parts = new ArrayList<>();
        this.random.setSeed(k);
        model.collectParts(this.random, parts);
        boolean animated = false;
        List<BakedQuad> quads = new ArrayList<>();
        for(BlockStateModelPart part : parts){
            for(Direction cullDirection : OreGrowthBlockBakedModel.MODEL_DIRECTIONS){
                for(BakedQuad quad : part.getQuads(cullDirection)){
                    if(quad.materialInfo().sprite().contents().isAnimated())
                        animated = true;
                    quads.add(quad);
                }
            }
        }
        layer.setQuads(ItemQuads.split(quads));
        if(animated)
            renderState.setAnimated();
        Block base = model.getItemBaseBlockContext();
        if(base != null)
            renderState.appendModelIdentityElement(base);
    }
}
