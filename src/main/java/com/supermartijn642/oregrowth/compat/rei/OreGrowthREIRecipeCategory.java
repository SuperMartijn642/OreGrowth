package com.supermartijn642.oregrowth.compat.rei;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.render.RenderUtils;
import com.supermartijn642.core.render.TextureAtlases;
import com.supermartijn642.oregrowth.OreGrowth;
import com.supermartijn642.oregrowth.content.OreGrowthBlock;
import com.supermartijn642.oregrowth.content.OreGrowthBlockBakedModel;
import com.supermartijn642.oregrowth.content.OreGrowthRecipe;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.entry.renderer.EntryRenderer;
import me.shedaniel.rei.api.client.gui.AbstractRenderer;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.*;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Created 26/08/2024 by SuperMartijn642
 */
public class OreGrowthREIRecipeCategory implements DisplayCategory<OreGrowthREIDisplay> {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(OreGrowth.MODID, "textures/screen/jei_category_background.png");
    private static final RandomSource RANDOM = RandomSource.create();

    @Override
    public CategoryIdentifier<? extends OreGrowthREIDisplay> getCategoryIdentifier(){
        return OreGrowthREIPlugin.ORE_GROWTH_CATEGORY;
    }

    @Override
    public Component getTitle(){
        return TextComponents.translation("oregrowth.jei_category.title").get();
    }

    @Override
    public Renderer getIcon(){
        return EntryStacks.of(OreGrowth.COMPLETE_ORE_GROWTH_ITEM);
    }

    @Override
    public int getDisplayWidth(OreGrowthREIDisplay display){
        return 111 + 10;
    }

    @Override
    public int getDisplayHeight(){
        return 56 + 10;
    }

    @Override
    public List<Widget> setupDisplay(OreGrowthREIDisplay display, Rectangle bounds){
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        int startX = bounds.x + 5, startY = bounds.y + 5;

        // Outputs
        OreGrowthRecipe recipe = display.getRecipe();
        int outputs = Math.min(recipe.getRecipeViewerDrops().size(), 6);
        int columns = outputs > 1 ? 2 : 1;
        int rows = (outputs + 1) / 2;
        for(int i = 0; i < outputs; i++){
            OreGrowthRecipe.RecipeViewerDrop drop = recipe.getRecipeViewerDrops().get(i);
            int x = 93 - columns * 9 + (i % columns) * 18;
            int y = 29 - rows * 9 + i / columns * 18;
            List<Component> tooltips = new ArrayList<>(3);
            tooltips.add(TextComponents.empty().get());
            addStageTooltips(tooltips, recipe, drop.minStage(), drop.maxStage(), drop.chance());
            if(!drop.tooltip().isEmpty()){
                tooltips.add(TextComponents.translation("oregrowth.jei_category.conditions").get());
                tooltips.addAll(drop.tooltip());
            }
            widgets.add(
                Widgets.createSlot(new Point(startX + x, startY + y))
                    .entries(List.of(EntryStacks.of(drop.result()).tooltip(tooltips)))
                    .markOutput()
            );
        }
        if(outputs <= 1)
            startX += 9;

        // Arrow
        widgets.add(Widgets.createTexturedWidget(BACKGROUND, startX + 37, startY + 20, 111, 0, 32, 15));

        // Experience
        OreGrowthRecipe.OreGrowthExperience experience = recipe.experience();
        if(experience != null){
            Component text = experience.minAmount() == experience.maxAmount() ?
                TextComponents.translation("oregrowth.jei_category.experience", experience.minAmount()).get() :
                TextComponents.translation("oregrowth.jei_category.experience.range", experience.minAmount(), experience.maxAmount()).get();
            List<Component> tooltips = new ArrayList<>(2);
            addStageTooltips(tooltips, recipe, experience.minStage(), experience.maxStage(), experience.chance());
            widgets.add(
                Widgets.createLabel(new Point(startX + 53, startY + 38), text)
                    .centered()
                    .color(0xff808080)
                    .noShadow()
                    .tooltip(tooltips.toArray(Component[]::new))
            );
        }

        // Pickaxe
        widgets.add(
            Widgets.createSlot(new Point(startX + 43, startY + 18))
                .entry(EntryStacks.of(Items.DIAMOND_PICKAXE))
                .notInteractable()
                .disableBackground()
                .disableHighlight()
                .disableTooltips()
        );

        // Base block
        Function<EntryStack<ItemStack>,Block> baseGetter = entry -> Optional.ofNullable(entry)
            .map(EntryStack::getValue)
            .map(ItemStack::getItem)
            .filter(BlockItem.class::isInstance)
            .map(item -> ((BlockItem)item).getBlock())
            .orElse(null);
        Slot baseSlot = Widgets.createSlot(new Rectangle(startX + 2, startY + 24, 30, 30))
            .entries(
                recipe.bases(HolderLookup.forRegistry(Registry.BLOCK)).stream()
                    .map(EntryStacks::of)
                    .map(entry -> {
                        EntryRenderer<ItemStack> originalRenderer = entry.getRenderer();
                        return entry.withRenderer(new EntryRenderer<>() {
                            @Override
                            public void render(EntryStack<ItemStack> entry, PoseStack poseStack, Rectangle bounds, int mouseX, int mouseY, float delta){
                                Block base = baseGetter.apply(entry);
                                if(base != null){
                                    poseStack.pushPose();
                                    poseStack.translate(bounds.x, bounds.y, -100);
                                    renderModel(poseStack, base.defaultBlockState(), 6, 6, 0, ModelData.EMPTY);
                                    poseStack.popPose();
                                }
                            }

                            @Override
                            public @Nullable Tooltip getTooltip(EntryStack<ItemStack> entry, TooltipContext context){
                                return originalRenderer.getTooltip(entry, context);
                            }
                        });
                    })
                    .toList()
            )
            .disableBackground()
            .markInput();
        widgets.add(baseSlot);

        // Ore growth block
        widgets.add(Widgets.wrapRenderer(new Rectangle(startX + 2, startY + 8, 30, 30), new AbstractRenderer() {
            @Override
            public void render(PoseStack poseStack, Rectangle bounds, int mouseX, int mouseY, float delta){
                Block base = baseGetter.apply(baseSlot.getCurrentEntry().cast());
                if(base != null){
                    poseStack.pushPose();
                    poseStack.translate(bounds.x, bounds.y, 0);
                    int stage = (int)(System.currentTimeMillis() / 1200 % recipe.stages() + 1);
                    BlockState state = OreGrowth.ORE_GROWTH_BLOCK.defaultBlockState().setValue(OreGrowthBlock.STAGE, stage);
                    ModelData modelData = ModelData.builder().with(OreGrowthBlockBakedModel.BASE_BLOCK_PROPERTY, base).build();
                    renderModel(poseStack, state, 7, 7, 10, modelData);
                    poseStack.popPose();
                }
            }
        }));

        return widgets;
    }

