package com.mervyn.tbtransmog.mixin;

import com.hidoni.transmog.TransmogUtils;
import com.tiviacz.travelersbackpack.client.renderer.BackpackLayer;
import com.tiviacz.travelersbackpack.init.ModDataHelper;
import com.tiviacz.travelersbackpack.items.TravelersBackpackItem;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.util.math.MatrixStack;

@Mixin(BackpackLayer.class)
public abstract class BackpackLayerMixin {

    @ModifyVariable(method = "renderBackpackLayer", at = @At("HEAD"), argsOnly = true)
    private static ItemStack tbtransmog$renderBackpackLayer(ItemStack stack, BipedEntityModel humanoidModel,
            MatrixStack poseStack, VertexConsumerProvider bufferIn, int packedLightIn, LivingEntity entity) {
        if (TransmogUtils.isItemStackTransmogged(stack)) {
            ItemStack appearanceStack = TransmogUtils.getAppearanceStackOrOriginal(stack);

            if (appearanceStack.getItem() instanceof TravelersBackpackItem) {
                ItemStack copy = appearanceStack.copy();

                // Safely copy only necessary visual NBT data from the original stack to the
                // appearance stack
                NbtCompound originalTag = stack.getNbt();
                if (originalTag != null) {
                    NbtCompound copyTag = copy.getOrCreateNbt();

                    // Copy Fluids (for tank rendering)
                    if (originalTag.contains(ModDataHelper.FLUIDS)) {
                        copyTag.put(ModDataHelper.FLUIDS, originalTag.get(ModDataHelper.FLUIDS));
                    }

                    // Copy Hose Modes (visual state of hose if applicable)
                    if (originalTag.contains(ModDataHelper.HOSE_MODES)) {
                        copyTag.put(ModDataHelper.HOSE_MODES, originalTag.get(ModDataHelper.HOSE_MODES));
                    }

                    // Copy Ability Enabled state (might affect overlay rendering)
                    if (originalTag.contains(ModDataHelper.ABILITY_ENABLED)) {
                        copyTag.put(ModDataHelper.ABILITY_ENABLED, originalTag.get(ModDataHelper.ABILITY_ENABLED));
                    }

                    // Don't copy Tier — visual tier is determined by the appearance item.

                    // Copy Render Info? (e.g. Tank Visibility)
                    if (originalTag.contains(ModDataHelper.RENDER_INFO)) {
                        copyTag.put(ModDataHelper.RENDER_INFO, originalTag.get(ModDataHelper.RENDER_INFO));
                    }

                    // Don't copy Sleeping Bag Color — transmog defines the look.

                    // Don't copy Custom Color (Dye) — transmog defines the look.
                }
                return copy;
            } else {
                // If transmogged to a non-backpack item (e.g. Diamond Chestplate), return the
                // appearance stack.
                // The BackpackLayer logic `if(!(stack.getItem() instanceof
                // TravelersBackpackItem)) return;`
                // will then cause it to skip rendering, which is correct for hiding or
                // non-backpack visuals.
                return appearanceStack;
            }
        }
        return stack;
    }
}
