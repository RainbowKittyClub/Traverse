package com.terraformersmc.traverse.polymer;

import com.terraformersmc.terraform.wood.api.polymer.block.mod.ModPolymerBlockHelper;
import com.terraformersmc.terraform.wood.api.polymer.block.mod.TerraformPolymerBlockHelper;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import com.terraformersmc.terraform.wood.api.polymer.block.type.StatePolymerBlock;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class TraversePolymerBlockHelper implements ModPolymerBlockHelper {
    public static final TraversePolymerBlockHelper INSTANCE = new TraversePolymerBlockHelper();

    @Override
    public @Nullable PolymerBlock requestPolymerBlock(Identifier id, Block block) {
        PolymerBlock polymerBlock = TerraformPolymerBlockHelper.INSTANCE.requestPolymerBlock(id, block);
        if (polymerBlock != null) return polymerBlock;

        if (id.getPath().contains("autumnal_leaves")) {
            return StatePolymerBlock.of(id, block, BlockModelType.LEAVES);
        }
        return null;
    }
}
