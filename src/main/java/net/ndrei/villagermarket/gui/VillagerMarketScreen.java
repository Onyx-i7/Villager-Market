package net.ndrei.villagermarket.gui;

import com.google.common.collect.Lists;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListButton;
import net.minecraft.client.gui.GuiPageButtonList;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraftforge.fml.client.GuiScrollingList;
import net.ndrei.villagermarket.Constants;
import net.ndrei.villagermarket.VillagerMarketMod;
import org.lwjgl.input.Mouse;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class VillagerMarketScreen extends GuiContainer {
    public static final ResourceLocation BACKGROUND =
            new ResourceLocation(Constants.MOD_ID, "textures/gui/gui.png");

    private final VillagerMarketContainer container;

    private GuiScrollingList list;
    private GuiScrollingList listRecipes;

    private GuiListButton btn;

    private String selectedVillagerType = "";
    private boolean showAllRecipes = true;

    private VillagerMarketContainer.MerchantRecipeInfo currentRecipe;
    private GuiButton btnOnce, btnMax;

    private List<ItemStackSlotInfo> drawnStacks;

    private List<VillagerMarketContainer.MerchantRecipeInfo> cachedRecipes;
    private List<ItemStack> cachedInventory;
    private String cachedFilter;
    private boolean cachedShowAll;

    private class ItemStackSlotInfo {
        final ItemStack stack;
        final int x;
        final int y;

        ItemStackSlotInfo(ItemStack s, int x, int y) {
            this.stack = s;
            this.x = x;
            this.y = y;
        }

        int r() { return this.x + 16; }
        int b() { return this.y + 16; }
    }

    public VillagerMarketScreen(VillagerMarketContainer container) {
        super(container);
        this.container = container;
        super.xSize = 256;
        super.ySize = 209;
    }

    private void invalidateCache() {
        this.cachedRecipes = null;
        this.cachedInventory = null;
        this.cachedFilter = null;
    }

    private List<ItemStack> getCachedInventory() {
        if (this.cachedInventory == null) {
            this.cachedInventory = this.container.getPlayerInventory();
        }
        return this.cachedInventory;
    }

    private List<VillagerMarketContainer.MerchantRecipeInfo> getCachedRecipes() {
        if (this.cachedRecipes == null
                || !Objects.equals(this.cachedFilter, this.selectedVillagerType)
                || this.cachedShowAll != this.showAllRecipes) {

            List<VillagerMarketContainer.MerchantRecipeInfo> recipes = Lists.newArrayList();
            List<ItemStack> inventory = getCachedInventory();

            for (VillagerMarketContainer.MerchantRecipeInfo recipe :
                    this.container.getRecipes(this.selectedVillagerType)) {
                if (!this.showAllRecipes && (0 == recipe.getUses(inventory))) {
                    continue;
                }
                recipes.add(recipe);
            }

            this.cachedRecipes = recipes;
            this.cachedFilter = this.selectedVillagerType;
            this.cachedShowAll = this.showAllRecipes;
        }
        return this.cachedRecipes;
    }

    public void readServerCompound(NBTTagCompound compound) {
        this.container.readServerCompound(compound);
        invalidateCache();

        if (this.currentRecipe != null) {
            VillagerMarketContainer.MerchantRecipeInfo info = this.currentRecipe;
            this.setCurrentRecipe(null);
            for (VillagerMarketContainer.MerchantRecipeInfo mri : this.container.getRecipes("")) {
                if ((mri.villagerId == info.villagerId) && (mri.recipeIndex == info.recipeIndex)) {
                    if (!mri.recipe.isRecipeDisabled() && (mri.getMaxUses() > 0)) {
                        this.setCurrentRecipe(mri);
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void initGui() {
        super.initGui();

        int guiTop = super.guiTop;
        int guiLeft = super.guiLeft;

        this.list = new GuiScrollingList(this.mc, 88, 140,
                guiTop + 6, guiTop + 146, guiLeft + 6,
                this.fontRenderer.FONT_HEIGHT + 2,
                this.width, this.height) {

            private int selected = 0;

            @Override
            protected int getSize() {
                String[] types = VillagerMarketScreen.this.container.getVillagerTypes();
                return 1 + ((types == null) ? 0 : types.length);
            }

            @Override
            protected void elementClicked(int index, boolean doubleClick) {
                this.selected = index;
                String[] types = VillagerMarketScreen.this.container.getVillagerTypes();
                if ((types != null) && (index > 0) && (index <= types.length)) {
                    VillagerMarketScreen.this.selectedVillagerType = types[index - 1];
                } else {
                    VillagerMarketScreen.this.selectedVillagerType = "";
                }
                VillagerMarketScreen.this.invalidateCache();
            }

            @Override
            protected boolean isSelected(int index) {
                return (this.selected == index);
            }

            @Override
            protected void drawBackground() { }

            @Override
            protected void drawSlot(int slotIdx, int entryRight, int slotTop,
                                     int slotBuffer, Tessellator tess) {
                GlStateManager.color(
                        (slotIdx == this.selectedIndex) ? 0.4f : 1.0f,
                        (slotIdx == this.selectedIndex) ? 0.4f : 1.0f,
                        (slotIdx == this.selectedIndex) ? 0.4f : 1.0f);

                String[] types = VillagerMarketScreen.this.container.getVillagerTypes();
                if ((types != null) && (slotIdx > 0) && (slotIdx <= types.length)) {
                    VillagerMarketScreen.this.drawString(VillagerMarketScreen.this.fontRenderer,
                            types[slotIdx - 1], this.left + 1, slotTop, 0xFFFFFF);
                } else {
                    VillagerMarketScreen.this.drawString(VillagerMarketScreen.this.fontRenderer,
                            "[ ALL ]", this.left + 1, slotTop, 0xFFFFFF);
                }

                if (slotIdx == this.selectedIndex) {
                    GlStateManager.color(1.0f, 1.0f, 1.0f);
                }
            }
        };

        this.listRecipes = new GuiScrollingList(this.mc, 149, 165,
                guiTop + 6, guiTop + 171, guiLeft + 101,
                28, this.width, this.height) {

            @Override
            protected int getSize() {
                List<VillagerMarketContainer.MerchantRecipeInfo> recipes =
                        VillagerMarketScreen.this.getCachedRecipes();
                return (recipes == null) ? 0 : recipes.size();
            }

            @Override
            protected void elementClicked(int index, boolean doubleClick) {
                List<VillagerMarketContainer.MerchantRecipeInfo> recipes =
                        VillagerMarketScreen.this.getCachedRecipes();
                if ((recipes != null) && (index >= 0) && (index < recipes.size())) {
                    VillagerMarketScreen.this.setCurrentRecipe(recipes.get(index));
                } else {
                    VillagerMarketScreen.this.setCurrentRecipe(null);
                }
            }

            @Override
            protected boolean isSelected(int index) {
                return false;
            }

            @Override
            protected void drawBackground() { }

            @Override
            protected void drawSlot(int slotIdx, int entryRight, int slotTop,
                                     int slotBuffer, Tessellator tess) {
                GlStateManager.color(1.0f, 1.0f, 1.0f);

                VillagerMarketScreen.this.mc.getTextureManager()
                        .bindTexture(VillagerMarketScreen.BACKGROUND);
                VillagerMarketScreen.this.drawTexturedModalRect(
                        this.left, slotTop, 2, 226, 151, 28);

                List<VillagerMarketContainer.MerchantRecipeInfo> recipes =
                        VillagerMarketScreen.this.getCachedRecipes();
                List<ItemStack> inventory = VillagerMarketScreen.this.getCachedInventory();

                if ((recipes != null) && (slotIdx >= 0) && (slotIdx < recipes.size())) {
                    VillagerMarketContainer.MerchantRecipeInfo recipeInfo = recipes.get(slotIdx);
                    MerchantRecipe recipe = recipeInfo.recipe;

                    RenderHelper.enableGUIStandardItemLighting();
                    GlStateManager.pushMatrix();
                    GlStateManager.enableDepth();

                    VillagerMarketScreen.this.drawItemStack(
                            recipe.getItemToBuy(), this.left + 5, slotTop + 5);
                    VillagerMarketScreen.this.drawItemStack(
                            recipe.getSecondItemToBuy(), this.left + 30, slotTop + 5);
                    VillagerMarketScreen.this.drawItemStack(
                            recipe.getItemToSell(), this.left + 73, slotTop + 5);

                    GlStateManager.popMatrix();
                    RenderHelper.disableStandardItemLighting();

                    int times = VillagerMarketMod.getAmountOf(
                            inventory, recipe.getItemToBuy(), true, true);
                    if (recipe.hasSecondItemToBuy()) {
                        times = Math.min(times, VillagerMarketMod.getAmountOf(
                                inventory, recipe.getSecondItemToBuy(), true, true));
                    }

                    VillagerMarketScreen.this.drawString(
                            VillagerMarketScreen.this.fontRenderer,
                            "[" + times + " / " + recipeInfo.getMaxUses() + "]",
                            this.left + 101,
                            slotTop + (this.slotHeight -
                                    VillagerMarketScreen.this.fontRenderer.FONT_HEIGHT) / 2,
                            0xFFFFFF);
                }
            }
        };

        this.btn = new GuiListButton(new GuiPageButtonList.GuiResponder() {
            @Override
            public void setEntryValue(int id, boolean value) {
                if (id == 42) {
                    VillagerMarketScreen.this.showAllRecipes = value;
                    VillagerMarketScreen.this.invalidateCache();
                }
            }

            @Override
            public void setEntryValue(int id, float value) { }

            @Override
            public void setEntryValue(int id, @Nonnull String value) { }
        }, 42, guiLeft + 5, guiTop + 152, "Show All", true);
        this.btn.setWidth(90);
        this.addButton(this.btn);

        this.btnOnce = new GuiButton(4201, guiLeft + 156, guiTop + 180, 35, 20, "x 1");
        this.btnOnce.visible = false;
        this.addButton(this.btnOnce);

        this.btnMax = new GuiButton(4202, guiLeft + 196, guiTop + 180, 35, 20, "Max");
        this.btnMax.visible = false;
        this.addButton(this.btnMax);
    }

    @Override
    protected void actionPerformed(@Nonnull GuiButton button) throws IOException {
        if (this.currentRecipe == null) {
            return;
        }

        NBTTagCompound compound = new NBTTagCompound();
        if (button.id == 4201) {
            compound.setInteger(Constants.NBT_KEY_USES, 1);
        } else if (button.id == 4202) {
            compound.setInteger(Constants.NBT_KEY_USES, this.currentRecipe.getMaxUses());
        }

        if (compound.getSize() > 0) {
            compound.setInteger(Constants.NBT_KEY_VILLAGER_ID, this.currentRecipe.villagerId);
            compound.setInteger(Constants.NBT_KEY_RECIPE_ID, this.currentRecipe.recipeIndex);
            VillagerMarketMod.sendMessageToServer(compound);
            invalidateCache();
        }
    }

    private void setCurrentRecipe(VillagerMarketContainer.MerchantRecipeInfo recipeInfo) {
        this.currentRecipe = recipeInfo;
        boolean hasRecipe = (recipeInfo != null);
        this.btnOnce.visible = hasRecipe;
        this.btnMax.visible = hasRecipe;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

        this.mc.getTextureManager().bindTexture(BACKGROUND);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 256, 209);

        this.drawnStacks = Lists.newArrayList();
        this.list.drawScreen(mouseX, mouseY, partialTicks);
        this.listRecipes.drawScreen(mouseX, mouseY, partialTicks);
        this.btn.drawButton(this.mc, mouseX, mouseY, partialTicks);

        if (this.currentRecipe != null) {
            List<ItemStack> inventory = getCachedInventory();
            MerchantRecipe recipe = this.currentRecipe.recipe;

            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.pushMatrix();
            GlStateManager.enableDepth();

            int left = this.guiLeft + 5;
            int top = this.guiTop + 176;

            this.drawItemStack(recipe.getItemToBuy(), left + 5, top + 5);
            this.drawItemStack(recipe.getSecondItemToBuy(), left + 30, top + 5);
            this.drawItemStack(recipe.getItemToSell(), left + 73, top + 5);

            GlStateManager.popMatrix();
            RenderHelper.disableStandardItemLighting();

            int times = VillagerMarketMod.getAmountOf(inventory, recipe.getItemToBuy(), true, true);
            if (recipe.hasSecondItemToBuy()) {
                times = Math.min(times, VillagerMarketMod.getAmountOf(
                        inventory, recipe.getSecondItemToBuy(), true, true));
            }

            this.drawString(this.fontRenderer,
                    "[" + times + " / " + this.currentRecipe.getMaxUses() + "]",
                    left + 101,
                    top + (28 - this.fontRenderer.FONT_HEIGHT) / 2,
                    0xFFFFFF);

            int uses = Math.min(
                    this.currentRecipe.getUses(inventory),
                    this.currentRecipe.getMaxUses());
            this.btnMax.displayString = "x " + uses;
            this.btnOnce.enabled = (uses > 0);
            this.btnMax.enabled = (uses > 0);

            this.btnOnce.drawButton(this.mc, mouseX, mouseY, partialTicks);
            this.btnMax.drawButton(this.mc, mouseX, mouseY, partialTicks);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        if (this.drawnStacks != null) {
            for (ItemStackSlotInfo info : this.drawnStacks) {
                if (!info.stack.isEmpty()
                        && (mouseX >= info.x) && (mouseX <= info.r())
                        && (mouseY >= info.y) && (mouseY <= info.b())) {
                    super.renderToolTip(info.stack,
                            mouseX - this.getGuiLeft(), mouseY - this.getGuiTop());
                    break;
                }
            }
        }
    }

    private void drawItemStack(ItemStack stack, int left, int top) {
        this.itemRender.renderItemIntoGUI(stack, left, top);
        this.itemRender.renderItemOverlays(this.fontRenderer, stack, left, top);

        if (this.drawnStacks != null) {
            this.drawnStacks.add(new ItemStackSlotInfo(stack, left, top));
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;

        super.handleMouseInput();
        if (this.list != null) {
            this.list.handleMouseInput(mouseX, mouseY);
        }
        if (this.listRecipes != null) {
            this.listRecipes.handleMouseInput(mouseX, mouseY);
        }
    }
}