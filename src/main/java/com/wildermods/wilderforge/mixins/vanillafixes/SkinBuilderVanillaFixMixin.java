package com.wildermods.wilderforge.mixins.vanillafixes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Slice;

import com.badlogic.gdx.utils.Array;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.wildermods.wilderforge.api.mixins.v1.Cast;
import com.worldwalkergames.legacy.game.model.SkinBuilder;
import com.worldwalkergames.legacy.game.model.status.AspectInstance;
import com.worldwalkergames.legacy.game.model.status.Status;

import static com.wildermods.wilderforge.api.mixins.v1.Descriptor.*;

/**
 * Fixes an order-dependent bug in SkinBuilder.buildHumanSkin() where
 * extra people part IDs are collected while their skin layers are processed.
 * Consequently, ifOwnerHasPart checks may fail when the referenced extra
 * has not yet been processed.
 *
 * This fix prepopulates RigDetails.parts with all extra part IDs before
 * layer processing begins and prevents subsequent duplicate additions.
 */

@Mixin(SkinBuilder.class)
public abstract class SkinBuilderVanillaFixMixin {
	
	@Coerce
	@WrapOperation(
		method = "buildHumanSkin",
		at = @At(
			value = "INVOKE",
			target = "Lcom/worldwalkergames/legacy/game/model/SkinBuilder;"
				   + "getRigColors(Lcom/worldwalkergames/legacy/game/model/status/Status;)"
				   + "Lcom/worldwalkergames/legacy/game/model/SkinBuilder$RigDetails;"
		)
	)
	private static Object /*SkinBuilder.RigDetails*/ collectParts(Status status, Operation<Object> original) {
		RigDetailsVanillaFixAccessor details = Cast.from(original.call(status));
		Array<String> parts = details.getParts();
		
		for(AspectInstance instance : status.aspects.values()) {
			if(instance.aspect.id.startsWith("humanSkin_extra")) {
				String partId = instance.aspect.getParameterString(1);
				
				if(partId != null && !parts.contains(partId, false)) {
					parts.add(partId);
				}
			}
		}
		
		return details;
	}
	
	@WrapOperation(
		method = "buildHumanSkin",
		at = @At(
			value = "INVOKE",
			target = GDX_ARRAY + "add(" + OBJECT + ")" + VOID
		),
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lcom/worldwalkergames/legacy/game/model/status/Aspect;"
					   + "getParameterString(" + INT+ ")" + STRING
			),
			to = @At(
				value = "INVOKE",
				target = "Lcom/worldwalkergames/legacy/game/model/SkinBuilder;"
					   + "getPart("
					   		+ "Lcom/worldwalkergames/legacy/server/context/ServerDataContext;"
					   		+ STRING
					   + ")"
					   + "Lcom/worldwalkergames/legacy/game/generation/HumanSkin$Part;"
			)
		),
		require = 0,
		allow = 1
	)
	private static void skipDuplicatePart(Array<Object> parts, Object /*String*/ partId, Operation<Void> original) {
		if (!parts.contains(partId, false)) {
			original.call(parts, partId);
		}
	}
	
}