    private static void addStageTooltips(List<Component> tooltips, OreGrowthRecipe recipe, int minStage, int maxStage, double chance){
        Component minGrowth = TextComponents.number((int)Math.round((double)minStage / recipe.stages() * 100)).color(ChatFormatting.GOLD).string("%").color(ChatFormatting.GOLD).get();
        Component maxGrowth = TextComponents.number((int)Math.round((double)maxStage / recipe.stages() * 100)).color(ChatFormatting.GOLD).string("%").color(ChatFormatting.GOLD).get();
        if(maxStage > 1 || maxStage < recipe.stages()){
            if(minStage == maxStage)
                tooltips.add(TextComponents.translation("oregrowth.jei_category.growth", minGrowth).get());
            else
                tooltips.add(TextComponents.translation("oregrowth.jei_category.growth.range", minGrowth, maxGrowth).get());
        }
        if(chance < 1)
            tooltips.add(TextComponents.translation("oregrowth.jei_category.chance", TextComponents.number(chance * 100).color(ChatFormatting.GOLD).string("%").color(ChatFormatting.GOLD).get()).get());
    }

    private static void renderModel(PoseStack poseStack, BlockState state, int x, int y, int offset, ModelData modelData){
        ClientUtils.getTextureManager().getTexture(TextureAtlases.getBlocks()).setFilter(false, false);
        RenderSystem.setShaderTexture(0, TextureAtlases.getBlocks());
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        PoseStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushPose();
        modelViewStack.mulPoseMatrix(poseStack.last().pose());
        modelViewStack.translate(x + 8, y + 8, 150 + offset);
        modelViewStack.scale(1.85f, 1.85f, 1.85f);
        modelViewStack.scale(1, -1, 1);
        modelViewStack.scale(16, 16, 16);
        RenderSystem.applyModelViewMatrix();
        BakedModel model = ClientUtils.getBlockRenderer().getBlockModel(state);
        boolean blockLight = !model.usesBlockLight();
        if(blockLight)
            Lighting.setupForFlatItems();

        PoseStack poseStack2 = new PoseStack();
        poseStack2.mulPose(new Quaternion(30, 225, 0, true));
        poseStack2.scale(0.625f, 0.625f, 0.625f);
        poseStack2.translate(-0.5f, -0.5f, -0.5f);
        MultiBufferSource.BufferSource bufferSource = RenderUtils.getMainBufferSource();
        RANDOM.setSeed(42);
        ChunkRenderTypeSet renderTypes = model.getRenderTypes(state, RANDOM, modelData);
        RenderType renderType = renderTypes.contains(RenderType.translucent()) ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
        ClientUtils.getBlockRenderer().renderSingleBlock(state, poseStack2, bufferSource, 0xF000F0, OverlayTexture.NO_OVERLAY, modelData, renderType);

        bufferSource.endBatch();
        if(blockLight)
            Lighting.setupFor3DItems();
        modelViewStack.popPose();
        RenderSystem.applyModelViewMatrix();
    }
}
