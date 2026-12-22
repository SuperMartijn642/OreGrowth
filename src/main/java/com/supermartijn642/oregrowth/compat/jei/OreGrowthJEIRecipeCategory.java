package com.supermartijn642.oregrowth.compat.jei;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.oregrowth.OreGrowth;
import com.supermartijn642.oregrowth.content.OreGrowthBlock;
import com.supermartijn642.oregrowth.content.OreGrowthBlockBakedModel;
import com.supermartijn642.oregrowth.content.OreGrowthRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/**
 * Created 05/10/2023 by SuperMartijn642
 */
@SuppressWarnings("removal")
public class OreGrowthJEIRecipeCategory implements IRecipeCategory<OreGrowthRecipe> {

    private static final RandomSource RANDOM = RandomSource.create();

    private final IDrawable background;
    private final IDrawable arrow;
    private final IDrawable slotBackground;
    private final IDrawable icon;
    private final IIngredientManager ingredientManager;

    public OreGrowthJEIRecipeCategory(IGuiHelper guiHelper, IIngredientManager ingredientManager){
        this.background = guiHelper.createDrawable(ResourceLocation.fromNamespaceAndPath(OreGrowth.MODID, "textures/screen/jei_category_background.png"), 0, 8, 111, 56);
        this.arrow = guiHelper.createDrawable(ResourceLocation.fromNamespaceAndPath(OreGrowth.MODID, "textures/screen/jei_category_background.png"), 111, 0, 32, 15);
        this.slotBackground = guiHelper.getSlotDrawable();
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(OreGrowth.COMPLETE_ORE_GROWTH_BLOCK));
        this.ingredientManager = ingredientManager;
    }

    @Override
    public RecipeType<OreGrowthRecipe> getRecipeType(){
        return OreGrowthJEIPlugin.ORE_GROWTH_RECIPE_TYPE;
    }

    @Override
    public Component getTitle(){
        return TextComponents.translation("oregrowth.jei_category.title").get();
    }

    @Override
    public IDrawable getBackground(){
        return this.background;
    }

    @Override
    public IDrawable getIcon(){
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layoutBuilder, OreGrowthRecipe recipe, IFocusGroup focusGroup){
        // Add the ore growth block as catalyst, just so it is easier to look up all ore growth recipes
        layoutBuilder.addInvisibleIngredients(RecipeIngredientRole.CRAFTING_STATION)
            .addItemStack(OreGrowth.ORE_GROWTH_ITEM.getDefaultInstance())
            .addItemStack(OreGrowth.COMPLETE_ORE_GROWTH_ITEM.getDefaultInstance());
        // Outputs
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
            layoutBuilder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setBackground(this.slotBackground, -1, -1)
                .addRichTooltipCallback((slotView, list) -> list.addAll(tooltips))
                .addItemStack(drop.result());
        }
        // Base block
        IIngredientRenderer<ItemStack> originalRenderer = this.ingredientManager.getIngredientRenderer(VanillaTypes.ITEM_STACK);
        layoutBuilder.addSlot(RecipeIngredientRole.CRAFTING_STATION, columns == 1 ? 11 : 2, 24)
            .setSlotName("base")
            .addItemStacks(recipe.bases(BuiltInRegistries.BLOCK).stream().map(Block::asItem).map(Item::getDefaultInstance).toList())
            .setCustomRenderer(VanillaTypes.ITEM_STACK, new IIngredientRenderer<>() {
                @Override
                public void render(GuiGraphics guiGraphics, ItemStack stack){
                }

                @Override
                public void getTooltip(ITooltipBuilder tooltip, ItemStack ingredient, TooltipFlag tooltipFlag){
                    originalRenderer.getTooltip(tooltip, ingredient, tooltipFlag);
                }

                @SuppressWarnings("removal")
                @Override
                public List<Component> getTooltip(ItemStack stack, TooltipFlag flag){
                    return List.of();
                }

                @Override
                public Font getFontRenderer(Minecraft minecraft, ItemStack ingredient){
                    return originalRenderer.getFontRenderer(minecraft, ingredient);
                }

                @Override
                public int getWidth(){
                    return 30;
                }

                @Override
                public int getHeight(){
                    return 30;
                }
            });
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

    private static Component experienceText(OreGrowthRecipe.OreGrowthExperience experience){
        return experience.minAmount() == experience.maxAmount() ?
            TextComponents.translation("oregrowth.jei_category.experience", experience.minAmount()).get() :
            TextComponents.translation("oregrowth.jei_category.experience.range", experience.minAmount(), experience.maxAmount()).get();
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, OreGrowthRecipe recipe, IRecipeSlotsView slotsView, double mouseX, double mouseY){
        OreGrowthRecipe.OreGrowthExperience experience = recipe.experience();
        if(experience == null)
            return;
        Font font = ClientUtils.getFontRenderer();
        int width = font.width(experienceText(experience));
        int x = (slotsView.getSlotViews(RecipeIngredientRole.OUTPUT).size() <= 1 ? 9 : 0) + 53 - width / 2;
        if(mouseX >= x && mouseX < x + width && mouseY >= 38 && mouseY < 38 + font.lineHeight){
            List<Component> tooltips = new ArrayList<>(2);
            addStageTooltips(tooltips, recipe, experience.minStage(), experience.maxStage(), experience.chance());
            tooltip.addAll(tooltips);
        }
    }

    @Override
    public void draw(OreGrowthRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics guiGraphics, double mouseX, double mouseY){
        guiGraphics.pose().pushPose();
        if(slotsView.getSlotViews(RecipeIngredientRole.OUTPUT).size() <= 1)
            guiGraphics.pose().translate(9, 0, 0);

        // Arrow
        this.arrow.draw(guiGraphics, 37, 20);

        // Pickaxe
        guiGraphics.renderFakeItem(Items.DIAMOND_PICKAXE.getDefaultInstance(), 43, 18);

        // Experience
        if(recipe.experience() != null){
            Component experience = experienceText(recipe.experience());
            Font font = ClientUtils.getFontRenderer();
            guiGraphics.drawString(font, experience, 53 - font.width(experience) / 2, 38, 0xff808080, false);
        }

        // Base block
        Block base = slotsView.findSlotByName("base")
            .flatMap(IRecipeSlotView::getDisplayedItemStack)
            .map(ItemStack::getItem)
            .filter(BlockItem.class::isInstance)
            .map(item -> ((BlockItem)item).getBlock())
            .orElse(null);
        if(base != null)
            renderModel(guiGraphics, base.defaultBlockState(), 9, 31, 0, ModelData.EMPTY);

        // Ore growth block
        if(base != null){
            int stage = (int)(System.currentTimeMillis() / 1200 % recipe.stages() + 1);
            BlockState state = OreGrowth.ORE_GROWTH_BLOCK.defaultBlockState().setValue(OreGrowthBlock.STAGE, stage);
            ModelData modelData = ModelData.builder().with(OreGrowthBlockBakedModel.BASE_BLOCK_PROPERTY, base).build();
            renderModel(guiGraphics, state, 9, 15, 10, modelData);
        }

        guiGraphics.pose().popPose();
    }

    private static void renderModel(GuiGraphics guiGraphics, BlockState state, int x, int y, int offset, ModelData modelData){
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(x + 8, y + 8, 150 + offset);
        poseStack.scale(1.85f, 1.85f, 1.85f);
        poseStack.mulPose(new Matrix4f().scaling(1, -1, 1));
        poseStack.scale(16, 16, 16);
        BakedModel model = ClientUtils.getBlockRenderer().getBlockModel(state);
        boolean blockLight = !model.usesBlockLight();
        if(blockLight)
            Lighting.setupForFlatItems();

        poseStack.mulPose(new Quaternionf().rotationXYZ(30 * ((float)Math.PI / 180), 225 * ((float)Math.PI / 180), 0 * ((float)Math.PI / 180)));
        poseStack.scale(0.625f, 0.625f, 0.625f);
        poseStack.translate(-0.5f, -0.5f, -0.5f);
        RANDOM.setSeed(42);
        ChunkRenderTypeSet renderTypes = model.getRenderTypes(state, RANDOM, modelData);
        RenderType renderType = renderTypes.contains(RenderType.translucent()) ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet();
        guiGraphics.drawSpecial(bufferSource -> {
            ClientUtils.getBlockRenderer().renderSingleBlock(state, poseStack, bufferSource, 0xF000F0, OverlayTexture.NO_OVERLAY, modelData, renderType);
        });

        guiGraphics.flush();
        if(blockLight)
            Lighting.setupFor3DItems();
        poseStack.popPose();
    }
}
