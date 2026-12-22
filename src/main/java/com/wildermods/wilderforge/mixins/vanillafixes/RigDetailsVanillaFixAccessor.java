package com.wildermods.wilderforge.mixins.vanillafixes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.badlogic.gdx.utils.Array;

@Mixin(targets = "com.worldwalkergames.legacy.game.model.SkinBuilder$RigDetails")
public interface RigDetailsVanillaFixAccessor {

    @Accessor Array<String> getParts();
	
}
